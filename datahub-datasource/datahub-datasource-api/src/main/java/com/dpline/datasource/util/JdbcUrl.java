package com.dpline.datasource.util;

import lombok.Data;

import java.io.Serializable;

@Data
public class JdbcUrl implements Serializable {

    /**
     * driver name
     */
    private String driverName;
    /**
     * host
     */
    private String host;
    /**
     * port
     */
    private String port;
    /**
     * database name
     */
    private String database;
    /**
     * params
     */
    private String params;
}
