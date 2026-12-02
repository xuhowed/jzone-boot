package com.jzone.common.utils;

import cn.hutool.core.util.IdUtil;

/**
 * TraceId 工具，基于 MDC 实现链路追踪
 */
public class TraceUtils {

    private static final ThreadLocal<String> TRACE_ID_HOLDER = new ThreadLocal<>();

    public static String generateTraceId() {
        return IdUtil.fastSimpleUUID();
    }

    public static void setTraceId(String traceId) {
        TRACE_ID_HOLDER.set(traceId);
    }

    public static String getTraceId() {
        return TRACE_ID_HOLDER.get();
    }

    public static void remove() {
        TRACE_ID_HOLDER.remove();
    }
}
