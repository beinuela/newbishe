package com.bishe.emergency.mapper;

import com.bishe.emergency.domain.entity.CourierLocation;
import com.bishe.emergency.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * User mapper.
 */
@Mapper
public interface SysUserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);

    List<String> findRoleCodesByUserId(@Param("userId") Long userId);

    List<SysUser> findAll();

    int insert(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    int update(SysUser user);

    int deleteById(@Param("id") Long id);

    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    int deleteUserRolesByUserId(@Param("userId") Long userId);

    @Select("SELECT id FROM sys_role WHERE code = #{code}")
    Long findRoleIdByCode(@Param("code") String code);

    @Select("SELECT * FROM sys_role")
    List<Map<String, Object>> findAllRoles();

    @Select("SELECT * FROM courier_location WHERE courier_id = #{courierId}")
    CourierLocation findCourierLocation(@Param("courierId") Long courierId);

    List<Long> findUserIdsByRoleCodes(@Param("codes") List<String> codes);
}
