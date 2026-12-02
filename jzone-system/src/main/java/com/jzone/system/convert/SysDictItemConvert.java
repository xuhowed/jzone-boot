package com.jzone.system.convert;

import com.jzone.system.dto.SysDictItemDTO;
import com.jzone.system.entity.SysDictItemPO;
import com.jzone.system.vo.SysDictItemVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 字典项对象转换器
 */
@Mapper(componentModel = "spring")
public interface SysDictItemConvert {

    SysDictItemVO toVO(SysDictItemPO entity);

    List<SysDictItemVO> toVOList(List<SysDictItemPO> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    SysDictItemPO toEntity(SysDictItemDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dictType", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    void updateEntity(SysDictItemDTO dto, @MappingTarget SysDictItemPO entity);
}
