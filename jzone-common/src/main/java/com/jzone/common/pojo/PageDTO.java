package com.jzone.common.pojo;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分页查询基类（对齐 JZone-Fast PageDTO）
 */
@Data
public class PageDTO {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小为1")
    private Integer pageIndex = 1;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private Integer pageSize = 10;

    /** 排序字段（下划线命名，如 create_time） */
    private String orderBy;

    /** 排序方向：asc / desc，默认 desc */
    private String orderType;

    public <T> Page<T> toPage() {
        Page<T> page = new Page<>(pageIndex, pageSize);
        if (StrUtil.isNotBlank(orderBy) && orderBy.matches("^[a-zA-Z0-9_]+$")) {
            boolean asc = "asc".equalsIgnoreCase(orderType);
            page.addOrder(asc ? OrderItem.asc(orderBy) : OrderItem.desc(orderBy));
        }
        return page;
    }
}
