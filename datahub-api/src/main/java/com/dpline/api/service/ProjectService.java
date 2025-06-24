package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.ProjectDto;

public interface ProjectService {
    Result<Object> listProject(Integer pageNo, Integer pageSize, String projectName);

    Result<Object> createProject(ProjectDto projectDto);

    Result<Object> deleteProject(long projectCode);

    Result<Object> updateProject(ProjectDto projectDto);
}
