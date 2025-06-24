package com.dpline.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dpline.dao.entity.AccessToken;
import org.apache.ibatis.annotations.Param;

public interface AccessTokenMapper extends GenericMapper<AccessToken> {
    boolean deleteByUserId(@Param("userId") Long userId);

    boolean queryByUserId(@Param("userId") Long userId);

    int updateTokenByOldToken(@Param("oldToken") String oldToken,
                              @Param("userId") Long userId,
                              @Param("newToken") String newToken);
}
