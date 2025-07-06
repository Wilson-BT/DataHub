
package com.dpline.api.controller;

import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.config.Result;
import com.dpline.api.service.DataSourceService;
import com.dpline.dao.Dto.DataSourceAuthDto;
import com.dpline.datasource.BaseDataSourceParamDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;


/**
 * data source controller
 */
@RestController
@RequestMapping("/datasource")
public class DataSourceController {

    @Autowired
    private DataSourceService dataSourceService;

    /**
     * create data source
     *
     * @param baseDataSourceParamDTO datasource param
     * @return create result code
     */
    @PostMapping("/create")
    @AccessLogAnnotation()
    public Result<Object> createDataSource(@RequestBody BaseDataSourceParamDTO baseDataSourceParamDTO) {
        return dataSourceService.createDataSource(baseDataSourceParamDTO);
    }

    /**
     * updateProcessInstance data source
     *
     * @param dataSourceParam datasource param
     * @return update result code
     */
    @PostMapping(value = "/update")
    @AccessLogAnnotation()
    public Result<Object> updateDataSource(@RequestBody BaseDataSourceParamDTO dataSourceParam) {
        return dataSourceService.updateDataSource(dataSourceParam);
    }

    /**
     * query datasource with paging
     *
     * @param pageNo page number
     * @param pageSize page size
     * @return data source list page
     */
    @GetMapping("/list")
    public Result<Object> queryDataSourceListPaging(@RequestParam(value = "name", required = false) String dsName,
                                            @RequestParam("pageNo") Integer pageNo,
                                            @RequestParam("pageSize") Integer pageSize) throws ExecutionException {
        return dataSourceService.queryDataSourceListPaging(pageNo, pageSize, dsName);
    }

    @GetMapping("/authedDataSources")
    public Result<Object> queryAuthDataSourceList() throws ExecutionException {
        return dataSourceService.queryAuthDataSourceList();
    }

    @PostMapping(value = "/test")
    public Result<Object> connectionTest(@RequestBody BaseDataSourceParamDTO dataSourceParam) {
        return dataSourceService.connectionTest(dataSourceParam);
    }

    /**
     * delete datasource by id
     *
     * @return delete result
     */
    @PostMapping(value = "/delete")
    @AccessLogAnnotation()
    public Result<Object> delete(@RequestParam("ids") String ids) {
        return dataSourceService.delete(ids);
    }

    @GetMapping(value = "/unAuthedUsers")
    @AccessLogAnnotation()
    public Result<Object> queryUnAuthedUsers(@RequestParam("dataSourceId") Long dataSourceId) {
        return dataSourceService.getUnAuthedUsers(dataSourceId);
    }
    // unAuthedUsers
    @GetMapping(value = "/authedUsers")
    @AccessLogAnnotation()
    public Result<Object> getAuthedUsers(@RequestParam("dataSourceId") Long dataSourceId) {
        return dataSourceService.getAuthedUsers(dataSourceId);
    }

    @PostMapping(value = "/auth")
    public Result<Object> authUser(@RequestBody DataSourceAuthDto dataSourceAuthDto) {
        return dataSourceService.authUser(dataSourceAuthDto);
    }

}
