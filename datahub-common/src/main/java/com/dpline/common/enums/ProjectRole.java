package com.dpline.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ProjectRole {

    ANY(-1,"any"),
    ADMIN(0,"admin"),
    GENERAL(1,"general");

    @EnumValue
    private int code;
    private String desc;

    ProjectRole(int i, String admin) {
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
