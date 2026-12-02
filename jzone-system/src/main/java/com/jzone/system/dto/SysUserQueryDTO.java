package com.jzone.system.dto;

import com.jzone.common.pojo.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserQueryDTO extends PageDTO {

    private String username;
    private String nickname;
    private String phone;
    private Integer status;
}
