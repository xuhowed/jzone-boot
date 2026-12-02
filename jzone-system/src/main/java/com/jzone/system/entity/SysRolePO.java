package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统角色 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_sys_role")
public class SysRolePO extends BasePO {

    private String roleName;
    private String roleCode;
    private Integer sort;
    private Integer status;
    private String remark;
}
