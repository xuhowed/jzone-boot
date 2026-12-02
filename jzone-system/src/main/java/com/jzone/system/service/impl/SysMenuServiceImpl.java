package com.jzone.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jzone.common.constant.CacheKeyConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.framework.cache.CacheService;
import com.jzone.system.convert.SysMenuConvert;
import com.jzone.system.dto.SysMenuDTO;
import com.jzone.system.entity.SysMenuPO;
import com.jzone.system.mapper.SysMenuMapper;
import com.jzone.system.mapper.SysRoleMenuMapper;
import com.jzone.system.service.SysMenuService;
import com.jzone.system.vo.RouterVO;
import com.jzone.system.vo.SysMenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl implements SysMenuService {

    private static final int MENU_TYPE_BUTTON = 3;

    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysMenuConvert menuConvert;
    private final CacheService cacheService;

    @Override
    public List<SysMenuVO> tree() {
        List<SysMenuPO> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuPO>()
                .orderByAsc(SysMenuPO::getSort)
                .orderByAsc(SysMenuPO::getId));
        return buildTree(menuConvert.toVOList(menus), 0L);
    }

    @Override
    public List<RouterVO> getRoutersByUserId(Long userId) {
        String cacheKey = CacheKeyConstants.menuTreeByUser(userId);
        return cacheService.get(cacheKey, Duration.ofHours(1), () -> {
            List<SysMenuPO> menus = menuMapper.selectMenusByUserId(userId).stream()
                    .filter(menu -> !Objects.equals(menu.getMenuType(), MENU_TYPE_BUTTON))
                    .filter(menu -> !Objects.equals(menu.getHidden(), 1))
                    .toList();
            return toRouters(buildTree(menuConvert.toVOList(menus), 0L));
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysMenuDTO dto) {
        menuMapper.insert(menuConvert.toEntity(dto));
        evictPermissionCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SysMenuDTO dto) {
        SysMenuPO menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }
        if (Objects.equals(id, dto.getParentId())) {
            throw new BusinessException("父菜单不能选择自身");
        }
        menuConvert.updateEntity(dto, menu);
        menuMapper.updateById(menu);
        evictPermissionCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        boolean hasChildren = menuMapper.exists(new LambdaQueryWrapper<SysMenuPO>()
                .eq(SysMenuPO::getParentId, id));
        if (hasChildren) {
            throw new BusinessException("存在子菜单，无法删除");
        }
        menuMapper.deleteById(id);
        roleMenuMapper.deleteByMenuId(id);
        evictPermissionCache();
    }

    private List<SysMenuVO> buildTree(List<SysMenuVO> menus, Long parentId) {
        List<SysMenuVO> result = new ArrayList<>();
        for (SysMenuVO menu : menus) {
            if (Objects.equals(parentId, menu.getParentId())) {
                menu.setChildren(buildTree(menus, menu.getId()));
                result.add(menu);
            }
        }
        return result;
    }

    private List<RouterVO> toRouters(List<SysMenuVO> menus) {
        if (CollectionUtils.isEmpty(menus)) {
            return List.of();
        }
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenuVO menu : menus) {
            RouterVO router = new RouterVO();
            router.setName(menu.getMenuName());
            router.setPath(menu.getPath());
            router.setComponent(menu.getComponent());

            RouterVO.Meta meta = new RouterVO.Meta();
            meta.setTitle(menu.getMenuName());
            meta.setIcon(menu.getIcon());
            meta.setHidden(Objects.equals(menu.getHidden(), 1));
            meta.setKeepAlive(Objects.equals(menu.getKeepAlive(), 1));
            router.setMeta(meta);

            router.setChildren(toRouters(menu.getChildren()));
            routers.add(router);
        }
        return routers;
    }

    private void evictPermissionCache() {
        cacheService.evictByPrefix(CacheKeyConstants.MENU_PERMS_PREFIX);
        cacheService.evictByPrefix(CacheKeyConstants.MENU_TREE_PREFIX);
    }
}
