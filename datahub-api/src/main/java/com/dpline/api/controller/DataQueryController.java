package com.dpline.api.controller;

import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.request.SqlExecuteRequest;
import com.dpline.api.service.DataQueryService;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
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

    @Autowired
    private DataQueryService dataQueryService;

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
     * 执行SQL查询（支持catalog）
     *
     * @param sqlRequest SQL查询请求参数
     * @return 查询结果
     */
    @PostMapping("/executeSql")
    @AccessLogAnnotation(ignoreResponse = true)
    public Result<Object> executeSql(@RequestBody SqlExecuteRequest sqlRequest) throws ExecutionException {
//        int limit = sqlRequest.getLimit() > 0 ? sqlRequest.getLimit() : 100;
        // 参数校验
        return dataQueryService.executeSql(sqlRequest);
    }

//    @PostMapping({"downloadSqlExecute"})
//    public void downloadSqlExecute(@RequestBody SqlExecuteRequest request, HttpServletResponse response) throws Exception {
//        this.dataQueryService.downloadSqlExecute(request, response);
//    }

//    /**
//     * 验证SQL语法（支持catalog）
//     *
//     * @param validateRequest 验证请求参数
//     * @return 验证结果
//     */
//    @PostMapping("/validateSql")
//    @AccessLogAnnotation()
//    public Result<Object> validateSqlWithCatalog(@RequestBody Map<String, Object> validateRequest) throws ExecutionException {
//        // 获取参数
//        Long dataSourceId = Long.valueOf(validateRequest.get("dataSourceId").toString());
//        String catalog = (String) validateRequest.get("catalog");
//        String sql = (String) validateRequest.get("sql");
//
//        // 参数校验
//        if (Asserts.isNull(dataSourceId) || StringUtils.isBlank(catalog) || StringUtils.isBlank(sql)) {
//            return Result.error(StatusEnum.SELECT_EXCEPTION);
//        }
//
//        return dataQueryService.validateSqlWithCatalog(dataSourceId, catalog, sql);
//    }

}
