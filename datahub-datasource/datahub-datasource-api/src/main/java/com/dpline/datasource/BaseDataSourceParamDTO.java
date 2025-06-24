package com.dpline.datasource;

import com.dpline.common.enums.DbType;
import com.dpline.datasource.ds.doris.DorisDataSourceParamDTO;
import com.dpline.datasource.ds.mysql.MySQLDataSourceParamDTO;
import com.dpline.datasource.ds.starrocks.StarrocksDataSourceParamDTO;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;


@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes(value = {
        @JsonSubTypes.Type(value = MySQLDataSourceParamDTO.class, name = "MYSQL"),
        @JsonSubTypes.Type(value = StarrocksDataSourceParamDTO.class, name = "STARROCKS"),
        @JsonSubTypes.Type(value = DorisDataSourceParamDTO.class, name = "DORIS"),
})
public abstract class BaseDataSourceParamDTO implements Serializable {

    protected Long id;

    protected String name;

    protected String note;

    protected String host;

    protected Integer port;

    protected String database;

    protected String userName;

    protected String password;

    protected Map<String, String> other;

    public abstract DbType getType();
}
