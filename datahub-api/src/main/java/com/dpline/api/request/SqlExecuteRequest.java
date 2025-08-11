package com.dpline.api.request;

import lombok.Data;

import java.io.Serializable;


@Data
public class SqlExecuteRequest implements Serializable {

    private String catalog;

    private String database;

    private String sql;

    private int limit;

    private long dataSourceId;

    private String fileName;

    private String sessionId;

}
