package com.dpline.api.controller;

import cn.hutool.http.HttpStatus;
import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.security.Authenticator;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.service.UserService;
import com.dpline.common.Constants;
import com.dpline.dao.entity.AccessToken;
import com.dpline.dao.mapper.AccessTokenMapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Collections;
import java.util.Map;

import static com.dpline.common.Constants.COMMA;
import static com.dpline.common.Constants.HTTP_HEADER_UNKNOWN;
import static com.dpline.common.Constants.HTTP_X_FORWARDED_FOR;
import static com.dpline.common.Constants.HTTP_X_REAL_IP;

@RequestMapping("/")
@RestController
public class LoginController {

    @Autowired
    Authenticator authenticator;

    @Autowired
    UserService userService;

    @Autowired
    private AccessTokenMapper accessTokenMapper;

    /**
     * login
     * @param userName
     * @param password
     * @param request
     * @param response
     * @return
     */
    @PostMapping("/login")
    @AccessLogAnnotation(ignoreRequestArgs = {"password", "request", "response"})
    public Result<Map<String, String>> login(@RequestParam(value = "username") String userName,
                                @RequestParam(value = "password") String password,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        if (StringUtils.isEmpty(userName)) {
            return Result.error(StatusEnum.USER_DISABLED);
        }
        // user ip check
        String ip = getClientIpAddress(request);
        if (StringUtils.isEmpty(ip)) {
            return Result.error(StatusEnum.IP_IS_EMPTY);
        }
        Result<Map<String, String>> result = authenticator.authenticate(userName, password, ip);

        if (result.getCode() != StatusEnum.SUCCESS.getCode()) {
            return result;
        }

        response.setStatus(HttpStatus.HTTP_OK);
        return result;
    }

    @GetMapping("/logout")
    public Result<Object> logOut() {
        accessTokenMapper.deleteByUserId(ContextUtils.getUserId());
        return Result.success(StatusEnum.SUCCESS);
    }

    public static String getClientIpAddress(HttpServletRequest request) {
        String clientIp = request.getHeader(HTTP_X_FORWARDED_FOR);

        if (StringUtils.isNotEmpty(clientIp) && !clientIp.equalsIgnoreCase(HTTP_HEADER_UNKNOWN)) {
            int index = clientIp.indexOf(COMMA);
            if (index != -1) {
                return clientIp.substring(0, index);
            } else {
                return clientIp;
            }
        }

        clientIp = request.getHeader(HTTP_X_REAL_IP);
        if (StringUtils.isNotEmpty(clientIp) && !clientIp.equalsIgnoreCase(HTTP_HEADER_UNKNOWN)) {
            return clientIp;
        }
        return request.getRemoteAddr();
    }

    @GetMapping("/refreshToken")
    public Result<Object>  refreshToken() {
        return Result.success(Collections.singletonMap(Constants.TOKEN_FLAG, userService.refreshToken()));
    }

}
