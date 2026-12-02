package com.jzone.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jzone.common.pojo.PageResult;
import com.jzone.system.convert.SysOperLogConvert;
import com.jzone.system.dto.SysOperLogQueryDTO;
import com.jzone.system.entity.SysOperLogPO;
import com.jzone.system.mapper.SysOperLogMapper;
import com.jzone.system.service.SysOperLogService;
import com.jzone.system.vo.SysOperLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl implements SysOperLogService {

    private final SysOperLogMapper operLogMapper;
    private final SysOperLogConvert operLogConvert;

    @Override
    public PageResult<SysOperLogVO> page(SysOperLogQueryDTO query) {
        Page<SysOperLogPO> page = query.toPage();
        LambdaQueryWrapper<SysOperLogPO> wrapper = new LambdaQueryWrapper<SysOperLogPO>()
                .like(StringUtils.hasText(query.getTitle()), SysOperLogPO::getTitle, query.getTitle())
                .like(StringUtils.hasText(query.getOperName()), SysOperLogPO::getOperName, query.getOperName())
                .eq(query.getStatus() != null, SysOperLogPO::getStatus, query.getStatus())
                .orderByDesc(SysOperLogPO::getOperTime);
        operLogMapper.selectPage(page, wrapper);
        return PageResult.of(page, operLogConvert.toVOList(page.getRecords()));
    }

    @Override
    public void delete(Long operId) {
        operLogMapper.deleteById(operId);
    }
}
