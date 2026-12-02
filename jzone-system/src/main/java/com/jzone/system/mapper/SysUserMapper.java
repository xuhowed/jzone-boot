package com.jzone.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jzone.system.entity.SysUserPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUserPO> {

    /** 查询用户及其角色列表（关联查询） */
    SysUserPO selectUserWithRoles(@Param("userId") Long userId);

    /** 根据用户名查询（含角色权限，用于登录） */
    SysUserPO selectByUsername(@Param("username") String username);

    /** 查询用户拥有的权限码列表 */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /** 查询系统内所有权限码列表 */
    List<String> selectAllPerms();

    /** 判断用户是否为超级管理员 */
    Long selectAdminCountByUserId(@Param("userId") Long userId);
}
