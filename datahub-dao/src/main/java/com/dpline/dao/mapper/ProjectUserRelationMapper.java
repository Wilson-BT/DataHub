package com.dpline.dao.mapper;

import com.dpline.common.enums.ProjectRole;
import com.dpline.dao.entity.Module;
import com.dpline.dao.entity.ProjectUserRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProjectUserRelationMapper extends GenericMapper<ProjectUserRelation> {


    ProjectUserRelation selectByProjectIdAndAccess(@Param("userId") long userId,
                                                    @Param("projectId") long projectId,
                                                    @Param("projectRole") int projectRole);

    List<ProjectUserRelation> selectByUserId(@Param("userId") long userId);

    Integer deleteByProjectId(@Param("projectId") long projectId,
                          @Param("projectRole") int projectRole);

    Integer deleteByProjectIdAndUserId(@Param("projectId") long projectId,
                                       @Param("userId") long userId);
}
