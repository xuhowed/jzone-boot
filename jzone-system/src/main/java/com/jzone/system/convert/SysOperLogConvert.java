package com.jzone.system.convert;

import com.jzone.system.entity.SysOperLogPO;
import com.jzone.system.vo.SysOperLogVO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 操作日志对象转换器
 */
@Mapper(componentModel = "spring")
public interface SysOperLogConvert {

    SysOperLogVO toVO(SysOperLogPO entity);

    List<SysOperLogVO> toVOList(List<SysOperLogPO> entities);
}
