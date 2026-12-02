package com.jzone.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jzone.system.entity.SysMenuPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuPO> {

    /** 查询角色拥有的菜单权限列表 */
    List<SysMenuPO> selectMenusByRoleId(@Param("roleId") Long roleId);

    /** 查询用户拥有的菜单权限列表 */
    List<SysMenuPO> selectMenusByUserId(@Param("userId") Long userId);
}
