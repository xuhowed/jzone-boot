package com.jzone.system.service;

import com.jzone.common.pojo.PageResult;
import com.jzone.system.dto.AssignMenuDTO;
import com.jzone.system.dto.SysRoleDTO;
import com.jzone.system.dto.SysRoleQueryDTO;
import com.jzone.system.vo.SysRoleVO;

import java.util.List;

public interface SysRoleService {

    PageResult<SysRoleVO> page(SysRoleQueryDTO query);

    List<SysRoleVO> list();

    SysRoleVO getById(Long id);

    void create(SysRoleDTO dto);

    void update(Long id, SysRoleDTO dto);

    void delete(Long id);

    void assignMenu(AssignMenuDTO dto);

    List<Long> getMenuIdsByRoleId(Long roleId);

    List<String> getRoleKeysByUserId(Long userId);
}
