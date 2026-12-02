package com.jzone.system.service;

import com.jzone.common.pojo.PageResult;
import com.jzone.system.dto.AssignRoleDTO;
import com.jzone.system.dto.ResetPasswordDTO;
import com.jzone.system.dto.SysUserDTO;
import com.jzone.system.dto.SysUserQueryDTO;
import com.jzone.system.entity.SysUserPO;
import com.jzone.system.vo.SysUserVO;

import java.util.List;

public interface SysUserService {

    PageResult<SysUserVO> page(SysUserQueryDTO query);

    SysUserVO getById(Long id);

    void create(SysUserDTO dto);

    void update(Long id, SysUserDTO dto);

    void delete(Long id);

    void resetPassword(ResetPasswordDTO dto);

    void assignRole(AssignRoleDTO dto);

    SysUserPO getByUsername(String username);

    List<String> getPermsByUserId(Long userId);
}
