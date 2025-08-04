package com.dpline.dao.mapper;

import com.dpline.dao.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface RoleMapper extends GenericMapper<Role> {

    Role getRoleByName(@Param("roleName") String roleName);

    List<Role> getRoleList(@Param("roleName") String roleName);

    boolean selectByIdAndName(@Param("id") Long id,@Param("roleName") String roleName);

    List<Role> getNameList();

    List<Long> getModuleIdsByNameList(@Param("moduleNameArray") List<String> moduleNameArray);
}
