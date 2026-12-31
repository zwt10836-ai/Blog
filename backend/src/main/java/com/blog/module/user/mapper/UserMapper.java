package com.blog.module.user.mapper;

import com.blog.module.user.entity.SysUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    SysUser findById(Long id);

    @Select("SELECT id, username, nickname, email, bio, avatar, enabled, created_at, updated_at FROM sys_user ORDER BY created_at DESC")
    List<SysUser> findAll();

    @Insert("INSERT INTO sys_user (username, password, nickname, email, bio, avatar, enabled) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{email}, #{bio}, #{avatar}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Insert("INSERT INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Select("SELECT r.code FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id WHERE ur.user_id = #{userId}")
    List<String> findRoleCodesByUserId(Long userId);

    @Select("SELECT id FROM sys_role WHERE code = #{code}")
    Long findRoleIdByCode(String code);

    @org.apache.ibatis.annotations.Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @org.apache.ibatis.annotations.Update("UPDATE sys_user SET nickname = #{nickname}, email = #{email}, bio = #{bio}, avatar = #{avatar} WHERE id = #{id}")
    int updateProfile(@Param("id") Long id, @Param("nickname") String nickname, @Param("email") String email,
                      @Param("bio") String bio, @Param("avatar") String avatar);

    @org.apache.ibatis.annotations.Update("UPDATE sys_user SET enabled = #{enabled} WHERE id = #{id}")
    int updateEnabled(@Param("id") Long id, @Param("enabled") Boolean enabled);

    @org.apache.ibatis.annotations.Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteUserRoles(Long userId);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    long countByUsername(String username);
}
