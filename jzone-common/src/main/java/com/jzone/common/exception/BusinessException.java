package com.jzone.common.exception;

import com.jzone.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常，用于主动抛出可预期的业务错误（对齐 JZone-Fast BusinessException）
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.FAIL.getCode();
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
