package com.dpline.dao.mapper;

import com.dpline.dao.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface UserMapper extends GenericMapper<User> {

    User queryUserByNameAndPassword(@Param("userName") String userName,
                                    @Param("password") String password);

    User queryUserByName(@Param("userName") String name);


    User queryUserByIdAndToken(@Param("id") Long id,@Param("token") String token);

    List<User> listUsers(@Param("userName") String userName);

    User selectByUserCode(@Param("userCode") String userCode);

    User selectByUserId(@Param("userId") Long userId);

    List<User> selectByUserName(@Param("userCode") String userCode);

    List<User> queryAuthedUserByDataSourceId(@Param("dataSourceId") Long dataSourceId);

    List<User> queryUnAuthedUserByDataSourceId(@Param("dataSourceId") Long dataSourceId);

    List<User> querySuperUsers(@Param("roleId") Long roleId);

    int updatePassWordById(@Param("userId") Long userId,
                           @Param("password") String newPassword);

    Integer disabledUser(@Param("userList") List<Long> idList);
}
