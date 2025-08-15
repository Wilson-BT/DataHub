package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@Data
@TableName("dt_datasource")
public class DataSource extends GenericModel {

    @TableField(value = "name")
    private String name;

    @TableField(value = "type")
    private String type;

    @TableField(value = "note")
    private String note;

    @TableField(value = "connection_params")
    private String connectionParams;

    @TableField(value = "origin_params")
    private String originParams;

    @TableField(value = "create_user")
    private Long createUser;


}
