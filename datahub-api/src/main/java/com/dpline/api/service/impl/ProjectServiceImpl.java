package com.dpline.api.service.impl;

import cn.hutool.core.date.DateUtil;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.AccessService;
import com.dpline.api.service.ProjectService;
import com.dpline.api.service.RoleService;
import com.dpline.api.utils.ServiceUtil;
import com.dpline.common.enums.ProjectRole;
import com.dpline.common.utils.CodeGenerateUtils;
import com.dpline.common.utils.ExceptionUtil;
import com.dpline.dao.Dto.ProjectDto;
import com.dpline.dao.Dto.UserDto;
import com.dpline.dao.entity.Project;
import com.dpline.dao.entity.ProjectUserRelation;
import com.dpline.dao.mapper.ProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private AccessService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProjectUserRelationImpl projectUserRelationImpl;

    /**
     * list all projects
     * @param pageNo
     * @param pageSize
     * @param projectName
     * @return
     */
    @Override
    public Result<Object> listProject(Integer pageNo,
                                      Integer pageSize,
                                      String projectName) {
        Long userId = ContextUtils.getUserId();
        boolean isSystemAdmin = roleService.systemAdmin();
        List<Project> accessProjectList;
        if (isSystemAdmin){
            // 根据项目ID，获取到项目管理员是谁
            accessProjectList = projectMapper.getAccessProjectList(0, projectName);
        } else {
            accessProjectList = projectMapper.getAccessProjectList(userId, projectName);
        }
        HashMap<Long, ProjectDto> projectDtoHashMap = new HashMap<>();
        accessProjectList.forEach(project -> {
            ProjectDto projectDto;
            if (projectDtoHashMap.containsKey(project.getId())){
                projectDto = projectDtoHashMap.get(project.getId());
            } else {
                projectDto = new ProjectDto();
                projectDto.setProjectId(project.getId());
                projectDto.setProjectName(project.getProjectName());
                projectDto.setDescription(project.getDescription());
                projectDto.setCreateTime(DateUtil.format(project.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
                projectDto.setUpdateTime(DateUtil.format(project.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            // user project role
            if(project.getUserId().equals(ContextUtils.getUserId())){
                projectDto.setUserProjectRole(project.getProjectRole());
            }
            // if isSystemAdmin,set project admin
            if (isSystemAdmin){
                projectDto.setUserProjectRole(ProjectRole.ADMIN);
            }
            // add in user role set
            projectDto.setProjectUserSet(project.getUserId(),
                    project.getUserCode(),
                    project.getUserName(),
                    project.getProjectRole());
            projectDtoHashMap.put(project.getId(),projectDto);
        });
        List<ProjectDto> projectDtoList = projectDtoHashMap.values().stream().collect(Collectors.toList());
        return Result.success(ServiceUtil.pageHelper(projectDtoList, pageNo, pageSize));
    }

    /**
     *
     * create project
     *
     * @param projectDto
     * @return
     */
    @Transactional
    @Override
    public Result<Object> createProject(ProjectDto projectDto) {
        Project project = new Project();
        // 查看是否存在相同项目名称的项目,return false
        if(checkNameExist(0L,projectDto.getProjectName().trim())){
            return Result.error(StatusEnum.PROJECT_NAME_EXIST);
        }
        // 插入 project
        try {
            long code = CodeGenerateUtils.getInstance().genCode();
            projectDto.setProjectId(code);
            project.setId(projectDto.getProjectId());
            project.setProjectName(projectDto.getProjectName().trim());
            project.setDescription(projectDto.getDescription());
            projectMapper.insert(project);
            insertProjectUserRelation(projectDto);
            return Result.success();
        } catch (CodeGenerateUtils.CodeGenerateException e) {
            ExceptionUtil.stacktraceToString(e);
        }
        return Result.error(StatusEnum.INSERT_EXCEPTION);
    }

    /**
     * check if project is exists
     * @param projectName
     * @return
     */
    private boolean checkNameExist(long projectId, String projectName) {
        return projectMapper.existsProjectName(projectId,projectName) >= 1;
    }

    /**
     * delete project
     * @param projectId
     * @return
     */
    @Transactional
    @Override
    public Result<Object> deleteProject(long projectId) {
        // 并判断当前用户有无admin权限
        if(!projectUserRelationImpl.projectAdmin(ContextUtils.getUserId(), projectId)){
            return Result.error(StatusEnum.USER_PROJECT_NOT_AUTHED);
        }
        // TODO 需要判断项目下是否有上线的任务
        projectMapper.deleteById(projectId);
        projectUserRelationImpl.deleteByProjectId(projectId);
        return Result.success();
    }

    /**
     * update project
     * @param projectDto
     * @return
     */
    @Transactional
    @Override
    public Result<Object> updateProject(ProjectDto projectDto) {
        // project access
        if(!projectUserRelationImpl.projectAdmin(ContextUtils.getUserId(), projectDto.getProjectId())){
            return Result.error(StatusEnum.USER_PROJECT_NOT_AUTHED);
        }
        // 项目名称是否重复
        if(checkNameExist(projectDto.getProjectId(), projectDto.getProjectName().trim())){
            return Result.error(StatusEnum.PROJECT_NAME_EXIST);
        }
        // update
        Project project = new Project();
        project.setId(projectDto.getProjectId());
        project.setProjectName(projectDto.getProjectName().trim());
        project.setDescription(projectDto.getDescription());
        projectMapper.updateById(project);
        insertProjectUserRelation(projectDto);
        return Result.success();
    }

    /**
     * insert into admin user and general user
     * @param projectDto
     */
    @Transactional
    public void insertProjectUserRelation(ProjectDto projectDto) {
        // 插入admin
        List<ProjectUserRelation> adminProjectUserRelationList = projectDto.getProjectAdminUserSet().stream().map(userDto -> {
            ProjectUserRelation projectUserRelation = new ProjectUserRelation();
            projectUserRelation.setProjectRole(ProjectRole.ADMIN);
            projectUserRelation.setUserId(userDto.getUserId());
            projectUserRelation.setProjectId(projectDto.getProjectId());
            return projectUserRelation;
        }).collect(Collectors.toList());

        Map<Long, UserDto> adminUserMap = projectDto.getProjectAdminUserSet().stream().collect(Collectors.toMap(UserDto::getUserId, userDto -> userDto));

        // filter already in admin list，avoid duplicate authed
        List<UserDto> userDtoList = projectDto.getProjectGeneralUserSet().stream().filter(userDto -> {
            return !adminUserMap.containsKey(userDto.getUserId());
        }).collect(Collectors.toList());
        List<ProjectUserRelation> generalProjectUserRelationList = userDtoList.stream().map(userDto -> {
            ProjectUserRelation projectUserRelation = new ProjectUserRelation();
            projectUserRelation.setProjectId(projectDto.getProjectId());
            projectUserRelation.setUserId(userDto.getUserId());
            projectUserRelation.setProjectRole(ProjectRole.GENERAL);
            return projectUserRelation;
        }).collect(Collectors.toList());
        projectUserRelationImpl.revokeProject(projectDto.getProjectId());
        projectUserRelationImpl.grantProject(adminProjectUserRelationList);
        projectUserRelationImpl.grantProject(generalProjectUserRelationList);

    }

}
