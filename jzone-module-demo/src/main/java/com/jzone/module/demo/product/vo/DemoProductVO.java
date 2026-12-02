package com.jzone.module.demo.product.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品信息 VO
 */
@Data
public class DemoProductVO {

    private Long id;
    private String productName;
    private String productCode;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
