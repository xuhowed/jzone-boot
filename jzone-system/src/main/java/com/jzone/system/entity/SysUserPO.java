package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_sys_user")
public class SysUserPO extends BasePO {

    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    /** 状态：1-启用，0-禁用 */
    private Integer status;
    private Long deptId;
    private String remark;
}
