package com.dpline.dao.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 数据源授权请求DTO
 */
@Data
@AllArgsConstructor
public class DataSourceAuthDto implements Serializable {
    
    /**
     * 数据源ID
     */
    Long dataSourceId;
    
    /**
     * 用户ID列表
     */
    List<Long> userIds;

    public DataSourceAuthDto() {
    }
} 