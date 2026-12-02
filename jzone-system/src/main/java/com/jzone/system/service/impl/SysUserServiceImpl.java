package com.jzone.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jzone.common.constant.CacheKeyConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.common.pojo.PageResult;
import com.jzone.framework.cache.CacheService;
import com.jzone.system.convert.SysUserConvert;
import com.jzone.system.dto.AssignRoleDTO;
import com.jzone.system.dto.ResetPasswordDTO;
import com.jzone.system.dto.SysUserDTO;
import com.jzone.system.dto.SysUserQueryDTO;
import com.jzone.system.entity.SysUserPO;
import com.jzone.system.mapper.SysUserMapper;
import com.jzone.system.mapper.SysUserRoleMapper;
import com.jzone.system.service.SysUserService;
import com.jzone.system.vo.SysUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysUserConvert userConvert;
    private final CacheService cacheService;

    @Override
    public PageResult<SysUserVO> page(SysUserQueryDTO query) {
        Page<SysUserPO> page = query.toPage();
        LambdaQueryWrapper<SysUserPO> wrapper = new LambdaQueryWrapper<SysUserPO>()
                .like(StringUtils.hasText(query.getUsername()), SysUserPO::getUsername, query.getUsername())
                .like(StringUtils.hasText(query.getNickname()), SysUserPO::getNickname, query.getNickname())
                .like(StringUtils.hasText(query.getPhone()), SysUserPO::getPhone, query.getPhone())
                .eq(query.getStatus() != null, SysUserPO::getStatus, query.getStatus())
                .orderByDesc(SysUserPO::getCreateTime);
        userMapper.selectPage(page, wrapper);

        List<SysUserVO> records = page.getRecords().stream().map(userConvert::toVO).toList();
        return PageResult.of(page, records);
    }

    @Override
    public SysUserVO getById(Long id) {
        SysUserPO user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        SysUserVO vo = userConvert.toVO(user);
        vo.setRoleIds(userRoleMapper.selectRoleIdsByUserId(id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysUserDTO dto) {
        long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUserPO>().eq(SysUserPO::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        SysUserPO user = userConvert.toEntity(dto);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        userMapper.insert(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SysUserDTO dto) {
        SysUserPO user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (isBuiltInAdmin(user) && Integer.valueOf(0).equals(dto.getStatus())) {
            throw new BusinessException("禁止禁用内置超级管理员账号");
        }
        long count = userMapper.selectCount(new LambdaQueryWrapper<SysUserPO>()
                .eq(SysUserPO::getUsername, dto.getUsername())
                .ne(SysUserPO::getId, id));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        userConvert.updateEntity(dto, user);
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        }
        userMapper.updateById(user);
        evictUserCache(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUserPO user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (isBuiltInAdmin(user)) {
            throw new BusinessException("禁止删除内置超级管理员账号");
        }
        try {
            if (StpUtil.isLogin() && Long.valueOf(StpUtil.getLoginIdAsLong()).equals(id)) {
                throw new BusinessException("禁止删除当前登录用户");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ignored) {
        }
        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);
        evictUserCache(id);
    }

    private boolean isBuiltInAdmin(SysUserPO user) {
        return Long.valueOf(1L).equals(user.getId()) || "admin".equalsIgnoreCase(user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordDTO dto) {
        SysUserPO user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(BCrypt.hashpw(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(AssignRoleDTO dto) {
        if (userMapper.selectById(dto.getUserId()) == null) {
            throw new BusinessException("用户不存在");
        }
        userRoleMapper.deleteByUserId(dto.getUserId());
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            userRoleMapper.insertBatch(dto.getUserId(), dto.getRoleIds());
        }
        evictUserCache(dto.getUserId());
    }

    @Override
    public SysUserPO getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public List<String> getPermsByUserId(Long userId) {
        boolean adminUser = isAdminUser(userId);
        String cacheKey = CacheKeyConstants.menuPermsByUser(userId);
        return cacheService.get(cacheKey, Duration.ofHours(1),
                () -> adminUser ? getAdminPerms() : userMapper.selectPermsByUserId(userId));
    }

    private void evictUserCache(Long userId) {
        cacheService.evict(CacheKeyConstants.menuPermsByUser(userId));
        cacheService.evict(CacheKeyConstants.menuTreeByUser(userId));
    }

    private boolean isAdminUser(Long userId) {
        Long count = userMapper.selectAdminCountByUserId(userId);
        return count != null && count > 0;
    }

    private List<String> getAdminPerms() {
        List<String> perms = new ArrayList<>();
        perms.add("*:*:*");
        perms.addAll(userMapper.selectAllPerms());
        return perms;
    }
}
