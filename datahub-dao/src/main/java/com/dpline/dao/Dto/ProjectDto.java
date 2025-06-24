package com.dpline.dao.Dto;

import com.dpline.common.enums.ProjectRole;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

@Data
@AllArgsConstructor
public class ProjectDto implements Serializable {

    Long projectId;

    String projectName;

    String description;

    String createTime;

    String updateTime;

    ProjectRole userProjectRole;
    /**
     * all authed admin user
     */
    List<UserDto> projectAdminUserSet = new LinkedList<>();

    /**
     * all authed general user
     */
    List<UserDto> projectGeneralUserSet = new LinkedList<>();


    Integer userCount = this.projectAdminUserSet.size() + this.projectGeneralUserSet.size();


    public ProjectDto() {
    }

    public void setProjectUserSet(Long userId,String userCode,String userName,ProjectRole projectRole){
        UserDto userDto = new UserDto();
        userDto.setUserCode(userCode);
        userDto.setUserName(userName);
        userDto.setUserId(userId);
        if(ProjectRole.ADMIN.equals(projectRole)){
            projectAdminUserSet.add(userDto);
        } else {
            projectGeneralUserSet.add(userDto);
        }
    }

    public Integer getUserCount(){
        this.userCount = this.projectAdminUserSet.size() + this.projectGeneralUserSet.size();
        return this.userCount;
    }


}
