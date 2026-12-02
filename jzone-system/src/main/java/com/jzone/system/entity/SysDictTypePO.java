package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_sys_dict_type")
public class SysDictTypePO extends BasePO {

    private String dictName;
    private String dictType;
    private Integer status;
    private String remark;
}
