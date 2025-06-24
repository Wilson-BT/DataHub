package com.dpline.datasource.starrocks;

import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceChannelFactory;
import com.google.auto.service.AutoService;

@AutoService(DataSourceChannelFactory.class)
public class StarrocksDataSourceChannelFactory implements DataSourceChannelFactory {
    @Override
    public String getName() {
        return "starrocks";
    }

    @Override
    public DataSourceChannel create() {
        return new StarrocksDataSourceChannel();
    }
}
