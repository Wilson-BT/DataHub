package com.dpline.common.enums;

public enum CatalogType {

    INTERNAL("internal"),
    JDBC("jdbc");

    private String type;

    CatalogType(String type) {
        this.type = type;
    }
    public String getType() {
        return type;
    }
    public static CatalogType getByType(String type) {
        for (CatalogType value : values()) {
            if (value.getType().equalsIgnoreCase(type)) {
                return value;
            }
        }
        return null;
    }
}
