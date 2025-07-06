package com.dpline.dao.Dto;

import com.dpline.common.enums.ResultStatus;
import lombok.Data;

import java.util.List;

@Data
public class SqlQueryResult {

    private List<String> columns;

    private List<List<Object>> rows;

    private String errorMsg;

    private ResultStatus status;

    private long total;

    private long executionTime;

}
