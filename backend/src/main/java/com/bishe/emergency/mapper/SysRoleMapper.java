package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.SysRole;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SysRoleMapper {

    @Select("SELECT * FROM sys_role ORDER BY id")
    List<SysRole> findAll();

    @Insert("INSERT INTO sys_role(code, name) VALUES(#{code}, #{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysRole role);

    @Update("UPDATE sys_role SET name = #{name} WHERE code = #{code}")
    int update(SysRole role);

    @Delete("DELETE FROM sys_role WHERE code = #{code}")
    int deleteByCode(@Param("code") String code);

    @Select("SELECT * FROM sys_role WHERE code = #{code}")
    SysRole findByCode(@Param("code") String code);

    @Select("SELECT COUNT(*) FROM sys_user_role ur JOIN sys_role r ON r.id = ur.role_id WHERE r.code = #{code}")
    int countUsersByCode(@Param("code") String code);
}
