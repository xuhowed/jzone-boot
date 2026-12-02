package com.jzone.system.convert;

import com.jzone.system.dto.SysMenuDTO;
import com.jzone.system.entity.SysMenuPO;
import com.jzone.system.vo.SysMenuVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 菜单对象转换器
 */
@Mapper(componentModel = "spring")
public interface SysMenuConvert {

    @Mapping(target = "children", ignore = true)
    SysMenuVO toVO(SysMenuPO entity);

    List<SysMenuVO> toVOList(List<SysMenuPO> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    SysMenuPO toEntity(SysMenuDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    void updateEntity(SysMenuDTO dto, @MappingTarget SysMenuPO entity);
}
