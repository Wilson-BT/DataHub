package com.dpline.dao.Dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.dpline.dao.entity.Role;
import lombok.Data;

import java.util.List;

@Data
public class RoleDto extends Role {

    List<Long> newModuleIdArray;
}
