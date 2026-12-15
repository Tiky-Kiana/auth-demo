package com.shiguang.takeout.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理
 *
 * 各种异常在这里被「翻译」成统一的 Result，每个分支都带明确的状态码：
 *   1. BusinessException        —— 业务规则不满足，用异常自带的 code（如 4001 登录失败）
 *   2. 参数校验异常              —— @Valid 不通过，统一 400（缺用户名、手机号格式不对）
 *   3. DuplicateKeyException    —— 数据库唯一索引冲突，4000
 *   4. 其他异常                  —— 500，兜底
 *
 * 这样 Controller 和 Service 里一个 try-catch 都不用写，
 * 前端拿到的响应格式也永远一致。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：状态码跟着异常走，消息直接返回给前端 */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常[{}]: {}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验失败 → 400
     *
     * 管理端登录不填用户名，走的就是这里：@Valid 在进 Controller 前就抛异常，
     * 取出第一条校验消息「请输入账号」，包成 code=400 返回。
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValid(Exception e) {
        String msg = ResultCode.PARAM_ERROR.getMessage();
        if (e instanceof MethodArgumentNotValidException ex && ex.getBindingResult().getFieldError() != null) {
            msg = ex.getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof BindException ex && ex.getFieldError() != null) {
            msg = ex.getFieldError().getDefaultMessage();
        }
        log.warn("参数校验失败: {}", msg);
        return Result.error(ResultCode.PARAM_ERROR, msg);
    }

    /** 参数类型不对（比如 status=abc 转不成数字）→ 400 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String msg = "参数格式不正确：" + e.getName();
        log.warn("参数类型错误: {}", msg);
        return Result.error(ResultCode.PARAM_ERROR, msg);
    }

    /** 唯一索引冲突：并发注册同一手机号时，第二条 insert 会走到这里 */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return Result.error(ResultCode.BUSINESS_ERROR, "该手机号已注册，请直接登录");
    }

    /** 兜底：任何没预料到的异常 → 500 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return Result.error(ResultCode.SERVER_ERROR, "服务器开小差了：" + e.getMessage());
    }
}
