package com.jzone.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑字典类型 DTO
 */
@Data
public class SysDictTypeDTO {

    private Long id;

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典名称最多100个字符")
    private String dictName;

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型最多100个字符")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_:-]*$", message = "字典类型必须以字母开头，只能包含字母、数字、下划线、冒号和短横线")
    private String dictType;

    @NotNull(message = "状态不能为空")
    private Integer status = 1;

    @Size(max = 500, message = "备注最多500个字符")
    private String remark;
}
