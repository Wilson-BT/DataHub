package com.dpline.dao.Dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TableBasicInfo {

    private String tableName;

    private String tableSchema;

    private String tableType;

    private String engine;

    private String createTime;

    private String updateTime;

    private String tableComment;

    private String dataLength;

    private String tableRows;

}
