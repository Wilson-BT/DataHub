package com.dpline.common.enums;

public enum ResultStatus {

    SUCCESS(200, "success"),
    FAILED(500, "failed");
    private int code;
    private String message;
    ResultStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static ResultStatus getByCode(int code) {
        for (ResultStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

}
