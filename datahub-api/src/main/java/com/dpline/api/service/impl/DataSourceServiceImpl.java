package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.DataSourceService;
import com.dpline.api.utils.PageRows;
import com.dpline.api.utils.ServiceUtil;
import com.dpline.common.enums.DbType;
import com.dpline.common.enums.RoleType;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.ExceptionUtil;
import com.dpline.common.utils.JSONUtils;
import com.dpline.dao.Dto.DataSourceAuthDto;
import com.dpline.dao.entity.DataSource;
import com.dpline.dao.entity.DataSourceUserRelation;
import com.dpline.dao.entity.User;
import com.dpline.dao.mapper.DataSourceMapper;
import com.dpline.dao.mapper.DataSourceUserRelationMapper;
import com.dpline.dao.mapper.UserMapper;
import com.dpline.datasource.BaseDataSourceParamDTO;
import com.dpline.datasource.provider.DataSourceClientProvider;
import com.dpline.datasource.ConnectionParam;
import com.dpline.datasource.util.DataSourceUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class DataSourceServiceImpl implements DataSourceService {

    private Logger logger = LoggerFactory.getLogger(DataSourceServiceImpl.class);

    @Autowired
    DataSourceMapper dataSourceMapper;

    @Autowired
    DataSourceUserRelationMapper dataSourceUserRelationMapper;

    @Autowired
    private UserMapper userMapper;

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
        dataSource.setCreateUser(ContextUtils.getUserId());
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
        Optional<User> userOpt = ContextUtils.getUser();
        if (!userOpt.isPresent()) {
            return Result.error(StatusEnum.USER_NOT_EXIST);
        }

        ServiceUtil.executePagination(pageRows, ()-> {
            User user = userOpt.get();
            List<DataSource> dataSources = new ArrayList<>();
            if(user.getRoleType().equals(RoleType.ADMIN)){
                dataSources = dataSourceMapper.listDataSourceByName(dsName);
            }else {
                dataSources = dataSourceMapper.listDataSourceByNameAndUser(user.getId(),dsName);
            }
            return Collections.singletonList(dataSources);
        });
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
        // delete datasource
        dataSourceMapper.deleteBatchIds(idList);
        dataSourceUserRelationMapper.deleteByBatchDataSourceIds(idList);
        // delete all relation
        return Result.success(StatusEnum.SUCCESS);
    }

    /**
     * 获取未鉴权的用户,超级管理员不在此范围内
     * @param dataSourceId
     * @return
     */
    @Override
    public Result<Object> getUnAuthedUsers(Long dataSourceId) {
        List<User> users = userMapper.queryUnAuthedUserByDataSourceId(dataSourceId);
        return Result.success(users);
    }

    /**
     * 获取已鉴权的用户，超级管理员始终拥有权限
     * @param dataSourceId
     * @return
     */
    @Override
    public Result<Object> getAuthedUsers(Long dataSourceId) {
        List<User> users = userMapper.queryAuthedUserByDataSourceId(dataSourceId);
        return Result.success(users);
    }

    /**
     * 用户赋权
     * @param dataSourceAuthDto 数据源授权DTO，包含数据源ID和用户ID列表
     * @return 授权结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<Object> authUser(DataSourceAuthDto dataSourceAuthDto) {
        try {
            // 参数校验
            if (Asserts.isNull(dataSourceAuthDto) || Asserts.isNull(dataSourceAuthDto.getDataSourceId())) {
                logger.error("数据源授权参数不能为空");
                return Result.error(StatusEnum.UPDATE_EXCEPTION);
            }
            
            // 获取到所有超级管理员用户
            List<User> superUsers = userMapper.querySuperUsers(1L);
            Map<Long, byte[]> superUserIdMap = superUsers.stream()
                    .collect(Collectors.toMap(User::getId, user -> new byte[1]));
            
            // 删除原有的数据源用户关系（超级管理员权限不通过此表管理）
            dataSourceUserRelationMapper.deleteByDataSourceId(dataSourceAuthDto.getDataSourceId());
            
            // 过滤掉超级管理员用户，构建新的数据源用户关系
            List<DataSourceUserRelation> newRelations = dataSourceAuthDto.getUserIds().stream()
                    .filter(userId -> !superUserIdMap.containsKey(userId)) // 排除超级管理员
                    .map(userId -> {
                        DataSourceUserRelation relation = new DataSourceUserRelation();
                        relation.setDataSourceId(dataSourceAuthDto.getDataSourceId());
                        relation.setUserId(userId);
                        relation.setStatus(1); // 设置为启用状态
                        relation.setCreateTime(new Date());
                        relation.setUpdateTime(new Date());
                        return relation;
                    })
                    .collect(Collectors.toList());
            
            // 批量插入新的授权关系
            if (!newRelations.isEmpty()) {
                dataSourceUserRelationMapper.batchInsert(newRelations);
            }
            
            logger.info("数据源[{}]用户授权成功，授权用户数：{}", 
                    dataSourceAuthDto.getDataSourceId(), newRelations.size());
            
            return Result.success(StatusEnum.SUCCESS);
            
        } catch (Exception e) {
            logger.error("数据源用户授权失败，dataSourceId: {}, error: {}", 
                    dataSourceAuthDto.getDataSourceId(), ExceptionUtil.stacktraceToString(e));
            // 事务会自动回滚
            return Result.error(StatusEnum.UPDATE_EXCEPTION);
        }
    }

    /**
     * 查询授权数据源列表
     * @return
     */
    @Override
    public Result<Object> queryAuthDataSourceList() {
        List<DataSource> authDataSourceList  = ContextUtils.getUser().map(
                user -> {
                    if (user.getRoleId() == 1) {
                        return dataSourceMapper.queryDataSourceByUserId(null,DbType.STARROCKS.name());
                    } else {
                        return dataSourceMapper.queryDataSourceByUserId(user.getId(),DbType.STARROCKS.name());
                    }
                }
        ).orElse(new ArrayList<>());
        return Result.success(authDataSourceList);
    }
}
