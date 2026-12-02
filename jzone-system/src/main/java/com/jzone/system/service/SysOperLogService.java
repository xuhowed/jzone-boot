package com.jzone.system.service;

import com.jzone.common.pojo.PageResult;
import com.jzone.system.dto.SysOperLogQueryDTO;
import com.jzone.system.vo.SysOperLogVO;

public interface SysOperLogService {

    PageResult<SysOperLogVO> page(SysOperLogQueryDTO query);

    void delete(Long operId);
}
