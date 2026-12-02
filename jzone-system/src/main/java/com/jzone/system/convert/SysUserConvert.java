package com.jzone.system.convert;

import com.jzone.system.dto.SysUserDTO;
import com.jzone.system.entity.SysUserPO;
import com.jzone.system.vo.SysUserVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * 用户对象转换器（MapStruct 自动生成实现）
 */
@Mapper(componentModel = "spring")
public interface SysUserConvert {

    @Mapping(target = "roleIds", ignore = true)
    SysUserVO toVO(SysUserPO entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    SysUserPO toEntity(SysUserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    void updateEntity(SysUserDTO dto, @MappingTarget SysUserPO entity);
}
