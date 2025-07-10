package com.dpline.api.session;

import com.dpline.common.enums.DbType;
import com.dpline.common.utils.StringUtils;
import com.dpline.dao.entity.DataSource;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;

/**
 * 会话管理器
 * 管理SQL查询的会话，实现Tab级别的连接管理
 */
@Component
public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);

    // 会话超时时间（毫秒）：30分钟
    private static final long SESSION_TIMEOUT = 30 * 60 * 1000L;

    // 会话信息类
    private static class SessionInfo {
        private final String sessionId;
        private final Connection connection;
        private Statement currentStatement;
        private long lastAccessTime;
        private final DataSource dataSource;
        private final String catalog;

        public SessionInfo(String sessionId, Connection connection, DataSource dataSource, String catalog) {
            this.sessionId = sessionId;
            this.connection = connection;
            this.lastAccessTime = System.currentTimeMillis();
            this.dataSource = dataSource;
            this.catalog = catalog;
        }

        public void updateAccessTime() {
            this.lastAccessTime = System.currentTimeMillis();
        }

        public void setCurrentStatement(Statement statement) {
            this.currentStatement = statement;
        }

        public void clearCurrentStatement() {
            this.currentStatement = null;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - lastAccessTime > SESSION_TIMEOUT;
        }

        public void returnToPool() {
            try {
                if (currentStatement != null && !currentStatement.isClosed()) {
                    try {
                        currentStatement.cancel();
                    } catch (SQLException e) {
                        logger.warn("Failed to cancel statement for session {}: {}", sessionId, e.getMessage());
                    }
                    currentStatement.close();
                }
                
                // 重置连接状态
                if (!connection.getAutoCommit()) {
                    connection.setAutoCommit(true);
                }
                
                // 如果有未提交的事务，回滚
                try {
                    connection.rollback();
                } catch (SQLException e) {
                    logger.warn("Failed to rollback connection for session {}: {}", sessionId, e.getMessage());
                }
                
                // 归还连接到连接池
                connection.close();
            } catch (SQLException e) {
                logger.error("Error returning connection to pool for session {}: {}", sessionId, e.getMessage());
            }
        }
    }

    // 会话映射：sessionId -> SessionInfo
    private final Map<String, SessionInfo> sessionMap = new ConcurrentHashMap<>();

    /**
     * 创建新会话
     *
     * @param dataSource 数据源
     * @param catalog    catalog名称
     * @return 会话ID
     */
    public String createSession(DataSource dataSource, String catalog) {
        try {
            // 生成唯一会话ID
            String sessionId = generateSessionId();

            // 获取数据库类型
            DbType dbType = DbType.valueOf(dataSource.getType());
            
            // 解析连接参数
            ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dbType, dataSource.getConnectionParams());
            
            // 从连接池获取连接
            Connection connection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam);
            
            // 如果catalog不为空，设置当前catalog
            if (StringUtils.isNotBlank(catalog)) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("USE " + catalog);
                }
            }
            
            // 创建并保存会话信息
            SessionInfo sessionInfo = new SessionInfo(sessionId, connection, dataSource, catalog);
            sessionMap.put(sessionId, sessionInfo);
            
            logger.info("Created new session: {}", sessionId);
            return sessionId;
        } catch (Exception e) {
            logger.error("Failed to create session: {}", e.getMessage());
            throw new RuntimeException("创建会话失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取会话连接
     *
     * @param sessionId 会话ID
     * @return 数据库连接
     */
    public Connection getConnection(String sessionId) {
        SessionInfo sessionInfo = sessionMap.get(sessionId);
        if (sessionInfo == null) {
            throw new RuntimeException("会话不存在或已过期");
        }
        
        // 更新最后访问时间
        sessionInfo.updateAccessTime();
        
        try {
            // 检查连接是否有效
            if (sessionInfo.connection.isClosed() || !sessionInfo.connection.isValid(5)) {
                // 连接无效，重新获取连接
                DbType dbType = DbType.valueOf(sessionInfo.dataSource.getType());
                ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dbType, sessionInfo.dataSource.getConnectionParams());
                Connection newConnection = null;
                try {
                    newConnection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam);
                    // 如果catalog不为空，设置当前catalog
                    if (StringUtils.isNotBlank(sessionInfo.catalog)) {
                        try (Statement stmt = newConnection.createStatement()) {
                            stmt.execute("set catalog " + sessionInfo.catalog);
                        }
                    }
                    sessionInfo.returnToPool();
                    // 创建新的会话信息
                    SessionInfo newSessionInfo = new SessionInfo(
                            sessionInfo.sessionId,
                            newConnection,
                            sessionInfo.dataSource,
                            sessionInfo.catalog
                    );

                    // 更新会话映射
                    sessionMap.put(sessionId, newSessionInfo);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                }

                // 关闭旧连接
                try {

                } catch (Exception e) {
                    logger.warn("Error closing invalid connection: {}", e.getMessage());
                }
                
                return newConnection;
            }
            
            return sessionInfo.connection;
        } catch (SQLException e) {
            logger.error("Error checking connection for session {}: {}", sessionId, e.getMessage());
            throw new RuntimeException("获取会话连接失败: " + e.getMessage(), e);
        }
    }

    /**
     * 设置当前正在执行的Statement
     *
     * @param sessionId  会话ID
     * @param statement  Statement对象
     */
    public void setCurrentStatement(String sessionId, Statement statement) {
        SessionInfo sessionInfo = sessionMap.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.setCurrentStatement(statement);
        }
    }

    /**
     * 清除当前Statement
     *
     * @param sessionId 会话ID
     */
    public void clearCurrentStatement(String sessionId) {
        SessionInfo sessionInfo = sessionMap.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.clearCurrentStatement();
        }
    }

    /**
     * 停止查询
     *
     * @param sessionId 会话ID
     * @return 是否成功停止
     */
    public boolean stopQuery(String sessionId) {
        SessionInfo sessionInfo = sessionMap.get(sessionId);
        if (sessionInfo != null && sessionInfo.currentStatement != null) {
            try {
                sessionInfo.currentStatement.cancel();
                sessionInfo.clearCurrentStatement();
                return true;
            } catch (SQLException e) {
                logger.error("Failed to stop query for session {}: {}", sessionId, e.getMessage());
                return false;
            }
        }
        return false;
    }

    /**
     * 释放会话 - 将连接归还到连接池
     *
     * @param sessionId 会话ID
     */
    public void releaseSession(String sessionId) {
        SessionInfo sessionInfo = sessionMap.remove(sessionId);
        if (sessionInfo != null) {
            // 将连接归还到连接池
            sessionInfo.returnToPool();
            logger.info("Released session: {}", sessionId);
        }
    }

    /**
     * 生成会话ID
     *
     * @return 唯一会话ID
     */
    private String generateSessionId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 定时检查并清理过期会话
     * 每10分钟执行一次
     */
    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void cleanExpiredSessions() {
        logger.info("Checking for expired sessions...");
        
        sessionMap.entrySet().removeIf(entry -> {
            SessionInfo sessionInfo = entry.getValue();
            if (sessionInfo.isExpired()) {
                logger.info("Closing expired session: {}", entry.getKey());
                sessionInfo.returnToPool();
                return true;
            }
            return false;
        });
    }
} 