package com.dpline.api.tablequery;


import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Getter;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class OriginResultSet implements ResultSetOp {
    private final ResultSet resultSet;
    private final ResultSetMetaData metadata;

    @Getter
    private final int columnCount;


    public static Set<String> dorisDateTypeList = Sets.newHashSet();
    static {
        dorisDateTypeList.add("DATETIME");
        dorisDateTypeList.add("DATETIMEV2");
    }

    public static List<String> dorisComplexNumberTypeList = Lists.newArrayList();
    static {
        dorisComplexNumberTypeList.add("BIGINT");
        dorisComplexNumberTypeList.add("LARGEINT");
        dorisComplexNumberTypeList.add("FLOAT");
        dorisComplexNumberTypeList.add("DOUBLE");
        dorisComplexNumberTypeList.add("DECIMAL");
    }

    public static List<String> dorisStringCompatTypeList = new ArrayList<String>() {

    };

    public OriginResultSet(ResultSet resultSet) throws SQLException {
        this.resultSet = resultSet;
        this.metadata = resultSet.getMetaData();
        this.columnCount = this.metadata.getColumnCount();
    }


    public List<SqlColumnInfo> getColumns() throws SQLException {
        List<SqlColumnInfo> meta = new ArrayList<>();
        int count = this.metadata.getColumnCount();
        for (int i = 1; i <= count; i++) {
            SqlColumnInfo info = new SqlColumnInfo();
            info.setColumnName(this.metadata.getColumnName(i));
            info.setColumnType(this.metadata.getColumnTypeName(i));
            meta.add(info);
        }
        return meta;
    }


    public boolean next() throws SQLException {
        return this.resultSet.next();
    }


    public boolean isLast() throws SQLException {
        return this.resultSet.isLast();
    }

    public List<Object> getRowData() throws SQLException {
        List<Object> row = new ArrayList();
        for (int i = 1; i <= this.columnCount; i++) {
            Object value = getResultObject(this.resultSet.getObject(i), this.metadata.getColumnTypeName(i));
            row.add(value);
        }
        return row;
    }

    // close 方法
    public void close() throws SQLException {
        this.resultSet.close();
    }

    private static Object getResultObject(Object obj, String columnTypeName) {
        if (Objects.isNull(obj)) {
            return obj;
        }
        if (dorisDateTypeList.contains(columnTypeName.toUpperCase())) {
            if (obj instanceof Date) {
                SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                obj = dateTimeFormat.format((Date)obj);
            } else if (obj instanceof LocalDateTime) {
                DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                obj = ((LocalDateTime)obj).format(format);
            }
        } else if (dorisComplexNumberTypeList.contains(columnTypeName.toUpperCase())) {
            obj = obj.toString();
        } else if (dorisStringCompatTypeList.contains(columnTypeName.toUpperCase())) {
            obj = String.format("\"%s\"", new Object[] { obj });
        }
        return obj;
    }
}
