package com.dpline.datasource.mysql;


import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceChannelFactory;
import com.google.auto.service.AutoService;

@AutoService(DataSourceChannelFactory.class)
public class MySQLDataSourceChannelFactory implements DataSourceChannelFactory {
    @Override
    public String getName() {
        return "mysql";
    }

    @Override
    public DataSourceChannel create() {
        return new MySQLDataSourceChannel();
    }
}
