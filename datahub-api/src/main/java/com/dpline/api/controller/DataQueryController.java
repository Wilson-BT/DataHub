package com.dpline.api.controller;

import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.request.SqlExecuteRequest;
import com.dpline.api.service.DataQueryService;
import com.dpline.api.service.SessionConnectionManager;
import com.dpline.api.tablequery.TableQueryNoClose;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.StringUtils;
import com.dpline.dao.Dto.NoteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * 数据查询控制器
 * 提供数据查询相关的RESTful接口
 *
 * @author DataHub Team
 */
@RestController
@RequestMapping("/dataQuery")
public class DataQueryController {

    private static final Logger logger = LoggerFactory.getLogger(DataQueryController.class);

    @Autowired
    private DataQueryService dataQueryService;

    @Autowired
    private SessionConnectionManager sessionConnectionManager;

    /**
     * 执行SQL查询
     *
     * @return 查询结果
     */
    @GetMapping("/getDataBaseTree")
    @AccessLogAnnotation(ignoreResponse = false)
    public Result<Object> executeQuery(@RequestParam("dataSourceId") Long dataSourceId) throws ExecutionException {
        
        return dataQueryService.getDatabaseTree(dataSourceId);
    }

    /**
     * 获取数据库列表
     *
     * @param dataSourceId 数据源ID
     * @return 数据库列表
     */
    @GetMapping("/databases")
    @AccessLogAnnotation()
    public Result<Object> getDatabases(@RequestParam("dataSourceId") Long dataSourceId) throws ExecutionException {
        if (Asserts.isNull(dataSourceId)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        
        return dataQueryService.getDatabases(dataSourceId);
    }

    /**
     * 获取数据表列表
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @return 数据表列表
     */
    @GetMapping("/tables")
    @AccessLogAnnotation()
    public Result<Object> getTables(@RequestParam("dataSourceId") Long dataSourceId,
                                   @RequestParam("database") String database) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        
        return dataQueryService.getTables(dataSourceId, database);
    }

    /**
     * 获取表结构信息
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @return 表结构信息
     */
    @GetMapping("/tableSchema")
    @AccessLogAnnotation()
    public Result<Object> getTableSchema(@RequestParam("dataSourceId") Long dataSourceId,
                                        @RequestParam("database") String database,
                                        @RequestParam("tableName") String tableName) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        
        return dataQueryService.getTableSchema(dataSourceId, database, tableName);
    }

    /**
     * 预览表数据
     *
     * @param dataSourceId 数据源ID
     * @param database 数据库名称
     * @param tableName 表名
     * @param limit 限制条数，默认100
     * @return 表数据预览
     */
    @GetMapping("/preview")
    @AccessLogAnnotation()
    public Result<Object> previewTableData(@RequestParam("dataSourceId") Long dataSourceId,
                                          @RequestParam("database") String database,
                                          @RequestParam("tableName") String tableName,
                                          @RequestParam(value = "limit", defaultValue = "100") Integer limit) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        
        return dataQueryService.previewTableData(dataSourceId, database, tableName, limit);
    }

    /**
     * 验证SQL语法
     *
     * @param validateRequest 验证请求参数
     * @return 验证结果
     */

    /**
     * 获取查询历史
     *
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param keyword 关键词搜索
     * @return 查询历史列表
     */
    @GetMapping("/history")
    @AccessLogAnnotation()
    public Result<Object> getQueryHistory(@RequestParam("pageNo") Integer pageNo,
                                         @RequestParam("pageSize") Integer pageSize,
                                         @RequestParam(value = "keyword", required = false) String keyword) throws ExecutionException {
        return dataQueryService.getQueryHistory(pageNo, pageSize, keyword);
    }

    /**
     * 导出查询结果
     *
     * @return 导出结果
     */
    @PostMapping("/export")
    @AccessLogAnnotation()
    public void exportQueryResult(@RequestBody SqlExecuteRequest request,HttpServletResponse response) throws ExecutionException {
        this.dataQueryService.downloadSqlExecute(request, response);
    }


    @GetMapping("/getCatalogList")
    @AccessLogAnnotation()
    public Result<Object> getCatalogList(@RequestParam("dataSourceId") Long dataSourceId) throws ExecutionException {
        if (Asserts.isNull(dataSourceId)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getCatalogList(dataSourceId);
    }

    /**
     * 获取数据源连接状态
     *
     * @param dataSourceId 数据源ID
     * @return 连接状态
     */
    @GetMapping("/connectionStatus")
    @AccessLogAnnotation()
    public Result<Object> getConnectionStatus(@RequestParam("dataSourceId") Long dataSourceId) throws ExecutionException {
        if (Asserts.isNull(dataSourceId)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getConnectionStatus(dataSourceId);
    }

    @GetMapping("/getDatabaseList")
    @AccessLogAnnotation()
    public Result<Object> getDatabaseList(@RequestParam("dataSourceId") Long dataSourceId,
                                         @RequestParam("catalog") String catalog) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(catalog)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getDatabaseList(dataSourceId, catalog);
    }


    @GetMapping("/getDatabaseNameList")
    @AccessLogAnnotation()
    public Result<List<String>> getDatabaseNameList(@RequestParam("dataSourceId") Long dataSourceId,
                                         @RequestParam("catalog") String catalog) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(catalog)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getDatabaseNameList(dataSourceId, catalog);
    }

    @GetMapping("/getTablesAndViews")
    @AccessLogAnnotation()
    public Result<Object> getTablesAndViews(@RequestParam("dataSourceId") Long dataSourceId,
                                          @RequestParam("catalog") String catalog,
                                          @RequestParam("catalogType") String catalogType,
                                          @RequestParam("database") String database) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(catalog) || StringUtils.isBlank(database)) {
            return Result.error(com.dpline.api.enums.StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getTablesAndViews(dataSourceId, catalog, database,catalogType);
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
    @GetMapping("/getTableStructure")
    @AccessLogAnnotation()
    public Result<Object> getTableStructure(@RequestParam("dataSourceId") Long dataSourceId,
                                           @RequestParam(value = "catalog") String catalog,
                                           @RequestParam(value = "catalogType") String catalogType,
                                           @RequestParam("database") String database,
                                           @RequestParam("tableName") String tableName) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getTableStructure(dataSourceId, catalog, catalogType, database, tableName);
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
    @GetMapping("/getTableDDL")
    @AccessLogAnnotation()
    public Result<Object> getTableDDL(@RequestParam("dataSourceId") Long dataSourceId,
                                     @RequestParam(value = "catalog", required = false) String catalog,
                                     @RequestParam("database") String database,
                                     @RequestParam("tableName") String tableName) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getTableDDL(dataSourceId, catalog, database, tableName);
    }

    /**
     * 获取表数据预览
     *
     * @param dataSourceId 数据源ID
     * @param catalog catalog名称（可选）
     * @param database 数据库名称
     * @param tableName 表名
     * @param limit 限制条数，默认50
     * @return 表数据预览
     */
    @GetMapping("/getTablePreview")
    @AccessLogAnnotation()
    public Result<Object> getTablePreview(@RequestParam("dataSourceId") Long dataSourceId,
                                         @RequestParam(value = "catalog", required = false) String catalog,
                                         @RequestParam("database") String database,
                                         @RequestParam("tableName") String tableName,
                                         @RequestParam(value = "limit", defaultValue = "50") Integer limit) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getTablePreview(dataSourceId, catalog, database, tableName, limit);
    }

    /**
     * 执行SQL查询（支持catalog和自动会话管理）
     *
     * @param sqlRequest SQL查询请求参数
     * @return 查询结果
     */
    @PostMapping("/executeSql")
    @AccessLogAnnotation(ignoreResponse = true)
    public Result<Object> executeSql(@RequestBody SqlExecuteRequest sqlRequest) throws ExecutionException {
        // 参数校验
        if (Asserts.isNull(sqlRequest.getDataSourceId()) || StringUtils.isBlank(sqlRequest.getSql())) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        // 检查是否提供了 sessionId，如果有则使用自动会话管理
        String sessionId = sqlRequest.getSessionId();
        if (StringUtils.isNotBlank(sessionId)) {
            // 使用自动会话管理执行SQL
            return dataQueryService.executeSqlWithConnection(sqlRequest);
        } else {
            // 没有sessionId，使用原始实现
            return dataQueryService.executeSql(sqlRequest);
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
    @GetMapping("/searchTables")
    @AccessLogAnnotation()
    public Result<Object> searchTables(@RequestParam("dataSourceId") Long dataSourceId,
                                      @RequestParam(value = "catalog", required = false) String catalog,
                                      @RequestParam("keyword") String keyword) throws ExecutionException {
        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(keyword)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        
        return dataQueryService.searchTables(dataSourceId,catalog,keyword);
    }

    /**
     * 释放会话连接
     * 当前端tab页面关闭时调用，释放对应的数据库连接
     * 支持单个sessionId或多个sessionId（用逗号分隔）
     *
     * @param sessionId 会话ID，支持单个ID或多个ID用逗号分隔
     * @return 释放结果
     */
    @PostMapping("/releaseSessions")
    @AccessLogAnnotation()
    public Result<Object> releaseSessions(@RequestParam("sessionIds") String sessionId) {
        if (StringUtils.isBlank(sessionId)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        
        try {
            // 支持批量释放：如果sessionId包含逗号，则按逗号分割处理多个session
            String[] sessionIds = sessionId.split(",");
            int successCount = 0;
            int totalCount = sessionIds.length;
            
            for (String id : sessionIds) {
                String trimmedId = id.trim();
                if (StringUtils.isNotBlank(trimmedId)) {
                    try {
                        sessionConnectionManager.closeSession(trimmedId);
                        successCount++;
                        logger.info("会话连接已释放: {}", trimmedId);
                    } catch (Exception e) {
                        logger.error("释放会话连接失败: {}", trimmedId, e);
                    }
                }
            }
            
            if (successCount == totalCount) {
                return Result.success(String.format("成功释放 %d 个会话连接", successCount));
            } else {
                return Result.success(String.format("释放会话连接完成，成功: %d，失败: %d", successCount, totalCount - successCount));
            }
        } catch (Exception e) {
            logger.error("批量释放会话连接失败: {}", sessionId, e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }

    @PostMapping("/releaseSession")
    @AccessLogAnnotation()
    public Result<Object> releaseSession(@RequestParam("sessionId") String sessionId) {
        if (StringUtils.isBlank(sessionId)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }

        try {
            // 支持批量释放：如果sessionId包含逗号，则按逗号分割处理多个session
            String[] sessionIds = sessionId.split(",");
            int successCount = 0;
            int totalCount = sessionIds.length;

            for (String id : sessionIds) {
                String trimmedId = id.trim();
                if (StringUtils.isNotBlank(trimmedId)) {
                    try {
                        sessionConnectionManager.closeSession(trimmedId);
                        successCount++;
                        logger.info("会话连接已释放: {}", trimmedId);
                    } catch (Exception e) {
                        logger.error("释放会话连接失败: {}", trimmedId, e);
                    }
                }
            }

            if (successCount == totalCount) {
                return Result.success(String.format("成功释放 %d 个会话连接", successCount));
            } else {
                return Result.success(String.format("释放会话连接完成，成功: %d，失败: %d", successCount, totalCount - successCount));
            }
        } catch (Exception e) {
            logger.error("批量释放会话连接失败: {}", sessionId, e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }


    /**
     * 清理旧会话连接
     * 页面加载时调用，清理指定时间之前创建的旧会话连接
     *
     * @return 清理结果
     */
    @PostMapping("/cleanupOldSessions")
    @AccessLogAnnotation()
    public Result<Object> cleanupOldSessions() {
        try {
            return Result.success(dataQueryService.cleanAllSessions());
        } catch (Exception e) {
            logger.error("清理旧会话失败", e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }

    @PostMapping("/stopSqlExecution")
    @AccessLogAnnotation()
    public Result<Object> stopSqlExecution(@RequestParam("sessionId") String sessionId) {
        try {
            boolean stopResult = dataQueryService.stopSqlExecution(sessionId);
            return Result.success(stopResult);
        } catch (Exception e) {
            logger.error("清理旧会话失败", e);
            return Result.error(StatusEnum.INTERNAL_SERVER_ERROR_ARGS);
        }
    }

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
    @GetMapping("/table/basic-info")
    @AccessLogAnnotation()
    public Result<Object> getTableBasicInfo(@RequestParam("datasourceId") Long datasourceId,
                                           @RequestParam("catalog") String catalog,
                                           @RequestParam("database") String database,
                                           @RequestParam("tableName") String tableName) throws ExecutionException {
        if (Asserts.isNull(datasourceId) || StringUtils.isBlank(database) || StringUtils.isBlank(tableName)) {
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
        return dataQueryService.getTableBasicInfo(datasourceId, catalog, database, tableName);
    }

}
