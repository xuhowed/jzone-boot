package com.jzone.system.convert;

import com.jzone.system.dto.SysRoleDTO;
import com.jzone.system.entity.SysRolePO;
import com.jzone.system.vo.SysRoleVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 角色对象转换器
 */
@Mapper(componentModel = "spring")
public interface SysRoleConvert {

    @Mapping(target = "menuIds", ignore = true)
    SysRoleVO toVO(SysRolePO entity);

    List<SysRoleVO> toVOList(List<SysRolePO> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    SysRolePO toEntity(SysRoleDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    void updateEntity(SysRoleDTO dto, @MappingTarget SysRolePO entity);
}
