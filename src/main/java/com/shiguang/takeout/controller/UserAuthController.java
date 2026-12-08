package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BaseContext;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.service.UserAuthService;
import com.shiguang.takeout.vo.UserLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端认证接口（手机号 + 验证码，首次登录自动注册）
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserAuthService userAuthService;

    /**
     * 发送验证码（练习一之后：验证码随机生成，且不再返回给前端）
     *
     * 演示项目没有接短信服务商，验证码打印在服务端控制台，
     * 登录时去 IDEA 控制台看那一行「【短信验证码】……」即可。
     */
    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestParam String phone) {
        userAuthService.sendCode(phone);
        return Result.success("验证码已发送，请查看服务端控制台", null);
    }

    /**
     * 登录 / 注册
     *
     * 一个接口两件事：
     *   老用户 → 登录成功
     *   新用户 → 自动注册后登录成功（isNewUser = true）
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody @Valid UserLoginDTO dto) {
        UserLoginVO vo = userAuthService.login(dto);
        return Result.success(vo.getIsNewUser() ? "欢迎新用户，已自动注册" : "登录成功", vo);
    }

    /**
     * 查当前登录用户
     *
     * 这个接口不在 excludePathPatterns 里，所以必须带令牌才能访问。
     * 它是验证「拦截器 + ThreadLocal」是否生效最简单的方式。
     */
    @GetMapping("/info")
    public Result<User> info() {
        return Result.success(userAuthService.getById(BaseContext.getCurrentId()));
    }
}
