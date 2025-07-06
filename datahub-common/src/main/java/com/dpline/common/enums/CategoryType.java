package com.dpline.common.enums;

public enum CategoryType {

    TABLES("tables","表"),
    VIEWS("views","视图");

    private String type;
    private String label;

    CategoryType(String table,String label) {
        this.type = table;
        this.label = label;
    }
    public String getType() {
        return type;
    }
    public String getLabel() {
        return label;
    }
    public static String getByType(String type) {
        for (CategoryType value : values()) {
            if (value.getType().equals(type)) {
                return value.getLabel();
            }
        }
        return null;
    }
}
