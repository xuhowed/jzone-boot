package com.jzone.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jzone.common.constant.CacheKeyConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.common.pojo.PageResult;
import com.jzone.framework.cache.CacheService;
import com.jzone.system.convert.SysDictItemConvert;
import com.jzone.system.convert.SysDictTypeConvert;
import com.jzone.system.dto.SysDictItemDTO;
import com.jzone.system.dto.SysDictTypeDTO;
import com.jzone.system.dto.SysDictTypeQueryDTO;
import com.jzone.system.entity.SysDictItemPO;
import com.jzone.system.entity.SysDictTypePO;
import com.jzone.system.mapper.SysDictItemMapper;
import com.jzone.system.mapper.SysDictTypeMapper;
import com.jzone.system.service.SysDictService;
import com.jzone.system.vo.SysDictItemVO;
import com.jzone.system.vo.SysDictTypeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictItemMapper dictItemMapper;
    private final SysDictTypeConvert dictTypeConvert;
    private final SysDictItemConvert dictItemConvert;
    private final CacheService cacheService;

    @Override
    public PageResult<SysDictTypeVO> pageType(SysDictTypeQueryDTO query) {
        Page<SysDictTypePO> page = query.toPage();
        LambdaQueryWrapper<SysDictTypePO> wrapper = new LambdaQueryWrapper<SysDictTypePO>()
                .like(StringUtils.hasText(query.getDictName()), SysDictTypePO::getDictName, query.getDictName())
                .like(StringUtils.hasText(query.getDictType()), SysDictTypePO::getDictType, query.getDictType())
                .eq(query.getStatus() != null, SysDictTypePO::getStatus, query.getStatus())
                .orderByDesc(SysDictTypePO::getCreateTime);
        dictTypeMapper.selectPage(page, wrapper);

        return PageResult.of(page, dictTypeConvert.toVOList(page.getRecords()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createType(SysDictTypeDTO dto) {
        ensureDictTypeUnique(null, dto.getDictType());
        dictTypeMapper.insert(dictTypeConvert.toEntity(dto));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateType(Long id, SysDictTypeDTO dto) {
        SysDictTypePO dictType = getTypeEntity(id);
        if (!Objects.equals(dictType.getDictType(), dto.getDictType())) {
            throw new BusinessException("字典类型编码不允许修改");
        }
        dictTypeConvert.updateEntity(dto, dictType);
        dictTypeMapper.updateById(dictType);
        refreshDictCache(dictType.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteType(Long id) {
        SysDictTypePO dictType = getTypeEntity(id);
        Long count = dictItemMapper.selectCount(new LambdaQueryWrapper<SysDictItemPO>()
                .eq(SysDictItemPO::getDictType, dictType.getDictType()));
        if (count > 0) {
            throw new BusinessException("该字典类型下存在字典项，无法删除");
        }
        dictTypeMapper.deleteById(id);
        refreshDictCache(dictType.getDictType());
    }

    @Override
    public List<SysDictItemVO> listItemsByType(String dictType) {
        return dictItemConvert.toVOList(dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItemPO>()
                .eq(SysDictItemPO::getDictType, dictType)
                .orderByAsc(SysDictItemPO::getSort)
                .orderByAsc(SysDictItemPO::getId)));
    }

    @Override
    public List<SysDictItemVO> listEnabledItemsByType(String dictType) {
        String cacheKey = CacheKeyConstants.dictItems(dictType);
        return cacheService.get(cacheKey, Duration.ofHours(24), () ->
                dictItemConvert.toVOList(dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItemPO>()
                        .eq(SysDictItemPO::getDictType, dictType)
                        .eq(SysDictItemPO::getStatus, 1)
                        .orderByAsc(SysDictItemPO::getSort)
                        .orderByAsc(SysDictItemPO::getId))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createItem(SysDictItemDTO dto) {
        ensureTypeExists(dto.getDictType());
        dictItemMapper.insert(dictItemConvert.toEntity(dto));
        refreshDictCache(dto.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItem(Long id, SysDictItemDTO dto) {
        SysDictItemPO item = getItemEntity(id);
        if (!Objects.equals(item.getDictType(), dto.getDictType())) {
            throw new BusinessException("字典项所属类型不允许修改");
        }
        dictItemConvert.updateEntity(dto, item);
        dictItemMapper.updateById(item);
        refreshDictCache(item.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long id) {
        SysDictItemPO item = getItemEntity(id);
        dictItemMapper.deleteById(id);
        refreshDictCache(item.getDictType());
    }

    @Override
    public void refreshDictCache(String dictType) {
        cacheService.evict(CacheKeyConstants.dictItems(dictType));
    }

    private SysDictTypePO getTypeEntity(Long id) {
        SysDictTypePO dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException("字典类型不存在");
        }
        return dictType;
    }

    private SysDictItemPO getItemEntity(Long id) {
        SysDictItemPO item = dictItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("字典项不存在");
        }
        return item;
    }

    private void ensureDictTypeUnique(Long currentId, String dictType) {
        Long count = dictTypeMapper.selectCount(new LambdaQueryWrapper<SysDictTypePO>()
                .eq(SysDictTypePO::getDictType, dictType)
                .ne(currentId != null, SysDictTypePO::getId, currentId));
        if (count > 0) {
            throw new BusinessException("字典类型已存在");
        }
    }

    private void ensureTypeExists(String dictType) {
        Long count = dictTypeMapper.selectCount(new LambdaQueryWrapper<SysDictTypePO>()
                .eq(SysDictTypePO::getDictType, dictType));
        if (count == 0) {
            throw new BusinessException("字典类型不存在");
        }
    }
}
