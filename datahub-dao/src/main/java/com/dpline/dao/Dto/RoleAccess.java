package com.dpline.dao.Dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class RoleAccess implements Serializable {

    private Long id;

    private String roleName;

    private String roleType;

    private String remark;

    private String[] moduleNameArray;

    private Long[] moduleIdArray;


    // 默认构造方法
    public RoleAccess() {}

}
