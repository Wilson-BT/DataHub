package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.RoleService;
import com.dpline.api.utils.PageRows;
import com.dpline.api.utils.ServiceUtil;
import com.dpline.common.enums.RoleType;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.RoleAccess;
import com.dpline.dao.entity.GenericModel;
import com.dpline.dao.entity.Role;
import com.dpline.dao.entity.RoleModuleRelation;
import com.dpline.dao.mapper.RoleMapper;
import com.dpline.dao.mapper.RoleModuleRelationsMapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    RoleMapper roleMapper;

    @Autowired
    RoleModuleRelationsMapper roleModuleRelationsMapper;


    @Transactional
    @Override
    public Result<Object> createRole(RoleAccess roleAccess) throws ExecutionException {
        // role name can`t be empty
        if(StringUtils.isBlank(roleAccess.getRoleName())){
            return Result.error(StatusEnum.ROLE_NOT_EXIST);
        }
        // same role name should not exists
        if (Asserts.isNotNull(roleMapper.getRoleByName(roleAccess.getRoleName()))){
            return Result.error(StatusEnum.ROLE_EXIST);
        }
        GenericService<GenericModel> relationGenericService = new GenericService<>();
        Role role = new Role();
        role.setRoleName(roleAccess.getRoleName());
        role.setRoleType(RoleType.GENERAL);
        role.setRemark(roleAccess.getRemark());
        // 先插入角色
        List<GenericModel> roleModuleRelations = new ArrayList<>();
        relationGenericService.insert(roleMapper, role);
        for(Long moduleId : roleAccess.getModuleIdArray()){
            roleModuleRelations.add(RoleModuleRelation.builder()
                    .moduleId(moduleId)
                    .roleId(role.getId())
                    .build());
        }
        relationGenericService.insertBatch(roleModuleRelationsMapper, roleModuleRelations);
        return Result.success(StatusEnum.SUCCESS);
    }

    /**
     * delete role and relation
     * @param ids
     * @return
     */
    @Transactional
    @Override
    public Result<Object> deleteRole(String ids) {
        // TODO 如果角色已经被绑定了，则不能删除, 需要等到用户模块做完来完善
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
        if (idList.isEmpty()){
            Result.error(StatusEnum.ROLE_NOT_EXIST);
        }
        // delete role
        roleMapper.deleteBatchIds(idList);
        // delete all relation
        roleModuleRelationsMapper.deleteByBatchRoleIds(idList);
        return Result.success(StatusEnum.SUCCESS);
    }

    @Override
    public Result<Object> updateRole(RoleAccess roleAccess) throws ExecutionException {
        // 首先将角色的信息更新
        // 根据ID 查询所有的权限以及角色信息
        // 用户已经存在
        Role role = roleMapper.selectById(roleAccess.getId());
        boolean ifExists = roleMapper.selectByIdAndName(roleAccess.getId(), roleAccess.getRoleName());
        if (!role.getRoleName().equals(roleAccess.getRoleName()) && ifExists){
           return Result.error(StatusEnum.ROLE_EXIST);
        }
        if(!role.getRoleName().equals(roleAccess.getRoleName()) || !role.getRemark().equals(roleAccess.getRemark())){
            // 更新角色信息
            role.setRoleName(roleAccess.getRoleName());
            role.setRemark(roleAccess.getRemark());
            roleMapper.updateById(role);
        }
        // 先删除原来的关系
        roleModuleRelationsMapper.deleteByBatchRoleIds(Collections.singletonList(role.getId()));
        // 然后插入新的关系
        GenericService<RoleModuleRelation> genericModelGenericService = new GenericService<>();
        genericModelGenericService.insertBatch(roleModuleRelationsMapper, Arrays.stream(roleAccess.getModuleIdArray()).map(aLong -> {
            return RoleModuleRelation.builder()
                    .roleId(role.getId())
                    .moduleId(aLong)
                    .build();
        }).collect(Collectors.toList()));
        return Result.success(StatusEnum.SUCCESS);
    }

    /**
     * 获取角色列表
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public Result<Object> getRoleList(Integer pageNo, Integer pageSize, String role) throws ExecutionException {
        PageRows pageRows = PageRows.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
        ServiceUtil.executePagination(pageRows, ()-> Collections.singletonList(roleMapper.getRoleList(role)));
        return Result.success(pageRows);
    }

    /**
     * 名字列表
     *
     * @return
     */
    @Override
    public Result<Object> nameList() {
        return Result.success(roleMapper.getNameList());
    }

    /**
     * 检查是否是系统管理员
     * @return
     */
    @Override
    public boolean systemAdmin() {
        Long roleId = ContextUtils.getUser().get().getRoleId();
        Role role = roleMapper.selectById(roleId);
        return RoleType.ADMIN.equals(role.getRoleType());
    }

}
