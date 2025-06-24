package com.dpline.common.utils;

import cn.hutool.core.codec.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

import static com.dpline.common.Constants.DATASOURCE_ENCRYPTION_SALT_DEFAULT;


public class PasswordUtils {

    private static final Logger logger = LoggerFactory.getLogger(PasswordUtils.class);


    private PasswordUtils() {
        throw new UnsupportedOperationException("Construct PasswordUtils");
    }

    /**
     * encode password
     */
    public static String encodePassword(String password) {
        if (StringUtils.isEmpty(password)) {
            return StringUtils.EMPTY;
        }
        //if encryption is not turned on, return directly
        String passwordWithSalt = DATASOURCE_ENCRYPTION_SALT_DEFAULT + Base64.encode(password.getBytes(
                StandardCharsets.UTF_8));
        return Base64.encode(passwordWithSalt.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * decode password
     */
    public static String decodePassword(String password) {
        if (StringUtils.isEmpty(password)) {
            return StringUtils.EMPTY;
        }

        // Using Base64 + salt to process password
        String passwordWithSalt = new String(Base64.decode(password), StandardCharsets.UTF_8);
        if (!passwordWithSalt.startsWith(DATASOURCE_ENCRYPTION_SALT_DEFAULT)) {
            logger.warn("There is a password and salt mismatch: {} ", password);
            return password;
        }
        return new String(Base64.decode(passwordWithSalt.substring(DATASOURCE_ENCRYPTION_SALT_DEFAULT.length())), StandardCharsets.UTF_8);
    }

}
