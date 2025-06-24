package com.dpline.common.enums;

public enum RoleType {
    ADMIN(0,"admin"),
    GENERAL(1,"general");
    private int code;
    private String desc;

    RoleType(int i, String admin) {
        this.code = i;
        this.desc = admin;
    }

    public int getCode() {
        return code;
    }
    public String getDesc() {
        return desc;
    }
}
