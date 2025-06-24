
package com.dpline.api.security;

import com.dpline.common.Constants;
import com.dpline.api.config.Result;
import com.dpline.common.enums.State;
import com.dpline.api.enums.StatusEnum;
import com.dpline.dao.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;

public abstract class AbstractAuthenticator implements Authenticator {
    private static final Logger logger = LoggerFactory.getLogger(AbstractAuthenticator.class);

    /**
     * user login and return user in db
     *
     * @param userId user identity field
     * @param password user login password
     * @return user object in databse
     */
    public abstract User login(String userId, String password);

    @Override
    public Result<Map<String, String>> authenticate(String userName, String password,String ip) {
        Result<Map<String, String>> result = new Result<>();
        User user = login(userName, password);
        if (user == null) {
            result.setCode(StatusEnum.USER_PASSWORD_ERROR.getCode());
            result.setMsg(StatusEnum.USER_PASSWORD_ERROR.getMsg());
            return result;
        }

        // check user state
        if (State.FALSE.equals(user.getState())) {
            result.setCode(StatusEnum.USER_DISABLED.getCode());
            result.setMsg(StatusEnum.USER_DISABLED.getMsg());
            return result;
        }

        // create session
        String tokenId = createToken(user);

        if (tokenId == null) {
            result.setCode(StatusEnum.USER_NOT_AUTHORIZED.getCode());
            result.setMsg(StatusEnum.USER_NOT_AUTHORIZED.getMsg());
            return result;
        }
        logger.info("tokenId : {}", tokenId);
        result.setData(Collections.singletonMap(Constants.TOKEN_FLAG, tokenId));
        result.setCode(StatusEnum.SUCCESS.getCode());
        result.setMsg(StatusEnum.SUCCESS.getMsg());
        return result;
    }

    public abstract String createToken(User user);

}
