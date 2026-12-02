package com.jzone.system.service;

import com.jzone.system.dto.SysMenuDTO;
import com.jzone.system.vo.RouterVO;
import com.jzone.system.vo.SysMenuVO;

import java.util.List;

public interface SysMenuService {

    List<SysMenuVO> tree();

    List<RouterVO> getRoutersByUserId(Long userId);

    void create(SysMenuDTO dto);

    void update(Long id, SysMenuDTO dto);

    void delete(Long id);
}
