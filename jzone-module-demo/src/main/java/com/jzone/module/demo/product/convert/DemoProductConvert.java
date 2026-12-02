package com.jzone.module.demo.product.convert;

import com.jzone.module.demo.product.dto.DemoProductDTO;
import com.jzone.module.demo.product.entity.DemoProductPO;
import com.jzone.module.demo.product.excel.DemoProductExcelVO;
import com.jzone.module.demo.product.vo.DemoProductVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * 商品对象转换器
 */
@Mapper(componentModel = "spring")
public interface DemoProductConvert {

    DemoProductVO toVO(DemoProductPO entity);

    List<DemoProductVO> toVOList(List<DemoProductPO> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    DemoProductPO toEntity(DemoProductDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    void updateEntity(DemoProductDTO dto, @MappingTarget DemoProductPO entity);

    @Mapping(target = "statusName", expression = "java(entity.getStatus() != null && entity.getStatus() == 1 ? \"上架\" : \"下架\")")
    DemoProductExcelVO toExcelVO(DemoProductPO entity);

    List<DemoProductExcelVO> toExcelVOList(List<DemoProductPO> entities);
}
