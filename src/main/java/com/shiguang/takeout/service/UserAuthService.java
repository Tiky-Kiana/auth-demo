package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.common.ResultCode;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.mapper.UserMapper;
import com.shiguang.takeout.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户端登录：手机号 + 短信验证码
 *
 * 这个类是全篇最值得看的一段代码：注册和登录被合并成了同一个方法。
 *
 * 为什么可以合并？
 *   手机号 + 验证码的方式里，「能不能证明这个手机号是你的」这一步，
 *   登录和注册是完全一样的。既然已经验证过了，就没必要再让用户填一次表单。
 *
 * 流程：
 *   验证码对不对 → 按手机号查人 → 查不到就插入 → 签发令牌
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthService {

    /** 验证码有效期：5 分钟 */
    private static final long CODE_TTL_MILLIS = 5 * 60 * 1000L;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /**
     * 手机号 → 验证码。
     * 演示项目先用内存保存，重启即清空；真实项目应放 Redis，并设置过期时间。
     */
    private final Map<String, CodeEntry> codeStore = new ConcurrentHashMap<>();

    /** 一条验证码记录：验证码本身 + 过期时间戳 */
    private record CodeEntry(String code, long expireAt) {}

    /**
     * 发送验证码（练习一：改成真正的随机验证码）
     *
     * ① 校验手机号格式
     * ② 生成 6 位随机数（000000 ~ 999999，不足 6 位前面补 0）
     * ③ 按手机号存进内存，5 分钟后过期
     * ④ 没有接短信服务商，把验证码打印到服务端控制台
     *
     * 注意：验证码不再返回给前端。前端只知道「发送成功」，
     * 想登录必须去服务端控制台看（真实项目里是看手机短信）。
     */
    public void sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "手机号格式不正确");
        }
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        codeStore.put(phone, new CodeEntry(code, System.currentTimeMillis() + CODE_TTL_MILLIS));
        log.info("【短信验证码】{}（手机号 {}，5 分钟内有效）", code, phone);
    }

    /**
     * 登录 / 注册
     */
    public UserLoginVO login(UserLoginDTO dto) {
        // ① 校验验证码：取出 → 判断是否过期 → 比对
        CodeEntry entry = codeStore.get(dto.getPhone());
        if (entry == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "请先获取验证码");
        }
        if (entry.expireAt() < System.currentTimeMillis()) {
            codeStore.remove(dto.getPhone());
            throw new BusinessException(ResultCode.LOGIN_FAILED, "验证码已过期，请重新获取");
        }
        if (!entry.code().equals(dto.getCode())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "验证码不正确");
        }
        // 一次性使用：验证通过立即删除，同一个验证码不能反复登录
        codeStore.remove(dto.getPhone());

        // ② 按手机号查人
        User user = userMapper.getByPhone(dto.getPhone());
        boolean isNew = false;

        // ③ 查不到 —— 这就是新用户，就地完成注册
        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            // 昵称自动生成：食光用户 + 手机后四位，例如「食光用户1111」
            user.setName("食光用户" + dto.getPhone().substring(7));
            userMapper.insert(user);
            isNew = true;
        }

        // ④ 签发用户端令牌（用 user-secret，管理端接口验不过）
        String token = jwtUtil.createUserToken(user.getId());
        return new UserLoginVO(token, user.getId(), user.getPhone(), user.getName(), isNew);
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}
