package com.dpline.dao.mapper;

import com.dpline.dao.entity.RoleModuleRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RoleModuleRelationsMapper extends GenericMapper<RoleModuleRelation> {

    Integer deleteByBatchRoleIds(@Param("idList") List<Long> idList);

    List<RoleModuleRelation> selectByRoleId(@Param("roleId") Long roleId);

}
