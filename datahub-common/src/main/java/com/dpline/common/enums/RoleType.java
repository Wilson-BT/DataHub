package com.dpline.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum RoleType {
    ADMIN(0,"admin"),
    GENERAL(1,"general");
    @EnumValue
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

    public static RoleType getRoleType(int code) {
        for (RoleType roleType : RoleType.values()) {
            if (roleType.code == code) {
                return roleType;
            }
        }
        return null;
    }

    public static RoleType getRoleType(String name) {
        for (RoleType roleType : RoleType.values()) {
            if (roleType.name().equalsIgnoreCase(name)) {
                return roleType;
            }
        }
        return null;
    }
}
