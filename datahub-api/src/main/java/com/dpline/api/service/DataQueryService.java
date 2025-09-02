package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.api.request.SqlExecuteRequest;
import com.dpline.common.enums.DbType;
import com.dpline.dao.Dto.TreeNode;
import com.dpline.datasource.ConnectionParam;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * 数据查询服务接口
 * 提供数据查询相关的业务逻辑
 *
 * @author DataHub Team
 */
public interface DataQueryService {


    /**
     * 获取数据库列表
     *
     * @param dataSourceId 数据源ID
     * @return 数据库列表
     */
    Result<Object> getDatabases(Long dataSourceId) throws ExecutionException;

    /**
     * 获取数据表列表
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @return 数据表列表
     */
    Result<Object> getTables(Long dataSourceId, String database) throws ExecutionException;

    /**
     * 获取表结构信息
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @return 表结构信息
     */
    Result<Object> getTableSchema(Long dataSourceId, String database, String tableName) throws ExecutionException;

    /**
     * 预览表数据
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @param limit 限制条数
     * @return 表数据预览
     */
    Result<Object> previewTableData(Long dataSourceId, String database, String tableName, Integer limit) throws ExecutionException;

    /**
     * 获取查询历史
     *
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param keyword 关键词搜索
     * @return 查询历史列表
     */
    Result<Object> getQueryHistory(Integer pageNo, Integer pageSize, String keyword) throws ExecutionException;

    /**
     * 导出查询结果
     *
     * @param dataSourceId 数据源ID
     * @param sql SQL语句
     * @param format 导出格式
     * @return 导出结果
     */
    Result<Object> exportQueryResult(Long dataSourceId, String sql, String format) throws ExecutionException;

    /**
     * 获取数据源连接状态
     *
     * @param dataSourceId 数据源ID
     * @return 连接状态
     */
    Result<Object> getConnectionStatus(Long dataSourceId) throws ExecutionException;

    /**
     * 执行SQL查询（支持catalog）
     *
     * @param sqlExecuteRequest 数据源ID
     * @return 查询结果
     */
    Result<Object> executeSql(SqlExecuteRequest sqlExecuteRequest) throws ExecutionException;

//    /**
//     * 使用会话管理执行SQL查询
//     *
//     * @param sqlExecuteRequest SQL执行请求
//     * @param sessionId 会话ID
//     * @return 查询结果
//     */
//    Result<Object> executeSqlWithSession(SqlExecuteRequest sqlExecuteRequest) throws ExecutionException;

    /**
     * 获取数据库树
     *
     * @param dataSourceId 数据源ID
     * @return 数据库树
     */
    Result<Object> getDatabaseTree(Long dataSourceId) throws ExecutionException;

    /**
     * 获取Catalog列表
     *
     * @param dataSourceId 数据源ID
     * @return Catalog列表
     */
    Result<Object> getCatalogList(Long dataSourceId);

    /**
     * 获取数据库列表
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称
     * @return 数据库列表
     */
    Result<Object> getDatabaseList(Long dataSourceId, String catalog);

    /**
     * 获取表和视图列表
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称
     * @param database 数据库名称
     * @return 表和视图列表
     */
    Result<Object> getTablesAndViews(Long dataSourceId, String catalog, String database,String catalogType);

    Result<Object> getTablePreview(Long dataSourceId, String catalog, String database, String tableName, Integer limit);

    Result<Object> getTableStructure(Long dataSourceId, String catalog, String catalogType, String database, String tableName) throws ExecutionException;

    Result<Object> getTableDDL(Long dataSourceId, String catalog, String database, String tableName);

    void downloadSqlExecute(SqlExecuteRequest request, HttpServletResponse response);

    Result<List<String>> getDatabaseNameList(Long dataSourceId, String catalog) throws ExecutionException;
    
    /**
     * 搜索表名
     * 根据关键词搜索表名，返回与树形结构一致的数据格式
     *
     * @param dataSourceId 数据源ID
     * @param keyword 搜索关键词
     * @return 符合条件的表结构树
     */
    Result<Object> searchTables(Long dataSourceId,String catalog, String keyword) throws ExecutionException;

    int cleanAllSessions();

    boolean stopSqlExecution(String sessionId) throws Exception;

    Result<Object> executeSqlWithConnection(SqlExecuteRequest sqlRequest);

    /**
     * 获取表基本信息
     * 用于悬浮卡片显示表的基本统计信息
     *
     * @param datasourceId 数据源ID
     * @param catalog catalog名称
     * @param database 数据库名称
     * @param tableName 表名
     * @return 表基本信息
     */
    Result<Object> getTableBasicInfo(Long datasourceId, String catalog, String database, String tableName) throws ExecutionException;
}