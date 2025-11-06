package com.dpline.api.tablequery;

import cn.hutool.core.collection.CollectionUtil;
import com.dpline.api.service.SessionConnectionManager;
import com.dpline.common.enums.DbType;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.SqlSplitter;
import com.dpline.dao.entity.DataSource;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TableQueryNoCloseExecutor<T> {


    // logger
    private static final Logger logger = LoggerFactory.getLogger(TableQueryNoCloseExecutor.class);

    /**
     *
     * @param sql
     * @return
     * @throws Exception
     */
    // resultHandler 是一个泛型

    public T executeQuery(Connection connection, String sql, Function<ResultSet, T> resultHandler) throws Exception {
        // 解析连接参数
        try(PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();
        ){
            return resultHandler.apply(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized T executeMutilSql(String sessionId,Connection connection, List<String> sqlList, Function<ResultSet,T> resultHandler) throws Exception {
        // 所有select 都加上limit
        logger.info("执行SQL: {}", sqlList);
        if (sqlList.isEmpty()){
            logger.error("SQL语句不能为空");
            throw new RuntimeException("SQL语句不能为空");
        }
        List<String> preSqlList = null;
        if (sqlList.size() > 1){
            preSqlList = sqlList.subList(0,sqlList.size() - 1);
        }
        String lastSql = sqlList.get(sqlList.size() - 1);
        Statement statement = null;
        try {
            // 先停止原来的查询
            cancelQuery(sessionId);
            statement = connection.createStatement();
            SessionConnectionManager.putSessionStatementMap(sessionId, statement);
            // 然后创建新的查询
            ResultSet resultSet = null;
            // 如果不只是一个sql，先执行之前的 sql
            if (CollectionUtil.isNotEmpty(preSqlList)) {
                for (String sqlItem : preSqlList) {
                    statement.execute(sqlItem);
                }
            }
            // 然后把最后的sql 拿出来，是查询，走查询，不是查询，走普通执行
            if (lastSql.toLowerCase().startsWith("select") || lastSql.toLowerCase().startsWith("show") ||
                    lastSql.toLowerCase().startsWith("explain") || lastSql.toLowerCase().startsWith("desc")
                    || lastSql.toLowerCase().startsWith("with")) {
                resultSet = statement.executeQuery(lastSql);
            } else {
                statement.execute(lastSql);
            }
            // resultSet 有可能是空值，或者是一个结果集
            return resultHandler.apply(resultSet);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            SessionConnectionManager.removeSessionStatementMap(sessionId);
        }
    }


    public T executeDownload(Connection connection, List<String> sqlList, int limit, Function<JdbcResult, T> resultHandler) throws Exception {
        // limit 值,如果没有指定,则取默认值
//        List<String> sqlList = parseSql(sql, limit);
        try(Statement statement = connection.createStatement(ResultSet.TYPE_FORWARD_ONLY,
                    ResultSet.CONCUR_READ_ONLY);
        ){
            statement.setFetchSize(Integer.MIN_VALUE);
            // 如果不只是一个sql，先执行之前的 sql
            if (sqlList.size() > 1){
                List<String> preSqlList = sqlList.subList(0, sqlList.size() - 1);
                for (String sqlItem : preSqlList) {
                    statement.execute(sqlItem);
                }
            }
            // 然后把最后的sql 拿出来，是查询，走查询，不是查询，走普通执行
            boolean hasResult = statement.execute(sqlList.get(sqlList.size() - 1));
            JdbcResult rs = new JdbcResult();
            rs.setQuery(hasResult);
            if (hasResult) {
                ResultSet resultSet = statement.getResultSet();
                OriginResultSet originResultSet = new OriginResultSet(resultSet);
                rs.setOriginResultSet(originResultSet);
            } else {
                rs.setUpdateCount(statement.getUpdateCount());
            }
            // resultSet 有可能是空值，或者是一个结果集
            return resultHandler.apply(rs);
        }
    }

    public List<String> parseSql(String sql, int limit) {
        // 所有select 都加上limit
        List<String> sqlList = SqlSplitter.splitSql(sql).stream().map(
                sqlItem -> {
                    // 清理SQL语句前后的换行符、回车符、空格和分号
                    // 移除前后的换行符和回车符
                    sqlItem = sqlItem.trim().replaceAll("^[\n]+|[\n]+$", "").replaceAll("^[\r\n]+|[\n\r]+$", "");
                    // 我只想判断 select 语句结尾是否是 limit 数字，比如 limit 111 或者 limit 000,222 这两种方式
                    if ((sqlItem.toLowerCase().startsWith("select") || sqlItem.toLowerCase().startsWith("with"))
                            && !sqlItem.toLowerCase().contains("limit")) {
                        sqlItem += " LIMIT " + limit;
                    }
                    if(sql.startsWith("use") || sql.startsWith("USE")
                       || sql.startsWith("set catalog")){

                    }
                    // 移除末尾的分号
                    if (sqlItem.endsWith(";")) {
                        sqlItem = sqlItem.substring(0, sqlItem.length() - 1);
                    }
                    logger.debug("清理后的SQL: {}", sqlItem);
                    return sqlItem;
                }
        ).collect(Collectors.toList());
        logger.info("执行SQL: {}", sqlList);
        if (sqlList.isEmpty()){
            logger.error("SQL语句不能为空");
            throw new RuntimeException("SQL语句不能为空");
        }
        return sqlList;
    }

    public boolean cancelQuery(String sessionId) throws Exception {
        Statement sessionStatement = SessionConnectionManager.getSessionStatementMap(sessionId);
        if (Asserts.isNull(sessionStatement)){
            return true;
        }
        try {
            sessionStatement.cancel();
            logger.error("SessionId:{} ===> 取消查询成功", sessionId);
            return true;
        } catch (Exception e){
            logger.error("SessionId:{} ===> 取消查询失败", sessionId);
            return true;
        } finally {
            sessionStatement.close();
            SessionConnectionManager.removeSessionStatementMap(sessionId);
        }
    }
}
