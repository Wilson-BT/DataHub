package com.dpline.dao.mapper;

import com.dpline.dao.entity.Module;
import com.dpline.dao.entity.Project;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProjectMapper extends GenericMapper<Project> {

    List<Project> getAccessProjectList(@Param("userId") long userId,
                                       @Param("projectName") String projectName);

    int existsProjectName(
            @Param("projectId") long projectId,
            @Param("projectName") String projectName);
}
