package com.jzone.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jzone.common.constant.CacheKeyConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.common.pojo.PageResult;
import com.jzone.framework.cache.CacheService;
import com.jzone.system.convert.SysRoleConvert;
import com.jzone.system.dto.AssignMenuDTO;
import com.jzone.system.dto.SysRoleDTO;
import com.jzone.system.dto.SysRoleQueryDTO;
import com.jzone.system.entity.SysRolePO;
import com.jzone.system.mapper.SysRoleMapper;
import com.jzone.system.mapper.SysRoleMenuMapper;
import com.jzone.system.mapper.SysUserRoleMapper;
import com.jzone.system.service.SysRoleService;
import com.jzone.system.vo.SysRoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleConvert roleConvert;
    private final CacheService cacheService;

    @Override
    public PageResult<SysRoleVO> page(SysRoleQueryDTO query) {
        Page<SysRolePO> page = query.toPage();
        LambdaQueryWrapper<SysRolePO> wrapper = new LambdaQueryWrapper<SysRolePO>()
                .like(StringUtils.hasText(query.getRoleName()), SysRolePO::getRoleName, query.getRoleName())
                .like(StringUtils.hasText(query.getRoleCode()), SysRolePO::getRoleCode, query.getRoleCode())
                .eq(query.getStatus() != null, SysRolePO::getStatus, query.getStatus())
                .orderByAsc(SysRolePO::getSort)
                .orderByDesc(SysRolePO::getCreateTime);
        roleMapper.selectPage(page, wrapper);

        return PageResult.of(page, roleConvert.toVOList(page.getRecords()));
    }

    @Override
    public List<SysRoleVO> list() {
        List<SysRolePO> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRolePO>()
                .orderByAsc(SysRolePO::getSort)
                .orderByDesc(SysRolePO::getCreateTime));
        return roleConvert.toVOList(roles);
    }

    @Override
    public SysRoleVO getById(Long id) {
        SysRolePO role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        SysRoleVO vo = roleConvert.toVO(role);
        vo.setMenuIds(roleMenuMapper.selectMenuIdsByRoleId(id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysRoleDTO dto) {
        ensureRoleCodeUnique(null, dto.getRoleCode());
        roleMapper.insert(roleConvert.toEntity(dto));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SysRoleDTO dto) {
        SysRolePO role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        ensureRoleCodeUnique(id, dto.getRoleCode());
        roleConvert.updateEntity(dto, role);
        roleMapper.updateById(role);
        evictPermissionCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRolePO role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        if (CollUtil.isNotEmpty(userRoleMapper.selectUserIdsByRoleId(id))) {
            throw new BusinessException("该角色下存在用户，无法删除");
        }
        roleMapper.deleteById(id);
        roleMenuMapper.deleteByRoleId(id);
        evictPermissionCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenu(AssignMenuDTO dto) {
        if (roleMapper.selectById(dto.getRoleId()) == null) {
            throw new BusinessException("角色不存在");
        }
        roleMenuMapper.deleteByRoleId(dto.getRoleId());
        if (CollUtil.isNotEmpty(dto.getMenuIds())) {
            roleMenuMapper.insertBatch(dto.getRoleId(), dto.getMenuIds());
        }
        evictPermissionCache();
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    public List<String> getRoleKeysByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> Objects.equals(role.getStatus(), 1))
                .map(SysRolePO::getRoleCode)
                .distinct()
                .toList();
    }

    private void ensureRoleCodeUnique(Long currentId, String roleCode) {
        Long count = roleMapper.selectCount(new LambdaQueryWrapper<SysRolePO>()
                .eq(SysRolePO::getRoleCode, roleCode)
                .ne(currentId != null, SysRolePO::getId, currentId));
        if (count > 0) {
            throw new BusinessException("角色编码已存在");
        }
    }

    private void evictPermissionCache() {
        cacheService.evictByPrefix(CacheKeyConstants.MENU_PERMS_PREFIX);
        cacheService.evictByPrefix(CacheKeyConstants.MENU_TREE_PREFIX);
    }
}
