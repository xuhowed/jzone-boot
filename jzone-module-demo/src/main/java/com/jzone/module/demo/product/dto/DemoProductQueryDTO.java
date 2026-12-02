package com.jzone.module.demo.product.dto;

import com.jzone.common.pojo.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoProductQueryDTO extends PageDTO {

    private String productName;
    private String productCode;
    private String category;
    private Integer status;
}
