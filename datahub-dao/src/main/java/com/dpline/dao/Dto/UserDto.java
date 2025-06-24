package com.dpline.dao.Dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserDto implements Serializable {

    /**
     * user id
     */
    Long userId;

    /**
     * user code
     */
    String userCode;

    /**
     * user name
     */
    String userName;

}