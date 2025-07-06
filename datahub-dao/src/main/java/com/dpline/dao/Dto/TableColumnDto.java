package com.dpline.dao.Dto;

import lombok.Data;

/**
 * 表字段信息DTO
 * 
 * @author DataHub Team
 */
@Data
public class TableColumnDto {
    
    /**
     * 字段名称
     */
    private String name;
    
    /**
     * 字段类型
     */
    private String type;
    
    /**
     * 是否可为空
     */
    private Boolean nullable;
    
    /**
     * 字段注释
     */
    private String comment;
    
    /**
     * 是否为主键
     */
    private Boolean isPrimaryKey;
    
    /**
     * 默认值
     */
    private String defaultValue;

}
