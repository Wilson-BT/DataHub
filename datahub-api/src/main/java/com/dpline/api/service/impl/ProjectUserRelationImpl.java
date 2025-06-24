package com.dpline.api.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.dpline.api.service.ProjectUserRelationService;
import com.dpline.api.service.RoleService;
import com.dpline.common.enums.ProjectRole;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.entity.GenericModel;
import com.dpline.dao.entity.ProjectUserRelation;
import com.dpline.dao.mapper.ProjectUserRelationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class ProjectUserRelationImpl implements ProjectUserRelationService {


    @Autowired
    private RoleService roleService;

    @Autowired
    private ProjectUserRelationMapper projectUserRelationMapper;

    /**
     * 是否是项目管理员
     * @return
     */
    @Override
    public boolean projectAdmin(long userId,long projectId) {
        if (roleService.systemAdmin() ||
                projectAdminAccess(userId,
                                projectId,
                                ProjectRole.ADMIN.getCode())){
            return true;
        }
        return false;
    }

    /**
     * whether have any role access, include admin and general
     * @return
     */
    @Override
    public boolean projectAccess(long userId, long projectId) {
        return projectAdminAccess(userId, projectId, ProjectRole.ANY.getCode());
    }

    /**
     * 是否有项目xx权限
     *
     * @param projectCode
     * @return
     */
    private boolean projectAdminAccess(long userCode,long projectCode, int projectRoleCode) {
        // 根据项目编码 和 admin，确定有无这个权限
        ProjectUserRelation projectUserRelation = projectUserRelationMapper.selectByProjectIdAndAccess(
                userCode,
                projectCode,
                projectRoleCode);
        return Asserts.isNotNull(projectUserRelation);
    }

    /**
     * all authed project list
     *
     * @param userCode
     * @return
     */
    public List<ProjectUserRelation> authProjectLists(long userCode) {
        return projectUserRelationMapper.selectByUserId(userCode);
    }

    /**
     * grant access for project
     */
    @Transactional
    public void grantProject(List<ProjectUserRelation> projectUserRelationList, ProjectRole projectRole){
        try {
            if (CollectionUtil.isEmpty(projectUserRelationList) || Asserts.isNull(projectUserRelationList.get(0).getProjectId())){
                return;
            }
            // delete all project user relation
            GenericService<ProjectUserRelation> genericModelGenericService = new GenericService<>();
            projectUserRelationMapper.deleteByProjectId(projectUserRelationList.get(0).getProjectId(),
                    projectRole.getCode());
            // 插入新的记录
            genericModelGenericService.insertBatch(projectUserRelationMapper, projectUserRelationList);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void grantProject(List<ProjectUserRelation> projectUserRelationList){
        try {
            // delete all project user relation
            GenericService<ProjectUserRelation> genericModelGenericService = new GenericService<>();
            genericModelGenericService.insertBatch(projectUserRelationMapper, projectUserRelationList);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void revokeProject(List<ProjectUserRelation> projectUserRelationList){
        GenericService<ProjectUserRelation> genericModelGenericService = new GenericService<>();
        projectUserRelationList.stream().forEach(
            projectUserRelation -> {
                projectUserRelationMapper.deleteByProjectIdAndUserId(projectUserRelation.getProjectId(),
                        projectUserRelation.getUserId());
            }
        );
    }

    @Transactional
    public void revokeProject(Long projectId){
        projectUserRelationMapper.deleteByProjectId(projectId, ProjectRole.ANY.getCode());
    }

    /**
     * delete project relation
     * @param projectId
     */
    public void deleteByProjectId(long projectId) {
        projectUserRelationMapper.deleteByProjectId(projectId, ProjectRole.ADMIN.getCode());
        projectUserRelationMapper.deleteByProjectId(projectId, ProjectRole.GENERAL.getCode());
    }
}
