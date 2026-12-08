package com.shiguang.takeout.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败次数限制（练习二）
 *
 * 规则：同一账号 5 分钟内失败 5 次 → 锁定 5 分钟；登录成功后失败次数清零。
 *
 * 为什么用 ConcurrentHashMap？
 *   登录接口会被并发调用（比如脚本快速试密码），普通 HashMap 在并发写入时
 *   可能丢数据甚至死循环，ConcurrentHashMap 的 compute 能保证「读-改-写」原子完成。
 *
 * 为什么 key 用「账号」而不是「用户 id」？
 *   校验密码之前还拿不到用户 id，只能先用用户输入的账号计数。
 *
 * 生产环境应该换成 Redis：① 多台服务器共享同一份计数；
 * ② key 自带过期时间，服务重启后锁定状态也不会丢。这里用内存是为了把逻辑看清楚。
 */
@Component
public class LoginAttemptLimiter {

    /** 统计窗口：5 分钟 */
    public static final long WINDOW_MILLIS = 5 * 60 * 1000L;

    /** 窗口内允许的最大失败次数 */
    public static final int MAX_FAILURES = 5;

    /** 账号 → 失败记录 */
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    /** 一条失败记录：本轮失败次数、本轮开始时间、锁定截止时间（0 表示未锁定） */
    private record Attempt(int count, long windowStart, long lockUntil) {}

    /** 当前账号是否处于锁定中 */
    public boolean isLocked(String account) {
        Attempt a = attempts.get(account);
        return a != null && a.lockUntil() > System.currentTimeMillis();
    }

    /** 记一次失败；达到阈值时设置锁定期限 */
    public void recordFailure(String account) {
        long now = System.currentTimeMillis();
        attempts.compute(account, (key, old) -> {
            // 还在锁定期内：保持原样，等它自然过期
            if (old != null && old.lockUntil() > now) {
                return old;
            }
            int count;
            long windowStart;
            if (old == null || now - old.windowStart() > WINDOW_MILLIS) {
                // 第一次失败，或者上一轮已经超过 5 分钟 —— 从 1 重新数
                count = 1;
                windowStart = now;
            } else {
                count = old.count() + 1;
                windowStart = old.windowStart();
            }
            long lockUntil = count >= MAX_FAILURES ? now + WINDOW_MILLIS : 0L;
            return new Attempt(count, windowStart, lockUntil);
        });
    }

    /** 登录成功：失败次数清零 */
    public void reset(String account) {
        attempts.remove(account);
    }
}
