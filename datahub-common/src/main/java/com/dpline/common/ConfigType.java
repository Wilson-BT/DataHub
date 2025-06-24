package com.dpline.common;

import lombok.Builder;

@Builder
public class ConfigType<T> {

    private String key;

    private Class<T> type;

    private Object defaultValue;

    private String description;

}
