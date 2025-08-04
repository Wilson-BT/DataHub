package com.dpline.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dpline.dao.entity.Module;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ModuleMapper extends GenericMapper<Module> {

    /**
     * 查询
     * @param userId
     * @return
     */
    List<Module> selectAllAccessModule(@Param("userId") Long userId);


    List<Module> selectAllAccessModuleByRoleId(@Param("roleId") Long roleId);


}
