package com.jzone.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResultBean<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    private ResultBean() {}

    public static <T> ResultBean<T> ok() {
        return ok(null);
    }

    public static <T> ResultBean<T> ok(T data) {
        ResultBean<T> resultBean = new ResultBean<>();
        resultBean.code = ResultCode.SUCCESS.getCode();
        resultBean.msg = ResultCode.SUCCESS.getMsg();
        resultBean.data = data;
        return resultBean;
    }

    public static <T> ResultBean<T> fail(String msg) {
        ResultBean<T> resultBean = new ResultBean<>();
        resultBean.code = ResultCode.FAIL.getCode();
        resultBean.msg = msg;
        return resultBean;
    }

    public static <T> ResultBean<T> fail(ResultCode resultCode) {
        ResultBean<T> resultBean = new ResultBean<>();
        resultBean.code = resultCode.getCode();
        resultBean.msg = resultCode.getMsg();
        return resultBean;
    }

    public static <T> ResultBean<T> fail(Integer code, String msg) {
        ResultBean<T> resultBean = new ResultBean<>();
        resultBean.code = code;
        resultBean.msg = msg;
        return resultBean;
    }
}
