package com.dpline.api.utils;


import com.dpline.common.utils.ExceptionUtil;
import com.dpline.dao.Dto.AccessRouterTree;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;


/**
 * JWT工具类
 */
@Data
@Component
public class JWTUtils {
    //过期时间
    @Value("${config.jwt.expire}")
    private Long expireTime;

    @Value("${config.jwt.expireExpand}")
    private Long expireExpandTime;


        //密钥
    @Value("${config.jwt.secret}")
    private String secret;

    private static final Logger logger = LoggerFactory.getLogger(JWTUtils.class);

        /**
     * 创建token
     *
     * @param id
     * @param ttlMillis
     * @return
     */
    public String createToken(String id,String userId, String subject, Long ttlMillis) {
        long nowMillis = System.currentTimeMillis();
        if (ttlMillis == null) {
            ttlMillis = expireTime * 1000L;
        }
        long expMillis = nowMillis + ttlMillis;
        Date expDate = new Date(expMillis);
        return Jwts.builder()
                .setId(id) //唯一的ID
                .setAudience(userId)
                .setSubject(subject)
                .setIssuedAt(new Date(nowMillis)) // 签发时间
                .signWith(SignatureAlgorithm.HS256, generalKey()) //使用HS256对称加密算法签 名, 第二个参数为秘钥
                .setExpiration(expDate)// 设置过期时间
                .compact();
    }

    /**
     * 生成加密后的秘钥 secretKey
     *
     * @return
     */
    public SecretKey generalKey() {
        byte[] encodedKey = Base64.getDecoder().decode(secret);
        SecretKey key = new SecretKeySpec(encodedKey, 0, encodedKey.length, "AES");
        return key;
    }

    /**
     * if current time is after expiration time, return true
     *
     * @param token
     * @return
     * @throws Exception
     */
    public long verifyToken(String token) {
        try {
            Claims claims = Jwts.parser().setSigningKey(generalKey()).parseClaimsJws(token).getBody();
            return claims.getExpiration().getTime();
        } catch (ExpiredJwtException e) {
            // 即使token过期，也可以从异常中获取Claims
            Claims claims = e.getClaims();
            return claims.getExpiration().getTime();
        } catch (Exception e){
            logger.error("JWT has expired,please login again.");
            return 0L;
        }
    }

    public String getUserNameByToken(String token) {
        return getTokenClaim(token).getSubject();
    }

    // 从token中获取用户id
    public String getUserIdByToken(String token) {
        return getTokenClaim(token).getAudience();
    }

    // 获取token中注册信息
    private Claims getTokenClaim(String token) {
        try {
            return Jwts.parser().setSigningKey(generalKey())
                    .parseClaimsJws(token).getBody();
        } catch (ExpiredJwtException e){
            return e.getClaims();
        } catch (Exception e){
            return null;
        }
    }

}
