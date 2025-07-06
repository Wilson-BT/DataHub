package com.dpline.api.tablequery;

import lombok.Data;

import java.io.Serializable;


@Data
public class SqlColumnInfo implements Serializable {

    private String columnName;

    private String columnType;

    public SqlColumnInfo() {
    }
}