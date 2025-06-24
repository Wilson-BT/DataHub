package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.service.DataSourceService;
import com.dpline.api.utils.PageRows;
import com.dpline.api.utils.ServiceUtil;
import com.dpline.common.enums.DbType;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.ExceptionUtil;
import com.dpline.common.utils.JSONUtils;
import com.dpline.dao.entity.DataSource;
import com.dpline.dao.entity.GenericModel;
import com.dpline.dao.mapper.DataSourceMapper;
import com.dpline.datasource.BaseDataSourceParamDTO;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class DataSourceServiceImpl implements DataSourceService {

    private Logger logger = LoggerFactory.getLogger(DataSourceServiceImpl.class);

    @Autowired
    DataSourceMapper dataSourceMapper;
    @Override
    public Result<Object> createDataSource(BaseDataSourceParamDTO dataSourceParam) {
        // 创建数据源
        DataSourceUtils.checkDatasourceParam(dataSourceParam);
        Result<Object> result = new Result<>();
        // check name can use or not
        if (checkName(dataSourceParam.getName())) {
            Result.error(StatusEnum.DATASOURCE_EXIST);
            return result;
        }
        // check connect
        ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dataSourceParam);
        Result<Object> isConnection = checkConnection(dataSourceParam.getType(), connectionParam);
        if (StatusEnum.SUCCESS.getCode() != isConnection.getCode()) {
            return result;
        }

        // build datasource
        DataSource dataSource = new DataSource();
        dataSource.setName(dataSourceParam.getName().trim());
        dataSource.setNote(dataSourceParam.getNote());
        dataSource.setType(dataSourceParam.getType().name());
        dataSource.setConnectionParams(JSONUtils.toJsonString(connectionParam));
        dataSource.setOriginParams(JSONUtils.toJsonString(dataSourceParam));
        try {
            dataSourceMapper.insert(dataSource);
            return Result.success(StatusEnum.SUCCESS);
        } catch (DuplicateKeyException ex) {
            logger.error("Create datasource error.", ex);
            return Result.success(StatusEnum.DATASOURCE_INSERT_EXIST);
        }
    }

    private boolean checkName(String name) {
        List<DataSource> queryDataSource = dataSourceMapper.queryDataSourceByName(name.trim());
        return queryDataSource != null && !queryDataSource.isEmpty();
    }

    public Result<Object> checkConnection(DbType type, ConnectionParam connectionParam) {
        Result<Object> result = Result.success(StatusEnum.SUCCESS);
        try (Connection connection = DataSourceClientProvider.getInstance().getConnection(type, connectionParam)) {
            if (connection == null) {
                result = Result.error(StatusEnum.CONNECTION_TEST_FAILURE);
            }
            return result;
        } catch (Exception e) {
            String message = Optional.of(e).map(Throwable::getCause)
                    .map(Throwable::getMessage)
                    .orElse(e.getMessage());
            logger.error("datasource test connection error, dbType:{}, connectionParam:{}, message:{}.", type, connectionParam, message);
            return Result.error(StatusEnum.CONNECTION_TEST_FAILURE);
        }
    }

    @Override
    public Result<Object> updateDataSource(BaseDataSourceParamDTO dataSourceParam) {
        // 创建数据源
        DataSourceUtils.checkDatasourceParam(dataSourceParam);
        Result<Object> result = new Result<>();
        // check name can use or not
        if (checkExists(dataSourceParam.getId(),dataSourceParam.getName())) {
            Result.error(StatusEnum.DATASOURCE_EXIST);
            return result;
        }
        // check connect
        ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dataSourceParam);
        Result<Object> isConnection = checkConnection(dataSourceParam.getType(), connectionParam);
        if (StatusEnum.SUCCESS.getCode() != isConnection.getCode()) {
            return result;
        }
        // 然后再进行更新
        DataSource dataSource = new DataSource();
        dataSource.setId(dataSourceParam.getId());
        dataSource.setName(dataSourceParam.getName().trim());
        dataSource.setNote(dataSourceParam.getNote());
        dataSource.setType(dataSourceParam.getType().name());
        dataSource.setConnectionParams(JSONUtils.toJsonString(connectionParam));
        dataSource.setOriginParams(JSONUtils.toJsonString(dataSourceParam));
        dataSourceMapper.updateById(dataSource);
        return Result.success(StatusEnum.SUCCESS);
    }

    private boolean checkExists(Long id,String name) {
        Integer i = dataSourceMapper.checkIsExistsSameName(id, name);
        return Asserts.isNotNull(i) && i > 0;
    }

    @Override
    public Map<String, Object> queryDataSource(int id) {
        return null;
    }

    @Override
    public Map<String, Object> queryDataSourceList(int ordinal) {
        return null;
    }

    @Override
    public Result<Object> queryDataSourceListPaging(Integer pageNo, Integer pageSize, String dsName) throws ExecutionException {
        // 根据名字查询
        PageRows pageRows = PageRows.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
        ServiceUtil.executePagination(pageRows, ()-> Collections.singletonList(dataSourceMapper.listDataSourceByName(dsName)));
        return Result.success(pageRows);
    }

    @Override
    public Result<Object> connectionTest(BaseDataSourceParamDTO dataSourceParam) {
        // 检查参数
        try {
            DataSourceUtils.checkDatasourceParam(dataSourceParam);
            ConnectionParam connectionParam = DataSourceUtils.buildConnectionParams(dataSourceParam);
            return checkConnection(dataSourceParam.getType(), connectionParam);
        } catch (Exception exception){
            logger.error(ExceptionUtil.stacktraceToString(exception));
        }
        return Result.error(StatusEnum.CONNECTION_TEST_FAILURE);
    }

    @Override
    public Result<Object> delete(String ids) {
        // 删除数据
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
        if (idList.isEmpty()){
            Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
        }
        // delete role
        dataSourceMapper.deleteBatchIds(idList);
        // delete all relation
        return Result.success(StatusEnum.SUCCESS);
    }
}
