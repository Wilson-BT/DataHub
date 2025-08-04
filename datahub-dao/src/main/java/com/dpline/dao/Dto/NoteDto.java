package com.dpline.dao.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NoteDto {

    private Long dataSourceId;

    private String tabId;

    private String title;

    private String content;

    private String createTime;
    
    private String updateTime;
    
    private String userId;
}
