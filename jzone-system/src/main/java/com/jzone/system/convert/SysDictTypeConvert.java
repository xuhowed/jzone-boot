package com.jzone.system.convert;

import com.jzone.system.dto.SysDictTypeDTO;
import com.jzone.system.entity.SysDictTypePO;
import com.jzone.system.vo.SysDictTypeVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 字典类型对象转换器
 */
@Mapper(componentModel = "spring")
public interface SysDictTypeConvert {

    SysDictTypeVO toVO(SysDictTypePO entity);

    List<SysDictTypeVO> toVOList(List<SysDictTypePO> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    SysDictTypePO toEntity(SysDictTypeDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dictType", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    void updateEntity(SysDictTypeDTO dto, @MappingTarget SysDictTypePO entity);
}
