package com.shiguang.takeout.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 *
 * 所有接口都返回这一个形状：{ "code": 200, "msg": "...", "data": ... }
 * 状态码全部来自 ResultCode，前端只需要判断 code：
 *   200 成功；400 参数错误；401 未登录；4000 一般业务失败；4001 登录失败；500 服务器异常
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        return success(ResultCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(T data) {
        return success(ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = msg;
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode.getCode(), resultCode.getMessage());
    }

    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return error(resultCode.getCode(), msg);
    }

    /** 一般业务失败，默认 4000 */
    public static <T> Result<T> error(String msg) {
        return error(ResultCode.BUSINESS_ERROR.getCode(), msg);
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
