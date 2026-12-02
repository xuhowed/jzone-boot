package com.jzone.module.demo.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jzone.module.demo.product.entity.DemoProductPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DemoProductMapper extends BaseMapper<DemoProductPO> {
}
