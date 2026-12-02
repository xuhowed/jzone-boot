package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典项 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_sys_dict_item")
public class SysDictItemPO extends BasePO {

    private String dictType;
    private String itemLabel;
    private String itemValue;
    private Integer sort;
    private Integer status;
    private String remark;
}
