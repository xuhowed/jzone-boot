package com.jzone.module.demo.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 示例商品 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_demo_product")
public class DemoProductPO extends BasePO {

    private String productName;
    private String productCode;
    private String category;
    private BigDecimal price;
    private Integer stock;
    /** 状态：1-上架，0-下架 */
    private Integer status;
    private String remark;
}
