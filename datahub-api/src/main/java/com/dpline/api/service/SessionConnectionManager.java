package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.tablequery.TableQueryNoClose;
import com.dpline.common.enums.DbType;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.JSONUtils;
import java.sql.Statement;
import com.dpline.dao.entity.DataSource;
import com.dpline.dao.mapper.DataSourceMapper;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 会话连接管理器
 * 负责管理SQL查询的数据库连接会话，使用现有的连接池机制
 */
@Component
public class SessionConnectionManager {
    
    private static final Logger logger = LoggerFactory.getLogger(SessionConnectionManager.class);
    
    @Autowired
    private DataSourceMapper dataSourceMapper;
    
    // 会话信息存储
    private final ConcurrentHashMap<String, SessionInfo> sessions = new ConcurrentHashMap<>();

    // 会话超时时间（毫秒）- 5分钟
    private static final long SESSION_TIMEOUT = 5 * 60 * 1000L;
    
    // 定时清理任务执行器
    private ScheduledExecutorService cleanupExecutor;


    private static final ConcurrentHashMap<String,Statement> sessionStatementMap = new ConcurrentHashMap<>();

    public static void removeSessionStatementMap(String trimmedId) {
        if (sessionStatementMap.containsKey(trimmedId)){
            try {
                Statement statement = sessionStatementMap.get(trimmedId);
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                sessionStatementMap.remove(trimmedId);
            }
        }
    }

    public static Statement getSessionStatementMap(String sessionId){
        return sessionStatementMap.get(sessionId);
    }

    public static void putSessionStatementMap(String sessionId, Statement statement) {
        sessionStatementMap.put(sessionId, statement);
    }
    /**
     * 会话信息
     */
    public static class SessionInfo {
        private final String sessionId;
        private final String dataSourceId;
        private final DataSource dataSource;
        private final DbType dbType;
        private final ConnectionParam connectionParam;
        private final long createTime;
        private volatile long lastActiveTime;
        private volatile Connection currentConnection;


        
        public SessionInfo(String sessionId, String dataSourceId, DataSource dataSource) {
            this.sessionId = sessionId;
            this.dataSourceId = dataSourceId;
            this.dataSource = dataSource;
            this.dbType = DbType.valueOf(dataSource.getType());
            this.connectionParam = DataSourceUtils.buildConnectionParams(dbType, dataSource.getConnectionParams());
            this.createTime = System.currentTimeMillis();
            this.lastActiveTime = System.currentTimeMillis();
        }
        
        public String getSessionId() { return sessionId; }
        public String getDataSourceId() { return dataSourceId; }
        public DataSource getDataSource() { return dataSource; }
        public DbType getDbType() { return dbType; }
        public ConnectionParam getConnectionParam() { return connectionParam; }
        public long getCreateTime() { return createTime; }
        public long getLastActiveTime() { return lastActiveTime; }
        public Connection getCurrentConnection() { return currentConnection; }


        public void updateLastActiveTime() {
            this.lastActiveTime = System.currentTimeMillis();
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - lastActiveTime > SESSION_TIMEOUT;
        }
        
        public void setCurrentConnection(Connection connection) {
            this.currentConnection = connection;
        }
        
        public void closeCurrentConnection() {
            if (currentConnection != null) {
                try {
                    if (!currentConnection.isClosed()) {
                        currentConnection.close();
                        logger.debug("会话连接已关闭: {}", sessionId);
                    }
                } catch (SQLException e) {
                    logger.error("关闭会话连接失败: {}", sessionId, e);
                } finally {
                    currentConnection = null;
                }
            }
        }
    }
    
    @PostConstruct
    public void init() {
        // 启动定时清理任务
        cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SessionCleanup");
            t.setDaemon(true);
            return t;
        });
        
        // 每5分钟执行一次清理任务
        cleanupExecutor.scheduleAtFixedRate(this::cleanupExpiredSessions, 5, 5, TimeUnit.MINUTES);
        
        logger.info("会话连接管理器初始化完成");
    }
    
    @PreDestroy
    public void destroy() {
        // 关闭所有会话连接
        closeAllSessions();
        
        // 关闭定时任务执行器
        if (cleanupExecutor != null) {
            cleanupExecutor.shutdown();
            try {
                if (!cleanupExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                    cleanupExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                cleanupExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("会话连接管理器已销毁");
    }
    
    /**
     * 创建新会话
     */
    public Result<Object> createSession(String sessionId, String dataSourceId) {
        try {
            // 检查会话是否已存在
            if (sessions.containsKey(sessionId)) {
                logger.warn("会话已存在: {}", sessionId);
                return Result.success(StatusEnum.SUCCESS);
            }
            
            // 获取数据源信息
            DataSource dataSource = dataSourceMapper.selectById(Long.parseLong(dataSourceId));
            if (dataSource == null) {
                logger.error("数据源不存在: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            
            // 创建会话信息对象
            SessionInfo sessionInfo = new SessionInfo(sessionId, dataSourceId, dataSource);
            sessions.put(sessionId, sessionInfo);
            
            logger.info("会话创建成功: {}, 数据源: {}, 当前活跃会话数: {}", 
                sessionId, dataSourceId, sessions.size());
            
            return Result.success(StatusEnum.SUCCESS);
            
        } catch (Exception e) {
            logger.error("创建会话失败: {}, 数据源: {}", sessionId, dataSourceId, e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }
    
    /**
     * 更新会话活跃时间
     */
    public Result<Object> updateSessionActivity(String sessionId) {
        SessionInfo sessionInfo = sessions.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.updateLastActiveTime();
            logger.debug("更新会话活跃时间: {}", sessionId);
            return Result.success(StatusEnum.SUCCESS);
        }
        logger.warn("更新活跃时间失败，会话不存在: {}", sessionId);
        return Result.error(StatusEnum.SESSION_NOT_EXIST);
    }
    
    /**
     * 关闭指定会话
     */
    public synchronized Result<Object> closeSession(String sessionId) {
        removeSessionStatementMap(sessionId);
        SessionInfo sessionInfo = sessions.remove(sessionId);
        if (sessionInfo != null) {
            sessionInfo.closeCurrentConnection();
            logger.info("会话已关闭: {}, 剩余活跃会话数: {}", sessionId, sessions.size());
            return Result.success(StatusEnum.SUCCESS);
        }
        logger.warn("关闭会话失败，会话不存在: {}", sessionId);
        return Result.error(StatusEnum.SESSION_NOT_EXIST);
    }
    /**
     * 获取会话信息
     */
    public SessionInfo getSessionInfo(String sessionId) {
        return sessions.get(sessionId);
    }


    public int cleanAllSessions(String userIdPeffix) {
        int cleanedCount = 0;
        for (String sessionId : sessions.keySet()) {
            if (sessionId.startsWith(userIdPeffix)) {
                SessionInfo sessionInfo = sessions.remove(sessionId);
                sessionInfo.closeCurrentConnection();
                cleanedCount++;
                logger.info("清理过期会话: {}", sessionId);
            }
        }
        return cleanedCount;
    }
    /**
     * 获取活跃会话数量
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }
    
    /**
     * 检查会话是否存在
     */
    public boolean sessionExists(String sessionId) {
        return sessions.containsKey(sessionId);
    }
    
    /**
     * 获取或创建连接（自动会话管理核心方法）
     * 如果会话不存在则自动创建，如果连接无效则重新获取
     */
    public Connection getOrCreateConnection(String sessionId, String dataSourceId) {
        try {
            SessionInfo sessionInfo = sessions.get(sessionId);
            
            // 如果会话不存在，自动创建
            if (sessionInfo == null) {
                logger.info("会话不存在，自动创建新会话: {}, 数据源: {}", sessionId, dataSourceId);
                
                // 获取数据源信息
                DataSource dataSource = dataSourceMapper.selectById(Long.parseLong(dataSourceId));
                if (dataSource == null) {
                    logger.error("数据源不存在: {}", dataSourceId);
                    return null;
                }
                
                // 创建新会话
                sessionInfo = new SessionInfo(sessionId, dataSourceId, dataSource);
                sessions.put(sessionId, sessionInfo);
                
                logger.info("自动创建会话成功: {}, 数据源: {}, 当前活跃会话数: {}", 
                    sessionId, dataSourceId, sessions.size());
            }
            
            // 检查当前连接是否有效
            Connection currentConn = sessionInfo.getCurrentConnection();
            if (currentConn != null && !currentConn.isClosed()) {
                // 更新活跃时间并返回现有连接
                sessionInfo.updateLastActiveTime();
                logger.info("使用现有连接，会话: {}", sessionId);
                return currentConn;
            }
            
            // 从连接池获取新连接
            Connection newConnection = DataSourceClientProvider.getInstance()
                .getConnection(sessionInfo.getDbType(), sessionInfo.getConnectionParam());
            
            if (newConnection == null) {
                logger.error("从连接池获取连接失败，会话: {}", sessionId);
                return null;
            }
            
            // 关闭旧连接并设置新连接
            sessionInfo.closeCurrentConnection();
            sessionInfo.setCurrentConnection(newConnection);
            sessionInfo.updateLastActiveTime();
            
            logger.debug("为会话获取新连接: {}", sessionId);
            return newConnection;
            
        } catch (Exception e) {
            logger.error("获取或创建连接失败，会话: {}, 数据源: {}", sessionId, dataSourceId, e);
            return null;
        }
    }

    /**
     *
     * 定时清理过期会话
     * 1. 定时检查并清理过期会话
     * 2. 如果会话正在查询，说明可能是有
     */
    private void cleanupExpiredSessions() {
        long startTime = System.currentTimeMillis();
        int cleanedCount = 0;
        
        try {
            for (String sessionId : sessions.keySet()) {
                // 如果会话存在，且会话已经过期，且不存在相应查询，则把session 处理掉
                SessionInfo sessionInfo = sessions.get(sessionId);
                Statement sessionStatement = getSessionStatementMap(sessionId);
                // 没有正在执行的查询
                if (sessionInfo != null && sessionInfo.isExpired() && Asserts.isNull(sessionStatement)) {
                    closeSession(sessionId);
                    cleanedCount++;
                    logger.info("清理过期会话: {}", sessionId);
                }
            }
            
            if (cleanedCount > 0) {
                logger.info("定时清理完成，清理过期会话: {} 个，耗时: {} ms，剩余活跃会话: {} 个", 
                    cleanedCount, System.currentTimeMillis() - startTime, sessions.size());
            }
            
        } catch (Exception e) {
            logger.error("清理过期会话时发生异常", e);
        }
    }
    
    /**
     * 关闭所有会话
     */
    private void closeAllSessions() {
        logger.info("开始关闭所有会话，当前会话数: {}", sessions.size());
        
        for (SessionInfo sessionInfo : sessions.values()) {
            sessionInfo.closeCurrentConnection();
        }
        
        sessions.clear();
        logger.info("所有会话已关闭");
    }
}