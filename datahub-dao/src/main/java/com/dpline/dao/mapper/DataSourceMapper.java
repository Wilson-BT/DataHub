package com.dpline.dao.mapper;

import com.dpline.dao.entity.DataSource;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DataSourceMapper extends GenericMapper<DataSource>{

    List<DataSource> queryDataSourceByName(@Param("name") String name);

    List<DataSource> listDataSourceByName(@Param("name") String name);

    Integer checkIsExistsSameName(@Param("id") Long id,@Param("name") String name);

    List<DataSource> queryDataSourceByUserId(@Param("userId") Long userId,
                                             @Param("type") String type);

    List<DataSource> listDataSourceByNameAndUser(@Param("userId") Long id,
                                                 @Param("name") String dsName);
}
