package com.dpline.datasource;

import java.sql.Connection;

public interface DataSourceClient extends AutoCloseable {

    void checkClient();

    @Override
    void close();

    Connection getConnection();
}
