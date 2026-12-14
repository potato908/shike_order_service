package com.hope.mapper;

import com.hope.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 个人中心需要修改昵称 / 头像，UserMapper 只有登录相关的读写，
 * 这里单独补充资料更新语句，避免改动同学已有的 mapper。
 */
@Mapper
public interface UserProfileMapper {

    User selectById(@Param("userId") Long userId);

    int updateNickname(@Param("userId") Long userId, @Param("nickname") String nickname);

    int updateAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);
}
