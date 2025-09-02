package com.dpline.api.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.request.SqlExecuteRequest;
import com.dpline.api.service.SessionConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.dpline.api.tablequery.JdbcResult;
import com.dpline.api.tablequery.OriginResultSet;
import com.dpline.api.tablequery.TableQueryClose;
import com.dpline.api.tablequery.StarRocksTableQuerySql;
import com.dpline.api.tablequery.TableQueryNoClose;
import com.dpline.api.utils.SqlQueryDownloadTool;
import com.dpline.common.Constants;
import com.dpline.common.enums.CatalogType;
import com.dpline.common.enums.CategoryType;
import com.dpline.common.enums.FileType;
import com.dpline.common.enums.ResultStatus;
import com.dpline.common.utils.ExceptionUtil;
import com.dpline.common.utils.PropertyUtils;
import com.dpline.common.utils.StringUtils;
import com.dpline.dao.Dto.SqlQueryResult;
import com.dpline.dao.Dto.TableBasicInfo;
import com.dpline.dao.Dto.TableColumnDto;
import com.dpline.dao.Dto.TableStructureDto;
import com.dpline.dao.Dto.TablePreviewDto;
import com.dpline.dao.entity.SqlNote;
import com.dpline.dao.mapper.SqlNoteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.service.DataQueryService;
import com.dpline.common.enums.DbType;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.TreeNode;
import com.dpline.dao.entity.DataSource;
import com.dpline.dao.mapper.DataSourceMapper;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;


/**
 * 数据查询服务接口
 * 提供数据查询相关的业务逻辑
 *
 * @author DataHub Team
 */
@Service
public class DataQueryServiceImpl implements DataQueryService {

    private static final Logger logger = LoggerFactory.getLogger(DataQueryServiceImpl.class);

    @Autowired
    private DataSourceMapper dataSourceMapper;

    @Autowired
    private SqlNoteMapper sqlNoteMapper;

    @Autowired
    SessionConnectionManager sessionConnectionManager;

    private ConcurrentHashMap<String, Statement> statementMap = new ConcurrentHashMap<>();

    /**
     * 执行SQL查询（支持catalog）
     *
     * @param sqlExecuteRequest 数据源ID
     * @return 查询结果
     */
    @Override
    public Result<Object> executeSql(SqlExecuteRequest sqlExecuteRequest) {
        long dataSourceId = sqlExecuteRequest.getDataSourceId();
        String catalog = sqlExecuteRequest.getCatalog();
        String sql = sqlExecuteRequest.getSql();
        int limit = sqlExecuteRequest.getLimit();
        // 参数校验
        if (Asserts.isNull(dataSourceId)) {
            logger.error("数据源ID不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        if (StringUtils.isBlank(sql)) {
            logger.error("SQL语句不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        if (StringUtils.isBlank(catalog)) {
            logger.error("Catalog不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        // 默认限制条数
        if (limit <= 0) {
            limit = 100; // 默认100条
        }
        if (limit > 1000) {
            limit = 1000;
        }
        // 查询数据源信息
        DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
        if (Asserts.isNull(dataSource)) {
            logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
            return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
        }
        SqlQueryResult sqlQueryResult = new SqlQueryResult();
        try {
            // 执行SQL查询
            long startTime = System.currentTimeMillis();
            sqlQueryResult = executeSqlQuery(dataSource, catalog, sql, limit);
            // 如果为空，说明没有select语句
            long executionTime = System.currentTimeMillis() - startTime;
            // 添加执行时间到结果
            sqlQueryResult.setExecutionTime(executionTime);
            logger.info("成功执行SQL查询，耗时: {}ms", executionTime);
            return Result.success(sqlQueryResult);
        } catch (Exception e) {
            logger.error("执行SQL查询失败，dataSourceId: {}, catalog: {}, sql: {}", dataSourceId, catalog, sql, e);
            sqlQueryResult.setErrorMsg(e.getMessage());
            sqlQueryResult.setStatus(ResultStatus.FAILED);
            return Result.success(sqlQueryResult);
        }
    }

//    @Override
//    public Result<Object> executeSqlWithSession(SqlExecuteRequest sqlExecuteRequest) throws ExecutionException {
//        return null;
//    }

    /**
     * 执行SQL查询的具体实现
     */
    private SqlQueryResult executeSqlQuery(DataSource dataSource, String catalog, String sql, Integer limit) throws Exception {
        // 如果数据库不为空，设置当前使用的数据库
        List<String> executeSql = null;
        if (dataSource.getType().equalsIgnoreCase(DbType.STARROCKS.name()) && StringUtils.isNotBlank(catalog)) {
            executeSql = StarRocksTableQuerySql.parseSql(catalog,"",sql,Constants.QUERY_TIMEOUT,limit);
        }
        // 使用已存在的工具类执行查询
        TableQueryClose<SqlQueryResult> sqlExecutor = new TableQueryClose<>();
        // 结果处理函数
        Function<ResultSet, SqlQueryResult> resultHandler = rs -> {
            SqlQueryResult sqlQueryResult = new SqlQueryResult();
            List<String> columns = new ArrayList<>();
            List<List<Object>> rows = new ArrayList<>();
            try {
                // 如果结果为空，那么则表示没有查询语句
                if (Asserts.isNull(rs)) {
                    sqlQueryResult.setStatus(ResultStatus.SUCCESS);
                    return sqlQueryResult;
                }
                // 获取列信息
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                for (int i = 1; i <= columnCount; i++) {
                    columns.add(metaData.getColumnLabel(i));
                }
                
                // 读取行数据
                long rowCount = 0;
                while (rs.next()) {
                    List<Object> row = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        Object value = rs.getObject(i);
                        // 处理特殊类型
                        if (value == null) {
                            row.add(null);
                        } else if (value instanceof java.sql.Timestamp || 
                                 value instanceof java.sql.Date || 
                                 value instanceof java.sql.Time) {
                            row.add(value.toString());
                        } else {
                            row.add(value);
                        }
                    }
                    rows.add(row);
                    rowCount++;
                }
                sqlQueryResult.setStatus(ResultStatus.SUCCESS);
                sqlQueryResult.setColumns(columns);
                sqlQueryResult.setRows(rows);
                sqlQueryResult.setTotal(rowCount);
            } catch (SQLException e) {
                logger.error("处理SQL查询结果失败", e);
                throw new RuntimeException("处理SQL查询结果失败", e);
            } finally {
                try {
                    if (rs != null){
                        rs.close();
                    }
                } catch (SQLException e) {
                    logger.error("关闭ResultSet失败", e);
                }
            }
            return sqlQueryResult;
        };
        
        // 执行查询并返回结果,结果可能为空
        return sqlExecutor.executeMutilSql(dataSource, executeSql, resultHandler);
    }

    private SqlQueryResult executeSqlQueryWithConnection(SqlExecuteRequest sqlExecuteRequest,
                                                         DataSource dataSource) throws Exception {
        // 如果数据库不为空，设置当前使用的数据库
        List<String> executeSql = null;
        if (dataSource.getType().equalsIgnoreCase(DbType.STARROCKS.name()) && StringUtils.isNotBlank(sqlExecuteRequest.getCatalog())) {
            executeSql = StarRocksTableQuerySql.parseSql(
                    sqlExecuteRequest.getCatalog(),
                    sqlExecuteRequest.getDatabase(),
                    sqlExecuteRequest.getSql(),
                    Constants.QUERY_TIMEOUT,
                    sqlExecuteRequest.getLimit());
        }
        // 使用已存在的工具类执行查询
        TableQueryNoClose<SqlQueryResult> sqlExecutor = new TableQueryNoClose<>();
        // 结果处理函数
        Function<ResultSet, SqlQueryResult> resultHandler = rs -> {
            SqlQueryResult sqlQueryResult = new SqlQueryResult();
            List<String> columns = new ArrayList<>();
            List<List<Object>> rows = new ArrayList<>();
            try {
                // 如果结果为空，那么则表示没有查询语句
                if (Asserts.isNull(rs)) {
                    sqlQueryResult.setStatus(ResultStatus.SUCCESS);
                    return sqlQueryResult;
                }
                // 获取列信息
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                for (int i = 1; i <= columnCount; i++) {
                    columns.add(metaData.getColumnLabel(i));
                }

                // 读取行数据
                long rowCount = 0;
                while (rs.next()) {
                    List<Object> row = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        Object value = rs.getObject(i);
                        // 处理特殊类型
                        if (value == null) {
                            row.add(null);
                        } else if (value instanceof java.sql.Timestamp ||
                                value instanceof java.sql.Date ||
                                value instanceof java.sql.Time) {
                            row.add(value.toString());
                        } else {
                            row.add(value);
                        }
                    }
                    rows.add(row);
                    rowCount++;
                }
                sqlQueryResult.setStatus(ResultStatus.SUCCESS);
                sqlQueryResult.setColumns(columns);
                sqlQueryResult.setRows(rows);
                sqlQueryResult.setTotal(rowCount);
            } catch (SQLException e) {
                logger.error("处理SQL查询结果失败", e);
                throw new RuntimeException("处理SQL查询结果失败", e);
            } finally {
                try {
                    if (rs != null){
                        rs.close();
                    }
                } catch (SQLException e) {
                    logger.error("关闭ResultSet失败", e);
                }
            }
            return sqlQueryResult;
        };
        // 执行查询并返回结果,结果可能为空
        return sqlExecutor.executeMutilSql(sqlExecuteRequest.getSessionId(),
                sessionConnectionManager.getOrCreateConnection(sqlExecuteRequest.getSessionId(),
                        String.valueOf(sqlExecuteRequest.getDataSourceId())),
                executeSql, resultHandler);
    }

    /**
     * 获取数据库列表
     *
     * @param dataSourceId 数据源ID
     * @return 数据库列表
     */
    public Result<Object> getDatabases(Long dataSourceId) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 获取数据表列表
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @return 数据表列表
     */
    public Result<Object> getTables(Long dataSourceId, String database) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 获取表结构信息
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @return 表结构信息
     */
    public Result<Object> getTableSchema(Long dataSourceId, String database, String tableName) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 预览表数据
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @param limit 限制条数
     * @return 表数据预览
     */
    public Result<Object> previewTableData(Long dataSourceId, String database, String tableName, Integer limit) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 验证SQL语法（支持catalog）
     *
     * @param dataSourceId 数据源ID
     * @param catalog 目录名称
     * @param sql SQL语句
     * @return 验证结果
     */
//    @Override
//    public Result<Object> validateSqlWithCatalog(Long dataSourceId, String catalog, String sql) throws ExecutionException {
//        try {
//            // 参数校验
//            if (Asserts.isNull(dataSourceId)) {
//                logger.error("数据源ID不能为空");
//                return Result.error(StatusEnum.SELECT_EXCEPTION);
//            }
//            if (StringUtils.isBlank(sql)) {
//                logger.error("SQL语句不能为空");
//                return Result.error(StatusEnum.SELECT_EXCEPTION);
//            }
//            if (StringUtils.isBlank(catalog)) {
//                logger.error("Catalog不能为空");
//                return Result.error(StatusEnum.SELECT_EXCEPTION);
//            }
//
//            // 查询数据源信息
//            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
//            if (Asserts.isNull(dataSource)) {
//                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
//                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
//            }
//
//            // 将SQL包装为验证语法的格式
//            String validateSql = "EXPLAIN " + sql;
//
//            try {
//                // 执行验证
//                TableQueryExecutor<Map<String, Object>> sqlExecutor = new TableQueryExecutor<>();
//                Function<ResultSet, Map<String, Object>> resultHandler = rs -> {
//                    // 如果能执行到这里，说明SQL语法正确
//                    Map<String, Object> result = new HashMap<>();
//                    result.put("valid", true);
//                    return result;
//                };
//
//                // 执行解释查询
//                Map<String, Object> result = sqlExecutor.executeQuery(dataSource, validateSql, resultHandler);
//                result.put("valid", true);
//
//                logger.info("SQL语法验证通过: {}", sql);
//                return Result.success(result);
//            } catch (Exception e) {
//                // 如果执行出错，说明SQL语法有问题
//                logger.warn("SQL语法验证失败: {}, 错误: {}", sql, e.getMessage());
//                Map<String, Object> result = new HashMap<>();
//                result.put("valid", false);
//                result.put("message", e.getMessage());
//                return Result.success(result);
//            }
//
//        } catch (Exception e) {
//            logger.error("验证SQL语法失败，dataSourceId: {}, catalog: {}, sql: {}", dataSourceId, catalog, sql, e);
//            return Result.error(StatusEnum.SELECT_EXCEPTION.getCode(), e.getMessage());
//        }
//    }
    
//    /**
//     * 验证SQL语法
//     *
//     * @param dataSourceId 数据源ID
//     * @param sql SQL语句
//     * @return 验证结果
//     */
//    @Override
//    public Result<Object> validateSql(Long dataSourceId, String sql) throws ExecutionException {
//        try {
//            // 参数校验
//            if (Asserts.isNull(dataSourceId)) {
//                logger.error("数据源ID不能为空");
//                return Result.error(StatusEnum.SELECT_EXCEPTION);
//            }
//            if (StringUtils.isBlank(sql)) {
//                logger.error("SQL语句不能为空");
//                return Result.error(StatusEnum.SELECT_EXCEPTION);
//            }
//
//            // 查询数据源信息
//            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
//            if (Asserts.isNull(dataSource)) {
//                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
//                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
//            }
//
//            // 将SQL包装为验证语法的格式
//            String validateSql = "EXPLAIN " + sql;
//
//            try {
//                // 执行验证
//                TableQueryExecutor<Map<String, Object>> sqlExecutor = new TableQueryExecutor<>();
//                Function<ResultSet, Map<String, Object>> resultHandler = rs -> {
//                    // 如果能执行到这里，说明SQL语法正确
//                    Map<String, Object> result = new HashMap<>();
//                    result.put("valid", true);
//                    return result;
//                };
//
//                // 执行解释查询
//                Map<String, Object> result = sqlExecutor.executeQuery(dataSource, validateSql, resultHandler);
//                result.put("valid", true);
//
//                logger.info("SQL语法验证通过: {}", sql);
//                return Result.success(result);
//            } catch (Exception e) {
//                // 如果执行出错，说明SQL语法有问题
//                logger.warn("SQL语法验证失败: {}, 错误: {}", sql, e.getMessage());
//                Map<String, Object> result = new HashMap<>();
//                result.put("valid", false);
//                result.put("message", e.getMessage());
//                return Result.success(result);
//            }
//
//        } catch (Exception e) {
//            logger.error("验证SQL语法失败，dataSourceId: {}, sql: {}", dataSourceId, sql, e);
//            return Result.success(e.getMessage());
//        }
//    }

    /**
     * 获取查询历史
     *
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param keyword 关键词搜索
     * @return 查询历史列表
     */
    public Result<Object> getQueryHistory(Integer pageNo, Integer pageSize, String keyword) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 导出查询结果
     *
     * @param dataSourceId 数据源ID
     * @param sql SQL语句
     * @param format 导出格式
     * @return 导出结果
     */
    public Result<Object> exportQueryResult(Long dataSourceId, String sql, String format) throws ExecutionException{
        return Result.success(null);
    }

    /**
     * 获取数据源连接状态
     *
     * @param dataSourceId 数据源ID
     * @return 连接状态
     */
    public Result<Object> getConnectionStatus(Long dataSourceId) throws ExecutionException{
        return Result.success(null);
    }


    /**
         * 获取数据库树
         *
         * @param dataSourceId 数据源ID
         * @return 数据库树
         */
        @Override
        public Result<Object> getDatabaseTree(Long dataSourceId) throws ExecutionException{
            // 首先根据数据源，确定数据库类型，只支持StarRocks类型
            // 并通过数据库获取catalog名称
            // 通过catalog名称获取数据库列表
            // 通过数据库列表获取表列表、视图列表

            return Result.success(null);
        }

    /**
     * 获取Catalog列表
     * 主要支持StarRocks数据源类型
     * 
     * @param dataSourceId 数据源ID
     * @return Catalog列表结果
     */
    @Override
    public Result<Object> getCatalogList(Long dataSourceId) {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }

            // 获取数据库类型
            DbType dbType = DbType.valueOf(dataSource.getType());
            logger.info("查询Catalog列表，数据源类型: {}", dbType);

             // 检查是否支持catalog概念（主要是StarRocks）
             if (!isSupportCatalog(dbType)) {
                 logger.warn("数据源类型 {} 不支持catalog概念", dbType);
                 return Result.error(StatusEnum.SELECT_EXCEPTION);
             }

            // 解析连接参数
            ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dbType, dataSource.getConnectionParams());
            
            // 获取catalog列表
            List<TreeNode> catalogList = queryCatalogList(dbType, connectionParam);
            
            logger.info("成功获取到 {} 个catalog", catalogList.size());
            return Result.success(catalogList);

            } catch (Exception e) {
             logger.error("获取catalog列表失败，dataSourceId: {}", dataSourceId, e);
             return Result.error(StatusEnum.SELECT_EXCEPTION);
         }
    }

    /**
     * 检查数据源类型是否支持catalog概念
     */
    private boolean isSupportCatalog(DbType dbType) {
        // 目前主要支持StarRocks和Doris
        return dbType == DbType.STARROCKS || dbType == DbType.DORIS;
    }

    /**
     * 查询catalog列表
     */
    private List<TreeNode> queryCatalogList(DbType dbType, ConnectionParam connectionParam) throws ExecutionException {
        List<TreeNode> catalogList = new ArrayList<>();
        
        try (Connection connection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam)) {
            String sql = getCatalogQuerySql(dbType);
            logger.info("执行查询catalog的SQL: {}", sql);
            
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                
                while (resultSet.next()) {
                    String catalogName = resultSet.getString(1);
                    String catalogType = resultSet.getString(2);
                    TreeNode catalog = TreeNode.createCatalogNode(catalogName,catalogType);
                    catalogList.add(catalog);
                }
            }
        } catch (SQLException e) {
            logger.error("查询catalog列表SQL执行失败", e);
            throw new RuntimeException("查询catalog列表失败: " + e.getMessage(), e);
        }
        
        return catalogList;
    }

    /**
     * 根据数据库类型获取查询catalog的SQL
     */
    private String getCatalogQuerySql(DbType dbType) {
        switch (dbType) {
            case STARROCKS:
            case DORIS:
                return "SHOW CATALOGS";
            default:
                throw new UnsupportedOperationException("不支持的数据库类型: " + dbType);
        }
    }

    /**
     * 获取数据库列表
     * 根据catalog获取对应的数据库列表
     * 
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称
     * @return 数据库列表结果
     */
    @Override
    public Result<Object> getDatabaseList(Long dataSourceId, String catalog) {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }

            // 获取数据库类型
            DbType dbType = DbType.valueOf(dataSource.getType());
            logger.info("查询数据库列表，数据源类型: {}, catalog: {}", dbType, catalog);

            // 检查是否支持catalog概念
            if (!isSupportCatalog(dbType)) {
                logger.warn("数据源类型 {} 不支持catalog概念", dbType);
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 解析连接参数
            ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dbType, dataSource.getConnectionParams());
            
            // 获取数据库列表
            List<TreeNode> databaseList = queryDatabaseList(dbType, connectionParam, catalog);
            
            logger.info("成功获取到 {} 个数据库", databaseList.size());
            return Result.success(databaseList);

        } catch (Exception e) {
            logger.error("获取数据库列表失败，dataSourceId: {}, catalog: {}", dataSourceId, catalog, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    /**
     * 查询数据库列表
     */
    private List<TreeNode> queryDatabaseList(DbType dbType, ConnectionParam connectionParam, String catalog) throws ExecutionException {
        List<TreeNode> databaseList = new ArrayList<>();
        
        try (Connection connection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam)) {
            String sql = getDatabaseQuerySql(dbType, catalog);
            logger.info("执行查询数据库的SQL: {}", sql);
            
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                
                while (resultSet.next()) {
                    String databaseName = resultSet.getString(1);
                    TreeNode database = TreeNode.createDatabaseNode(catalog,databaseName);
                    databaseList.add(database);
                }
            }
        } catch (SQLException e) {
            logger.error("查询数据库列表SQL执行失败", e);
            throw new RuntimeException("查询数据库列表失败: " + e.getMessage(), e);
        }
        
        return databaseList;
    }

    /**
     * 查询数据库列表
     */
    public Result<List<String>> getDatabaseNameList(Long dataSourceId, String catalog) throws ExecutionException {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }

            // 获取数据库类型
            DbType dbType = DbType.valueOf(dataSource.getType());
            logger.info("查询数据库列表，数据源类型: {}, catalog: {}", dbType, catalog);

            // 检查是否支持catalog概念
            if (!isSupportCatalog(dbType)) {
                logger.warn("数据源类型 {} 不支持catalog概念", dbType);
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            return Result.success(getDatabaseNameList(dbType, dataSource, catalog));
        } catch (Exception e) {
            logger.error("获取数据库列表失败，dataSourceId: {}, catalog: {}", dataSourceId, catalog, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

//    @Override
//    public Result<Object> searchTables(Long dataSourceId, String catalog, String keyword) throws ExecutionException {
//        return null;
//    }

    private List<String> getDatabaseNameList(DbType dbType, DataSource dataSource, String catalog) throws Exception {
        // 解析连接参数
        Function<ResultSet, List<String>> resultHandler = rs -> {
            List<String> databaseList = new ArrayList<>();
            try {
                while (rs.next()) {
                    String databaseName = rs.getString(1);
                    databaseList.add(databaseName);
                }
            } catch (Exception e) {
                logger.error("查询数据库列表SQL执行失败", e);
                throw new RuntimeException("查询数据库列表失败: " + e.getMessage(), e);
            } finally {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            return databaseList;
        };
        return new TableQueryClose<List<String>>().executeQuery(dataSource, getDatabaseQuerySql(dbType,catalog),resultHandler);
    }

    /**
     * 根据数据库类型获取查询数据库的SQL
     */
    private String getDatabaseQuerySql(DbType dbType, String catalog) {
        switch (dbType) {
            case STARROCKS:
            case DORIS:
                return "SHOW DATABASES FROM " + catalog;
            default:
                throw new UnsupportedOperationException("不支持的数据库类型: " + dbType);
        }
    }

    /**
     * 获取表和视图列表
     * 根据catalog和database获取对应的表和视图列表
     * 
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称
     * @param database 数据库名称
     * @return 表和视图列表结果
     */
    @Override
    public Result<Object> getTablesAndViews(Long dataSourceId, String catalog, String database,String catalogType) {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (Asserts.isNullString(catalog)) {
                logger.error("catalog不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (Asserts.isNullString(database)) {
                logger.error("database不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }

            // 获取表和视图列表
            List<TreeNode> tablesAndViews = queryTablesAndViews(dataSource, catalog, database,catalogType);
            
            logger.info("成功获取到 {} 个表和视图", tablesAndViews.size());
            return Result.success(tablesAndViews);

        } catch (Exception e) {
            logger.error("获取表和视图列表失败，dataSourceId: {}, catalog: {}, database: {}", dataSourceId, catalog, database, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    /**
     * 查询表和视图列表
     */
    private List<TreeNode> queryTablesAndViews(DataSource dataSource,String catalog, String database, String catalogType) throws Exception {
        List<TreeNode> result = new ArrayList<>();
        // 创建分类节点
        TreeNode tablesCategory = TreeNode.createCategoryNode(catalog,CategoryType.TABLES,database);
        TreeNode viewsCategory = TreeNode.createCategoryNode(catalog,CategoryType.VIEWS,database);
        result.add(tablesCategory);
        result.add(viewsCategory);
        // 然后加载表和视图
        TableQueryClose<List<String>> stringTableQueryExecutor = new TableQueryClose<>();
        // 查询表列表
        String tableQuerySql = "";
        String viewsSql = "";
        // 内部库，只能用internal
        if (CatalogType.INTERNAL.getType().equalsIgnoreCase(catalogType)){
            viewsSql = getViewsQuerySql(catalog, database);
            // table sql预先初始化
            tableQuerySql = getInternalTablesQuerySql(catalog, database);
        } else {
            tableQuerySql = getTablesQuerySql(catalog, database);
        }
        logger.info("执行查询表的SQL: {}", tableQuerySql);
        Function<ResultSet, List<String>> tableResultHandler = rs -> {
            List<String> tablesStrList = new ArrayList<>();
            try {
                while (rs.next()) {
                    tablesStrList.add(rs.getString(1));
                }
            } catch (SQLException e) {
                logger.error("处理表查询结果时出错", e);
                throw new RuntimeException("处理表查询结果时出错", e);
            }finally {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            return tablesStrList;
        };
        List<String> tablesStrList = stringTableQueryExecutor.executeQuery(dataSource, tableQuerySql, tableResultHandler);
        List<TreeNode> tables = tablesStrList.stream()
                .map(tableName -> {return TreeNode.createTableNode(catalog, database, catalogType, tableName);})
                .collect(Collectors.toList());
        // 只有当有表时才添加表分类
        if (!tables.isEmpty()) {
            tablesCategory.setChildren(tables);
        }
        // 如果不是内部表，直接返回
        if (!CatalogType.INTERNAL.getType().equalsIgnoreCase(catalogType)){
            return result;
        }
        // 如果是内部表，则继续查询视图
        logger.info("执行查询视图的SQL: {}", viewsSql);
        Function<ResultSet, List<String>> viewResultHandler = rs -> {
            List<String> viewsStrList = new ArrayList<>();
            try {
                while (rs.next()) {
                    viewsStrList.add(rs.getString(1));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            return viewsStrList;
        };
        List<String> viewsStrList = stringTableQueryExecutor.executeQuery(dataSource, viewsSql, viewResultHandler);
        List<TreeNode> views = viewsStrList.stream()
                .map(viewName -> {return TreeNode.createViewNode(catalog,database,catalogType,viewName);})
                .collect(Collectors.toList());
        // 只有当有视图时才添加视图分类
        if (!views.isEmpty()) {
            viewsCategory.setChildren(views);
        }
        return result;
    }



    /**
     * 根据数据库类型获取查询表的SQL
     */
    private String getTablesQuerySql(String catalog, String database) {
        return "SHOW TABLES FROM " + catalog + "." + database;
    }

    private String getInternalTablesQuerySql(String catalog, String database) {
        return String.format("select table_name from %s.information_schema.tables where table_schema='%s' and table_type='BASE TABLE'",catalog, database);
    }

    /**
     * 根据数据库类型获取查询视图的SQL
     */
    private String getViewsQuerySql(String catalog, String database) {
        return String.format("select table_name from %s.information_schema.views where table_schema='%s'",catalog,database);
    }



    /**
     * 获取表结构信息
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称（可选）
     * @param database 数据库名称
     * @param tableName 表名
     * @return 表结构信息
     */
    @Override
    public Result<Object> getTableStructure(Long dataSourceId, String catalog, String catalogType, String database, String tableName) throws ExecutionException {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
                logger.error("database和tableName不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            // 获取表结构信息
            TableStructureDto tableStructure = queryTableStructure(dataSource, catalog, catalogType, database, tableName);
            
            logger.info("成功获取表结构信息: {}.{}", database, tableName);
            return Result.success(tableStructure);

        } catch (Exception e) {
            logger.error("获取表结构信息失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}", 
                        dataSourceId, catalog, database, tableName, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    /**
     * 获取表的建表语句
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称（可选）
     * @param database 数据库名称
     * @param tableName 表名
     * @return 建表语句
     */
    @Override
    public Result<Object> getTableDDL(Long dataSourceId, String catalog, String database, String tableName) {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
                logger.error("database和tableName不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            // 获取DDL语句
            String ddl = queryTableDDL(dataSource, catalog, database, tableName);
            
            logger.info("成功获取表DDL语句: {}.{}", database, tableName);
            return Result.success(Collections.singletonMap("ddl", ddl));

        } catch (Exception e) {
            logger.error("获取表DDL语句失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}", 
                        dataSourceId, catalog, database, tableName, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    @Override
    public void downloadSqlExecute(SqlExecuteRequest request, HttpServletResponse response) {
        // 查询数据库，并导出数据 100
//        int limit = Math.min(request.getLimit(), PropertyUtils.getInt(Constants.COMMON_PROPERTIES_PATH));
        try {
            DataSource dataSource = dataSourceMapper.selectById(request.getDataSourceId());
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", request.getDataSourceId());
            }
            // 然后使用
            Function<JdbcResult, String> resultHandler = rs -> {
                StringBuilder stringBuilder = new StringBuilder();
                OriginResultSet originResultSet = null;
                try {
                    originResultSet = rs.getOriginResultSet();
                    SqlQueryDownloadTool.doDownloadSqlQuery(response, originResultSet, request.getFileName(), FileType.CSV, Long.MAX_VALUE);
                } catch (Exception e) {
                    logger.error("获取表DDL语句失败，dataSourceId: {}, catalog: {}",
                            dataSource.getId(), request.getCatalog(), e);
                } finally {
                    try {
                        originResultSet.close();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                return stringBuilder.toString();
            };
            new TableQueryClose<String>().executeDownload(
                    request.getCatalog(),
                    request.getDatabase(),
                    dataSource,
                    request.getSql(),
                    resultHandler);
        } catch (Exception exception){
            logger.error(ExceptionUtil.stacktraceToString(exception));
        }
    }

    /**
     * 获取表数据预览
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称（可选）
     * @param database 数据库名称
     * @param tableName 表名
     * @param limit 限制条数
     * @return 表数据预览
     */
    @Override
    public Result<Object> getTablePreview(Long dataSourceId, String catalog, String database, String tableName, Integer limit) {
        try {
            if (Asserts.isNull(dataSourceId)) {
                logger.error("数据源ID不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
                logger.error("database和tableName不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }
            if (limit == null || limit <= 0) {
                limit = 50; // 默认50条
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            
            // 获取表数据预览
            TablePreviewDto tablePreview = queryTablePreview(dataSource, catalog, database, tableName, limit);
            
            logger.info("成功获取表数据预览: {}.{}", database, tableName);
            return Result.success(tablePreview);

        } catch (Exception e) {
            logger.error("获取表数据预览失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}, limit: {}", 
                        dataSourceId, catalog, database, tableName, limit, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    /**
     * 查询表结构信息的具体实现
     */
    private TableStructureDto queryTableStructure(DataSource dataSource, String catalog, String catalogType, String database, String tableName) throws Exception {
       //查询具体表结构
        String viewsSql = getTableSchemaQuerySql(DbType.valueOf(dataSource.getType()), catalog, catalogType, database, tableName);
        TableQueryClose<TableStructureDto> tableStructureDtoTableQueryExecutor = new TableQueryClose<>();
        Function<ResultSet, TableStructureDto> resultHandler = rs -> {
            TableStructureDto tableStructureDto = new TableStructureDto();
            tableStructureDto.setTableName(tableName);
            tableStructureDto.setCatalog(catalog);
            tableStructureDto.setDatabase(database);
            try {
                while (rs.next()) {
                    TableColumnDto tableColumnDto = new TableColumnDto();
                    // 如果 catalogType 是 internal
                    if (StringUtils.equalsIgnoreCase(catalogType, CatalogType.INTERNAL.getType())) {
                        tableColumnDto.setComment(rs.getString("column_comment"));
                        tableColumnDto.setName(rs.getString("column_name"));
                        tableColumnDto.setType(rs.getString("column_type"));
                        tableColumnDto.setNullable(rs.getBoolean("is_nullable"));
                        tableColumnDto.setIsPrimaryKey(
                                StringUtils.equalsIgnoreCase(rs.getString("column_key"), "PRI")
                                        || StringUtils.equalsIgnoreCase(rs.getString("column_key"),"DUP"));
                        tableColumnDto.setDefaultValue(rs.getString("column_default"));
                    } else {
                        tableColumnDto.setComment("");
                        tableColumnDto.setName(rs.getString("Field"));
                        tableColumnDto.setType(rs.getString("Type"));
                        tableColumnDto.setNullable(rs.getBoolean("Null"));
                        tableColumnDto.setIsPrimaryKey(rs.getBoolean("Key"));
                        tableColumnDto.setDefaultValue(rs.getString("Default"));
                    }

                    tableStructureDto.addTableColumnList(tableColumnDto);
                }
            } catch (Exception e) {
                logger.error("获取表结构信息失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}",
                        dataSource.getId(), catalog, database, tableName, e);
            }finally {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            return tableStructureDto;
        };
        return tableStructureDtoTableQueryExecutor.executeQuery(dataSource, viewsSql, resultHandler);
    }

    /**
     * 查询表DDL语句的具体实现
     */
    private String queryTableDDL(DataSource dataSource, String catalog, String database, String tableName) throws Exception {
        String tableDDLQuerySql = StarRocksTableQuerySql.getTableDDLQuerySql(catalog, database, tableName);
        // tableDDLQuerySql
        Function<ResultSet, String> resultHandler = rs -> {
            StringBuilder stringBuilder = new StringBuilder();
            try {
                while (rs.next()) {
                    stringBuilder.append(rs.getString(2));
                }
            } catch (Exception e) {
                logger.error("获取表DDL语句失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}",
                        dataSource.getId(), catalog, database, tableName, e);
            } finally {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            return stringBuilder.toString();
        };
        return new TableQueryClose<String>().executeQuery(dataSource, tableDDLQuerySql,resultHandler);
    }

    /**
     * 查询表数据预览的具体实现
     */
    private TablePreviewDto queryTablePreview(DataSource dataSource, String catalog, String database, String tableName, Integer limit) throws ExecutionException {
        try {
            // 生成查询SQL
            String previewSql = StarRocksTableQuerySql.getTablePreviewQuerySql(catalog, database, tableName, limit);
            logger.info("执行表数据预览SQL: {}", previewSql);
            
            // 直接使用DataSourceClientProvider获取连接并执行查询
            Function<ResultSet, TablePreviewDto> resultHandler = rs -> {
                TablePreviewDto previewDto = new TablePreviewDto();
                previewDto.setTableName(tableName);
                previewDto.setDatabase(database);
                previewDto.setCatalog(catalog);
                previewDto.setLimit(limit);
                List<String> columns = new ArrayList<>();
                List<List<Object>> rows = new ArrayList<>();
                try {
                    long rowCount = 0;
                    // 获取列信息
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    for (int i = 1; i <= columnCount; i++) {
                        columns.add(metaData.getColumnLabel(i));
                    }
                    while(rs.next()){
                        List<Object> row = new ArrayList<>();
                        for (int i = 1; i <= columnCount; i++) {
                            Object value = rs.getObject(i);
                            // 处理null值和特殊类型
                            if (value == null) {
                                row.add(null);
                            } else if (value instanceof java.sql.Timestamp) {
                                row.add(value.toString());
                            } else if (value instanceof java.sql.Date) {
                                row.add(value.toString());
                            } else if (value instanceof java.sql.Time) {
                                row.add(value.toString());
                            } else {
                                row.add(value);
                            }
                        }
                        rows.add(row);
                        rowCount++;
                    }
                    previewDto.setTotal(rowCount);
                } catch (Exception exception) {
                    logger.error("获取表数据预览失败，dataSourceId: {}, catalog: {}, database: {}, tableName: {}",
                            dataSource.getId(), catalog, database, tableName, exception);
                } finally {
                    try {
                        rs.close();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                previewDto.setColumns(columns);
                previewDto.setRows(rows);
                return previewDto;
            };
            return new TableQueryClose<TablePreviewDto>().executeQuery(dataSource, previewSql,resultHandler);
        } catch (Exception e) {
            logger.error("查询表数据预览失败，catalog: {}, database: {}, tableName: {}, limit: {}", 
                        catalog, database, tableName, limit, e);
            throw new ExecutionException("查询表数据预览失败", e);
        }
    }

    /**
     * 获取到表的字段所有信息
     * @param dbType
     * @return
     */
    private String getTableSchemaQuerySql(DbType dbType,String catalog, String catalogType,String database,String table) {
        switch (dbType){
            case MYSQL:
                return StarRocksTableQuerySql.getShowColumnSql(null,database,table);
            case DORIS:
            case STARROCKS:
                if(catalogType.equalsIgnoreCase("Internal")){
                    return StarRocksTableQuerySql.getInformationQuerySql(database,table);
                } else if(catalogType.equalsIgnoreCase("JDBC")){
                    return StarRocksTableQuerySql.getShowColumnSql(catalog,database,table);
                }
            default:
                logger.error("不支持的数据库类型: {}", dbType);
                return "";
        }
    }

    /**
     * 搜索表名
     * 根据关键词搜索表名，返回与树形结构一致的数据格式
     *
     * @param dataSourceId 数据源ID
     * @param keyword 搜索关键词
     * @return 符合条件的表结构树
     */
    @Override
    public Result<Object> searchTables(Long dataSourceId, String catalog, String keyword) throws ExecutionException {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(keyword)) {
                logger.error("数据源ID或搜索关键词不能为空");
                return Result.error(StatusEnum.SELECT_EXCEPTION);
            }

            // 查询数据源信息
            DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
            if (Asserts.isNull(dataSource)) {
                logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }

            // 获取数据库类型
            DbType dbType = DbType.valueOf(dataSource.getType());
            logger.info("搜索表名，数据源类型: {}, 关键词: {}", dbType, keyword);

            // 解析连接参数
            ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dbType, dataSource.getConnectionParams());
            
            // 搜索表名
            List<TreeNode> searchResults = searchTablesByKeyword(dataSource, connectionParam, keyword);
            
            // 构建树形结构
            logger.info("成功搜索到 {} 个匹配的表", searchResults.size());
            return Result.success(searchResults);

        } catch (Exception e) {
            logger.error("搜索表名失败，dataSourceId: {}, keyword: {}", dataSourceId, keyword, e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    @Override
    public int cleanAllSessions() {
        Long userId = ContextUtils.getUserId();
        logger.info("正在清理所有Session...");
        return sessionConnectionManager.cleanAllSessions(String.format("note-%s",userId.toString()));
    }

    /**
     * 停止SQL执行
     * @param sessionId
     * @return
     */
    @Override
    public boolean stopSqlExecution(String sessionId) throws Exception {
        return new TableQueryNoClose().cancelQuery(sessionId);
    }


    // 创建线程池，用于并行执行查询任务
    private static final ExecutorService executorService = Executors.newFixedThreadPool(
        Math.max(4, Runtime.getRuntime().availableProcessors())
    );

    /**
     * 根据关键词搜索表名
     * 搜索所有catalog下的所有database中的表名，只有表名包含关键词的才挂载到树形结构上
     * 使用CompletableFuture实现database和表/视图查询的异步调用
     */
    private List<TreeNode> searchTablesByKeyword(DataSource dataSource, ConnectionParam connectionParam, 
                                               String keyword) throws Exception {
        DbType dbType = DbType.valueOf(dataSource.getType());
        
        // 存储搜索结果的Map结构，按照catalog和database进行组织
        Map<String, Map<String, Map<String, List<TreeNode>>>> resultMap = new ConcurrentHashMap<>();
        
        try {
            // 1. 获取所有catalog
            List<TreeNode> catalogList = queryCatalogList(dbType, connectionParam);
            logger.info("开始全局搜索，共有 {} 个catalog", catalogList.size());
            
            // 2. 使用CompletableFuture的链式调用处理所有catalog
            CompletableFuture<List<TreeNode>> finalResult = CompletableFuture
                .supplyAsync(() -> catalogList, executorService)
                .thenCompose(catalogs -> {
                    // 创建所有catalog处理任务
                    List<CompletableFuture<String>> catalogTasks = catalogs.stream()
                        .map(catalogNode -> {
                            String catalogName = catalogNode.getLabel();
                            String catalogType = catalogNode.getCatalogType();
                            
                            // 处理单个catalog
                            return CompletableFuture
                                .supplyAsync(() -> {
                                    try {
                                        // 3. 获取该catalog下的所有database
                                        return queryDatabaseList(dbType, connectionParam, catalogName);
                                    } catch (Exception e) {
                                        logger.error("获取数据库列表失败，catalog: {}", catalogName, e);
                                        return new ArrayList<TreeNode>();
                                    }
                                }, executorService)
                                .thenCompose(databaseList -> {
                                    logger.info("Catalog [{}] 下有 {} 个database", catalogName, databaseList.size());
                                    
                                    // 4. 为每个database创建异步任务
                                    List<CompletableFuture<String>> dbTasks = databaseList.stream().map(databaseNode -> {
                                            String databaseName = databaseNode.getLabel();
                                            // 处理单个database
                                            return CompletableFuture.supplyAsync(() -> {
                                                    try (Connection connection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam)) {
                                                        // 5. 查询表
                                                        List<String> matchedTables = searchTables(connection, catalogName, catalogType, databaseName, keyword);
                                                        
                                                        // 6. 查询视图
                                                        List<String> matchedViews = new ArrayList<>();
                                                        if (CatalogType.INTERNAL.getType().equalsIgnoreCase(catalogType)) {
                                                            matchedViews = searchViews(connection, catalogName, databaseName, keyword);
                                                        }
                                                        
                                                        // 返回查询结果
                                                        Map<String, List<String>> result = new HashMap<>();
                                                        result.put("tables", matchedTables);
                                                        result.put("views", matchedViews);
                                                        return result;
                                                    } catch (Exception e) {
                                                        logger.error("搜索表和视图失败，catalog: {}, database: {}", catalogName, databaseName, e);
                                                        Map<String, List<String>> emptyResult = new HashMap<>();
                                                        emptyResult.put("tables", new ArrayList<>());
                                                        emptyResult.put("views", new ArrayList<>());
                                                        return emptyResult;
                                                    }
                                                }, executorService)
                                                .thenApply(searchResult -> {
                                                    List<String> matchedTables = searchResult.get("tables");
                                                    List<String> matchedViews = searchResult.get("views");
                                                    
                                                    // 7. 如果找到了匹配的表或视图，将它们添加到结果Map中
                                                    if (!matchedTables.isEmpty() || !matchedViews.isEmpty()) {
                                                        // 为当前catalog创建Map
                                                        resultMap.computeIfAbsent(catalogName, k -> new ConcurrentHashMap<>());
                                                        
                                                        // 为当前database创建Map
                                                        Map<String, Map<String, List<TreeNode>>> databaseMap = resultMap.get(catalogName);
                                                        databaseMap.computeIfAbsent(databaseName, k -> new ConcurrentHashMap<>());
                                                        
                                                        // 创建表和视图的列表
                                                        Map<String, List<TreeNode>> categoryMap = databaseMap.get(databaseName);
                                                        
                                                        // 处理表
                                                        if (!matchedTables.isEmpty()) {
                                                            List<TreeNode> tables = matchedTables.stream()
                                                                .map(tableName -> TreeNode.createTableNode(catalogName, databaseName, catalogType, tableName))
                                                                .collect(Collectors.toList());
                                                            categoryMap.put("table", tables);
                                                        }
                                                        
                                                        // 处理视图
                                                        if (!matchedViews.isEmpty()) {
                                                            List<TreeNode> views = matchedViews.stream()
                                                                .map(viewName -> TreeNode.createViewNode(catalogName, databaseName, catalogType, viewName))
                                                                .collect(Collectors.toList());
                                                            categoryMap.put("view", views);
                                                        }
                                                    }
                                                    
                                                    return databaseName; // 返回数据库名称，表示处理完成
                                                });
                                        })
                                        .collect(Collectors.toList());
                                    
                                    // 将所有database任务组合成一个CompletableFuture
                                    return CompletableFuture.allOf(dbTasks.toArray(new CompletableFuture[0]))
                                        .thenApply(v -> catalogName); // 返回catalog名称，表示处理完成
                                });
                        })
                        .collect(Collectors.toList());
                    
                    // 等待所有catalog任务完成，然后构建树形结构
                    return CompletableFuture.allOf(catalogTasks.toArray(new CompletableFuture[0]))
                        .thenApply(v -> buildTreeFromResultMap(resultMap));
                });
            
            // 获取最终结果
            return finalResult.get();
            
        } catch (Exception e) {
            logger.error("搜索表名时出错", e);
            throw e;
        }
    }
    
    /**
     * 搜索匹配关键词的表
     */
    private List<String> searchTables(Connection connection, String catalogName, String catalogType, String databaseName, String keyword) {
        List<String> matchedTables = new ArrayList<>();
        
        try {
            String tableQuerySql;
            if (CatalogType.INTERNAL.getType().equalsIgnoreCase(catalogType)) {
                tableQuerySql = String.format(
                    "select table_name from %s.information_schema.tables where table_schema='%s' and table_type='BASE TABLE' and table_name like '%%%s%%'",
                    catalogName, databaseName, keyword);
            } else {
                tableQuerySql = String.format(
                    "SHOW TABLES FROM %s.%s LIKE '%%%s%%'", 
                    catalogName, databaseName, keyword);
            }
            
            logger.debug("执行表搜索SQL: {}", tableQuerySql);
            
            try (PreparedStatement tableStmt = connection.prepareStatement(tableQuerySql);
                 ResultSet tableRs = tableStmt.executeQuery()) {
                while (tableRs.next()) {
                    matchedTables.add(tableRs.getString(1));
                }
            }
        } catch (Exception e) {
            logger.warn("搜索表时出错，catalog: {}, database: {}, error: {}", catalogName, databaseName, e.getMessage());
        }
        
        return matchedTables;
    }
    
    /**
     * 搜索匹配关键词的视图
     */
    private List<String> searchViews(Connection connection, String catalogName, String databaseName, String keyword) {
        List<String> matchedViews = new ArrayList<>();
        
        try {
            String viewQuerySql = String.format(
                "select table_name from %s.information_schema.views where table_schema='%s' and table_name like '%%%s%%'",
                catalogName, databaseName, keyword);
            
            logger.debug("执行视图搜索SQL: {}", viewQuerySql);
            
            try (PreparedStatement viewStmt = connection.prepareStatement(viewQuerySql);
                 ResultSet viewRs = viewStmt.executeQuery()) {
                while (viewRs.next()) {
                    matchedViews.add(viewRs.getString(1));
                }
            }
        } catch (Exception e) {
            logger.warn("搜索视图时出错，catalog: {}, database: {}, error: {}", catalogName, databaseName, e.getMessage());
        }
        
        return matchedViews;
    }
    
    /**
     * 将搜索结果Map转换为树形结构
     */
    private List<TreeNode> buildTreeFromResultMap(Map<String, Map<String, Map<String, List<TreeNode>>>> resultMap) {
        List<TreeNode> result = new ArrayList<>();
        
        // 遍历每个catalog
        for (Map.Entry<String, Map<String, Map<String, List<TreeNode>>>> catalogEntry : resultMap.entrySet()) {
            String catalogName = catalogEntry.getKey();
            Map<String, Map<String, List<TreeNode>>> databaseMap = catalogEntry.getValue();
            
            // 如果该catalog下没有任何database，跳过
            if (databaseMap.isEmpty()) {
                continue;
            }
            
            // 创建catalog节点
            TreeNode catalogNode = TreeNode.createCatalogNode(catalogName, "External"); // 使用默认的External类型
            List<TreeNode> databaseNodes = new ArrayList<>();
            
            // 遍历每个database
            for (Map.Entry<String, Map<String, List<TreeNode>>> databaseEntry : databaseMap.entrySet()) {
                String databaseName = databaseEntry.getKey();
                Map<String, List<TreeNode>> categoryMap = databaseEntry.getValue();
                
                // 如果该database下没有任何表或视图，跳过
                if (categoryMap.isEmpty()) {
                    continue;
                }
                
                // 创建database节点
                TreeNode databaseNode = TreeNode.createDatabaseNode(catalogName, databaseName);
                List<TreeNode> categoryNodes = new ArrayList<>();
                
                // 处理表分类
                if (categoryMap.containsKey("table") && !categoryMap.get("table").isEmpty()) {
                    TreeNode tablesCategory = TreeNode.createCategoryNode(catalogName, CategoryType.TABLES, databaseName);
                    tablesCategory.setChildren(categoryMap.get("table"));
                    categoryNodes.add(tablesCategory);
                }
                
                // 处理视图分类
                if (categoryMap.containsKey("view") && !categoryMap.get("view").isEmpty()) {
                    TreeNode viewsCategory = TreeNode.createCategoryNode(catalogName, CategoryType.VIEWS, databaseName);
                    viewsCategory.setChildren(categoryMap.get("view"));
                    categoryNodes.add(viewsCategory);
                }
                
                // 如果有分类节点，将它们添加到database节点
                if (!categoryNodes.isEmpty()) {
                    databaseNode.setChildren(categoryNodes);
                    databaseNodes.add(databaseNode);
                }
            }
            
            // 如果有database节点，将它们添加到catalog节点
            if (!databaseNodes.isEmpty()) {
                catalogNode.setChildren(databaseNodes);
                result.add(catalogNode);
            }
        }
        
        return result;
    }

     /*
     * @param sqlExecuteRequest SQL执行请求
     * @param sessionId 会话ID
     * @return 查询结果
     */
//    @Override
//    public Result<Object> executeSqlWithSession(SqlExecuteRequest sqlExecuteRequest) throws ExecutionException {
//            // 使用会话管理获取数据库连接
//            // 使用会话连接执行SQL
//            return executeSqlWithConnection(sqlExecuteRequest);
//     Connection connection = sessionConnectionManager.getOrCreateConnection(sqlExecuteRequest.getSessionId(), String.valueOf(sqlExecuteRequest.getDataSourceId()));
//    }
    
    /**
     * 使用指定连接执行SQL
     */
    public Result<Object> executeSqlWithConnection(SqlExecuteRequest sqlExecuteRequest) {
        long dataSourceId = sqlExecuteRequest.getDataSourceId();
        String catalog = sqlExecuteRequest.getCatalog();
        String sql = sqlExecuteRequest.getSql();
        int limit = sqlExecuteRequest.getLimit();
        // 参数校验
        if (Asserts.isNull(dataSourceId)) {
            logger.error("数据源ID不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        if (StringUtils.isBlank(sql)) {
            logger.error("SQL语句不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        if (StringUtils.isBlank(catalog)) {
            logger.error("Catalog不能为空");
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        // 默认限制条数
        if (limit <= 0) {
            sqlExecuteRequest.setLimit(100); // 默认100条
        }
        if (limit > 1000) {
            sqlExecuteRequest.setLimit(1000);
        }
        // 查询数据源信息
        DataSource dataSource = dataSourceMapper.selectById(dataSourceId);
        if (Asserts.isNull(dataSource)) {
            logger.error("数据源不存在，dataSourceId: {}", dataSourceId);
            return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
        }
        SqlQueryResult sqlQueryResult = new SqlQueryResult();
        try {
            // 执行SQL查询
            long startTime = System.currentTimeMillis();
            sqlQueryResult = executeSqlQueryWithConnection(sqlExecuteRequest, dataSource);
            // 如果为空，说明没有select语句
            long executionTime = System.currentTimeMillis() - startTime;
            // 添加执行时间到结果
            sqlQueryResult.setExecutionTime(executionTime);
            logger.info("成功执行SQL查询，耗时: {}ms", executionTime);
            return Result.success(sqlQueryResult);
        } catch (Exception e) {
            logger.error("执行SQL查询失败，dataSourceId: {}, catalog: {}, sql: {}", dataSourceId, catalog, sql, e);
            sqlQueryResult.setErrorMsg(e.getMessage());
            sqlQueryResult.setStatus(ResultStatus.FAILED);
            return Result.success(sqlQueryResult);
        }
    }


    /**
     * 构建表名搜索SQL
     */
    private String buildTableSearchSql(DbType dbType, String keyword) {
        StringBuilder sql = new StringBuilder();
        
        switch (dbType) {
            case STARROCKS:
            case DORIS:
                sql.append("SELECT TABLE_CAT, TABLE_SCHEM, TABLE_NAME, TABLE_TYPE, REMARKS FROM INFORMATION_SCHEMA.TABLES WHERE ");
                
                // 添加表名搜索条件
                sql.append("TABLE_NAME LIKE '%").append(keyword).append("%' ");
                
                // 添加catalog过滤条件
//                if (StringUtils.isNotBlank(catalogFilter)) {
//                    sql.append("AND TABLE_CAT = '").append(catalogFilter).append("' ");
//                }
//                
//                // 添加database过滤条件
//                if (StringUtils.isNotBlank(databaseFilter)) {
//                    sql.append("AND TABLE_SCHEM = '").append(databaseFilter).append("' ");
//                }
                
                // 限制结果数量
                sql.append("LIMIT 100");
                break;
                
            case MYSQL:
                sql.append("SELECT '' AS TABLE_CAT, TABLE_SCHEMA AS TABLE_SCHEM, TABLE_NAME, TABLE_TYPE, TABLE_COMMENT AS REMARKS ")
                   .append("FROM INFORMATION_SCHEMA.TABLES WHERE ");
                
                // 添加表名搜索条件
                sql.append("TABLE_NAME LIKE '%").append(keyword).append("%' ");
                
                // 添加database过滤条件
//                if (StringUtils.isNotBlank(databaseFilter)) {
//                    sql.append("AND TABLE_SCHEMA = '").append(databaseFilter).append("' ");
//                }
                
                // 限制结果数量
                sql.append("LIMIT 100");
                break;
                
            default:
                throw new RuntimeException("不支持的数据库类型: " + dbType);
        }
        
        return sql.toString();
    }
    
    /**
     * 从搜索结果构建树形结构
     */
    private List<TreeNode> buildTreeStructureFromSearchResults(List<TreeNode> searchResults) {
        // 按catalog分组
        Map<String, List<TreeNode>> catalogMap = new HashMap<>();
        
        // 将搜索结果按catalog分组
        for (TreeNode node : searchResults) {
            String catalog = node.getCatalog();
            if (!catalogMap.containsKey(catalog)) {
                catalogMap.put(catalog, new ArrayList<>());
            }
            catalogMap.get(catalog).add(node);
        }
        
        // 构建树形结构
        List<TreeNode> treeStructure = new ArrayList<>();
        
        // 遍历每个catalog
        for (Map.Entry<String, List<TreeNode>> entry : catalogMap.entrySet()) {
            String catalogName = entry.getKey();
            List<TreeNode> catalogTables = entry.getValue();
            
            // 创建catalog节点
            TreeNode catalogNode = TreeNode.createCatalogNode(catalogName, "External");
            
            // 按database分组
            Map<String, List<TreeNode>> databaseMap = new HashMap<>();
            for (TreeNode tableNode : catalogTables) {
                String database = tableNode.getDatabase();
                if (!databaseMap.containsKey(database)) {
                    databaseMap.put(database, new ArrayList<>());
                }
                databaseMap.get(database).add(tableNode);
            }
            
            // 创建database节点
            List<TreeNode> databaseNodes = new ArrayList<>();
            for (Map.Entry<String, List<TreeNode>> dbEntry : databaseMap.entrySet()) {
                String databaseName = dbEntry.getKey();
                List<TreeNode> databaseTables = dbEntry.getValue();
                
                // 创建database节点
                TreeNode databaseNode = new TreeNode();
                databaseNode.setId(catalogName + "." + databaseName);
                databaseNode.setLabel(databaseName);
                databaseNode.setType("database");
                databaseNode.setCatalog(catalogName);
                
                // 创建表分类节点
                TreeNode tablesCategory = new TreeNode();
                tablesCategory.setId(catalogName + "." + databaseName + ".tables");
                tablesCategory.setLabel("表");
                tablesCategory.setType("category");
                tablesCategory.setCatalog(catalogName);
                tablesCategory.setDatabase(databaseName);
                
                // 创建视图分类节点
                TreeNode viewsCategory = new TreeNode();
                viewsCategory.setId(catalogName + "." + databaseName + ".views");
                viewsCategory.setLabel("视图");
                viewsCategory.setType("category");
                viewsCategory.setCatalog(catalogName);
                viewsCategory.setDatabase(databaseName);
                
                // 分类表和视图
                List<TreeNode> tables = new ArrayList<>();
                List<TreeNode> views = new ArrayList<>();
                for (TreeNode node : databaseTables) {
                    if ("table".equals(node.getType())) {
                        tables.add(node);
                    } else if ("view".equals(node.getType())) {
                        views.add(node);
                    }
                }
                
                // 设置子节点
                if (!tables.isEmpty()) {
                    tablesCategory.setChildren(tables);
                    tablesCategory.setIsLeaf(false);
                }
                
                if (!views.isEmpty()) {
                    viewsCategory.setChildren(views);
                    viewsCategory.setIsLeaf(false);
                }
                
                // 将分类节点添加到database节点
                List<TreeNode> categories = new ArrayList<>();
                if (!tables.isEmpty()) {
                    categories.add(tablesCategory);
                }
                if (!views.isEmpty()) {
                    categories.add(viewsCategory);
                }
                
                databaseNode.setChildren(categories);
                databaseNode.setIsLeaf(false);
                databaseNodes.add(databaseNode);
            }
            
            // 设置catalog节点的子节点
            catalogNode.setChildren(databaseNodes);
            catalogNode.setIsLeaf(false);
            treeStructure.add(catalogNode);
        }
        
        return treeStructure;
    }

    @Override
    public Result<Object> getTableBasicInfo(Long datasourceId, String catalog, String database, String tableName) throws ExecutionException {
        try {
            // 获取数据源信息
            DataSource dataSource = dataSourceMapper.selectById(datasourceId);
            if (dataSource == null) {
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            // 使用StarRocks查询获取表的基本信息
            List<String> wholeSql = StarRocksTableQuerySql.getWholeSql(catalog, "", 0 , StarRocksTableQuerySql.getTableBasicInfoSql(database, tableName));
            Function<ResultSet, TableBasicInfo> resultHandler = rs -> {
                try {
                    TableBasicInfo tableBasicInfo = null;
                    while (rs.next()) {
                        tableBasicInfo = TableBasicInfo.builder().tableName(rs.getString("table_name"))
                                .tableComment(rs.getString("table_comment"))
                                .tableType(rs.getString("table_type"))
                                .tableSchema(rs.getString("table_schema"))
                                .engine(rs.getString("engine"))
                                .createTime(rs.getString("create_time"))
                                .updateTime(rs.getString("update_time"))
                                .dataLength(rs.getString("data_length"))
                                .tableRows(rs.getString("table_rows"))
                                .build();
                    }
                    return tableBasicInfo;
                }catch (SQLException e) {
                    logger.error("获取表基本信息异常: datasourceId={}, database={}, tableName={}",
                               datasourceId, database, tableName, e);
                    return null;
                }
            };
            return Result.success(new TableQueryClose<TableBasicInfo>().executeMutilSql(dataSource, wholeSql, resultHandler));
        } catch (Exception e) {
            logger.error("获取表基本信息异常: datasourceId={}, database={}, tableName={}", 
                       datasourceId, database, tableName, e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }
} 