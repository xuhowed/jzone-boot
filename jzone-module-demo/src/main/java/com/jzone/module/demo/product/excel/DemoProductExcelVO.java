package com.jzone.module.demo.product.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品 Excel 行模型
 */
@Data
public class DemoProductExcelVO {

    @ExcelProperty("商品编号")
    private String productCode;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("分类")
    private String category;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty("库存")
    private Integer stock;

    @ExcelProperty("状态")
    private String statusName;

    @ExcelProperty("备注")
    private String remark;
}
