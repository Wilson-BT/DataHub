package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.DataSourceAuthDto;
import com.dpline.datasource.BaseDataSourceParamDTO;

import java.util.Map;
import java.util.concurrent.ExecutionException;

public interface DataSourceService {
    Result<Object> createDataSource(BaseDataSourceParamDTO dataSourceParam);

    Result<Object> updateDataSource(BaseDataSourceParamDTO dataSourceParam);

    Map<String, Object> queryDataSource(int id);

    Map<String, Object> queryDataSourceList(int ordinal);

    Result<Object> queryDataSourceListPaging(Integer pageNo, Integer pageSize, String dsName) throws ExecutionException;

    Result<Object> connectionTest(BaseDataSourceParamDTO dataSourceParam);

    Result<Object> delete(String ids);

    Result<Object> getUnAuthedUsers(Long dataSourceId);

    Result<Object> getAuthedUsers(Long dataSourceId);

    Result<Object> authUser(DataSourceAuthDto dataSourceAuthDto);

    Result<Object> queryAuthDataSourceList();

}
