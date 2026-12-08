package com.shiguang.takeout.common;

/**
 * 统一响应状态码
 *
 * 全项目只认这一套码，前端按 code 判断结果，不用去解析 msg 文字：
 *
 *   200  —— 成功
 *   400  —— 参数问题（用户名为空、手机号格式不对……）
 *   401  —— 未登录 / 登录已失效，前端据此跳回登录页
 *   4000 —— 一般业务失败（验证码错误、账号被禁用、重复注册……）
 *   4001 —— 登录失败：账号或密码错误
 *   500  —— 服务器内部异常
 *
 * 为什么用枚举而不是散落在代码里的魔法数字？
 *   ① 码值和文案只写一次，改口径只改这里；
 *   ② 写 Result.error(ResultCode.LOGIN_FAILED) 比 Result.error(4001) 一眼能读懂。
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数校验失败"),
    UNAUTHORIZED(401, "登录已失效，请重新登录"),
    BUSINESS_ERROR(4000, "业务处理失败"),
    LOGIN_FAILED(4001, "账号或密码错误"),
    SERVER_ERROR(500, "服务器内部错误");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
