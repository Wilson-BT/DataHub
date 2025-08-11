package com.dpline.api.enums;


import lombok.Data;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

public enum StatusEnum {
    SUCCESS(200, "成功", "success"),

    USER_NOT_EXIST(10001,"用户不存在","User does not exist"),

    USER_PASSWORD_ERROR(10002,"用户密码错误","User password error"),

    USER_NOT_AUTHORIZED(10003,"用户未授权","User not authorized"),

    USER_DISABLED(10004, "用户已禁用", "User disabled"),

    IP_IS_EMPTY(10005, "IP为空", "IP is empty"),

    USER_ALREADY_EXIST(10006,"用户已经存在","User is already exist"),

    ROLE_NOT_EXIST(10010, "角色为空", "role is empty"),

    ROLE_EXIST(10011, "角色已经存在", "role is exists"),

    INSERT_EXCEPTION(10220, "插入异常","insert exception" ),

    UPDATE_EXCEPTION(10221, "更新异常", "update exception"),

    DELETE_EXCEPTION(10222, "删除异常", "delete exception"),

    SELECT_EXCEPTION(10223, "查询异常", "select exception"),
    DATASOURCE_EXIST(10231, "数据源已经存在","same datasource is exists" ),
    DATASOURCE_INSERT_EXIST(10231, "数据源插入异常","datasource insert error." ),

    CONNECTION_TEST_FAILURE(10231, "连接测试失败", "connection test failure"),

    DATASOURCE_NOT_EXIST(10232, "数据源不存在", "datasource not exists"),

    PROJECT_NAME_EXIST(10301,"项目名称已经存在", "project name is exists."),

    USER_PROJECT_NOT_AUTHED(10302,"用户无项目操作权限", "user is not authed for project to delete."),

    SQL_NOTE_NOT_EXIST(10401,"SQL笔记不存在", "sql note not exists."),

    // 参数错误
    PARAM_ERROR(10501,"参数错误", "parameter error."),

    MODULE_NOT_EXIST(10601,"模块不存在", "module not exists."),

    // 会话相关错误
    SESSION_NOT_EXIST(10701,"会话不存在", "session not exists"),

    REQUEST_PARAMS_NOT_VALID_ERROR(10702,"请求参数无效", "request params not valid"),

    INTERNAL_SERVER_ERROR_ARGS(10703,"内部服务器错误", "internal server error");



    public static final int CODE_FAIL = 400;
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_EXCETPTION = -1;
    public static final String DEFAULT_SUCCESS_MESSAGE = "SUCCESS";
    public static final String DEFAULT_SYSTEM_ERROR_MESSAGE = "系统异常";
    private Integer code;
    private String zhMsg;
    private String enMsg;

    private StatusEnum(Integer code, String zhMsg, String enMsg) {
        this.code = code;
        this.zhMsg = zhMsg;
        this.enMsg = enMsg;
    }

    public String getMsg() {
        if (Locale.SIMPLIFIED_CHINESE.getLanguage().equals(LocaleContextHolder.getLocale().getLanguage())) {
            return this.zhMsg;
        } else {
            return this.enMsg;
        }
    }

    public Integer getCode() {
        return code;
    }


}
