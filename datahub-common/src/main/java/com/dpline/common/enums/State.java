package com.dpline.common.enums;

public enum State {

    TRUE(0,"true"),
    FALSE(1,"false");

    private int code;
    private String desc;

    State(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


}
