package com.dpline.dao.mapper;

import com.dpline.dao.entity.DataSourceUserRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 数据源用户关系Mapper接口
 * 继承GenericMapper，提供基础的CRUD操作
 */
public interface DataSourceUserRelationMapper extends GenericMapper<DataSourceUserRelation> {

    /**
     * 根据数据源ID查询用户关系列表
     * @param dataSourceId 数据源ID
     * @return 用户关系列表
     */
    List<DataSourceUserRelation> queryByDataSourceId(@Param("dataSourceId") Long dataSourceId);

    /**
     * 根据用户ID查询数据源关系列表
     * @param userId 用户ID
     * @return 数据源关系列表
     */
    List<DataSourceUserRelation> queryByUserId(@Param("userId") Long userId);

    /**
     * 根据数据源ID和用户ID查询关系
     * @param dataSourceId 数据源ID
     * @param userId 用户ID
     * @return 数据源用户关系
     */
    DataSourceUserRelation queryByDataSourceIdAndUserId(@Param("dataSourceId") Long dataSourceId, 
                                                         @Param("userId") Long userId);

    /**
     * 根据数据源ID删除所有关系
     * @param dataSourceId 数据源ID
     * @return 删除记录数
     */
    Integer deleteByDataSourceId(@Param("dataSourceId") Long dataSourceId);

    /**
     * 根据用户ID删除所有关系
     * @param userId 用户ID
     * @return 删除记录数
     */
    Integer deleteByUserId(@Param("userId") Long userId);

    /**
     * 批量插入数据源用户关系
     * @param relations 关系列表
     * @return 插入记录数
     */
    Integer batchInsert(@Param("relations") List<DataSourceUserRelation> relations);

    /**
     * 检查数据源用户关系是否存在
     * @param dataSourceId 数据源ID
     * @param userId 用户ID
     * @return 存在则返回大于0的数字
     */
    Integer checkExists(@Param("dataSourceId") Long dataSourceId, @Param("userId") Long userId);

    Integer deleteByBatchDataSourceIds(@Param("dataSourceIds") List<Long> idList);
}