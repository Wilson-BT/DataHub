package com.dpline.api.interceptor;

import cn.hutool.http.HttpStatus;
import com.dpline.api.service.UserService;
import com.dpline.api.utils.JWTUtils;
import com.dpline.common.Constants;
import com.dpline.common.enums.State;
import com.dpline.api.enums.StatusEnum;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.entity.User;
import com.dpline.dao.mapper.AccessTokenMapper;
import com.dpline.dao.mapper.UserMapper;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;


public class LoginHandlerInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(LoginHandlerInterceptor.class);

    private static final String REFRESH_TOKEN = "/refreshToken";


    @Autowired
    UserService userService;

    @Autowired
    AccessTokenMapper accessTokenMapper;

    @Autowired
    JWTUtils jwtUtils;
    /**
     * Intercept the execution of a handler. Called after HandlerMapping determined
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param handler chosen handler to execute, for type and/or instance evaluation
     * @return boolean true or false
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // get token
        String token = request.getHeader(Constants.TOKEN_FLAG);
        if (StringUtils.isEmpty(token)) {
            response.setStatus(HttpStatus.HTTP_UNAUTHORIZED);
            logger.info("user does not exist");
            return false;
        }
        long currentTimeMillis = System.currentTimeMillis();
        long expireTime = jwtUtils.verifyToken(token);
        // 已经过期
        boolean expiredToken = currentTimeMillis > expireTime;
        // 已经过期，但是过期时间在 一定时间范围内
        boolean shouldRefreshToken =  currentTimeMillis < (expireTime + jwtUtils.getExpireExpandTime() * 1000L);
        // 如果彻底过期,并且不在可延续时间范围内
        if (expiredToken && !shouldRefreshToken){
            // delete token from db
            response.setStatus(HttpStatus.HTTP_UNAUTHORIZED);
            logger.info("user token has expired");
            return false;
        }
        User user = userService.queryUserByIdAndToken(Long.parseLong(jwtUtils.getUserIdByToken(token)),token);
        // check user state
        if (Asserts.isNull(user)) {
            response.setStatus(HttpStatus.HTTP_UNAUTHORIZED);
            logger.info(StatusEnum.USER_NOT_AUTHORIZED.getMsg());
            return false;
        }
        if (user.getState().equals(State.FALSE)) {
            response.setStatus(HttpStatus.HTTP_UNAUTHORIZED);
            logger.info(StatusEnum.USER_DISABLED.getMsg());
            return false;
        }
        // if expired and within range of expanded,return 402
        if (expiredToken && !request.getRequestURI().contains(REFRESH_TOKEN)) {
            response.setStatus(HttpStatus.HTTP_PAYMENT_REQUIRED);
            logger.warn("The token has expired, but it is within the allowed range. It needs to be refreshed.");
            return false;
        }
//        ContextUtils.getUserId().set(user.getId());
        ContextUtils.setUser(user);
        logger.info("Visit user info : UserId => {}, UserName => {}", String.valueOf(user.getId()), user.getUserName());
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        ContextUtils.delUser();
    }
}
