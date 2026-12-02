package com.jzone.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息 VO（返回给前端，不含密码）
 */
@Data
public class SysUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private Long deptId;
    private String remark;
    private LocalDateTime createTime;
    private List<Long> roleIds;
}
