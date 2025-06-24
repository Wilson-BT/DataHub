package com.dpline.datasource.doris;


import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceChannelFactory;
import com.google.auto.service.AutoService;

@AutoService(DataSourceChannelFactory.class)
public class DorisDataSourceChannelFactory implements DataSourceChannelFactory {
    @Override
    public String getName() {
        return "doris";
    }

    @Override
    public DataSourceChannel create() {
        return new DorisDataSourceChannel();
    }
}
