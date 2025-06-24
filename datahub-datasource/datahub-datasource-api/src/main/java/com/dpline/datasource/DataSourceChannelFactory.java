package com.dpline.datasource;

public interface DataSourceChannelFactory {
    /**
     * get datasource client
     */
    DataSourceChannel create();

    /**
     * get registry component name
     */
    String getName();
}
