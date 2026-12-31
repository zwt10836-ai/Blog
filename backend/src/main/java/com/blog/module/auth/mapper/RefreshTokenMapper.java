package com.blog.module.auth.mapper;

import com.blog.module.auth.RefreshTokenEntity;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

public interface RefreshTokenMapper {

    @Insert("INSERT INTO sys_refresh_token (user_id, token_hash, expires_at, revoked) VALUES (#{userId}, #{tokenHash}, #{expiresAt}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RefreshTokenEntity token);

    @Select("SELECT * FROM sys_refresh_token WHERE token_hash = #{tokenHash} AND revoked = 0 AND expires_at > NOW()")
    RefreshTokenEntity findValid(@Param("tokenHash") String tokenHash);

    @Update("UPDATE sys_refresh_token SET revoked = 1 WHERE token_hash = #{tokenHash}")
    int revoke(@Param("tokenHash") String tokenHash);

    @Update("UPDATE sys_refresh_token SET revoked = 1 WHERE user_id = #{userId}")
    int revokeAllByUser(@Param("userId") Long userId);

    @Delete("DELETE FROM sys_refresh_token WHERE expires_at < NOW() - INTERVAL 30 DAY")
    int deleteExpired();
}


