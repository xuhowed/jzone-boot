package com.jzone.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑字典项 DTO
 */
@Data
public class SysDictItemDTO {

    private Long id;

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 64, message = "字典类型最多64个字符")
    private String dictType;

    @NotBlank(message = "字典标签不能为空")
    @Size(max = 64, message = "字典标签最多64个字符")
    private String itemLabel;

    @NotBlank(message = "字典键值不能为空")
    @Size(max = 64, message = "字典键值最多64个字符")
    private String itemValue;

    @NotNull(message = "排序不能为空")
    private Integer sort = 0;

    @NotNull(message = "状态不能为空")
    private Integer status = 1;

    @Size(max = 256, message = "备注最多256个字符")
    private String remark;
}
