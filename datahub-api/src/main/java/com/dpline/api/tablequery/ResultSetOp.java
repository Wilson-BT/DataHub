package com.dpline.api.tablequery;


import java.util.List;

public interface ResultSetOp {
    List<SqlColumnInfo> getColumns() throws Exception;

    boolean next() throws Exception;

    boolean isLast() throws Exception;

    List<Object> getRowData() throws Exception;
}