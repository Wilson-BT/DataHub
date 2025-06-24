package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("dt_module")
public class Module extends GenericModel {

    /**
     * Chinese name
     */
    @TableField("chinese_name")
    private String chineseName;

    /**
     * english name
     */
    @TableField("english_name")
    private String englishName;

    /**
     * parent id
     */
    @TableField("parent_id")
    private Long parentId;

}
