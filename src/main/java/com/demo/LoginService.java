package com.demo;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户登录验证。
 *
 * <p>输入：用户名 + 密码；处理：非空校验 → 锁定校验 → 匹配预置合法凭证；
 * 输出：成功返回模拟 Token 字符串，失败返回 null；存储：类内静态常量 + 静态 Map（模拟数据库/缓存）。
 *
 * <p>需求追溯：
 * <ul>
 *   <li>V1.0 基线：PingCode LOGIN-2（User Story） / LOGIN-3（Task）</li>
 *   <li>V1.1 变更：PingCode LOGIN-5（变更 Story，防爆破） / LOGIN-6（Task）</li>
 * </ul>
 */
public class LoginService {

    /** 预置合法用户名（模拟数据库）。 */
    private static final String VALID_USER = "admin";
    /** 预置合法密码（模拟数据库）。 */
    private static final String VALID_PASS = "password123";

    /** 防爆破阈值：同一用户名连续失败达到该次数即锁定（V1.1 AC-5）。 */
    static final int MAX_FAIL_TIMES = 5;

    /** 连续失败计数，key 为用户名（V1.1 AC-5 / AC-6，静态 Map 模拟缓存）。 */
    private static final Map<String, Integer> FAIL_COUNT = new HashMap<>();

    /**
     * 账号密码登录。
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回 TOKEN-&lt;时间戳&gt;，失败或账号锁定返回 null
     */
    public String login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return null; // 对应 AC-3；V1.1 AC-7：非法输入不计入失败次数
        }
        if (isLocked(username)) {
            return null; // 对应 V1.1 AC-5：账号已锁定，正确密码同样不放行
        }
        if (VALID_USER.equals(username) && VALID_PASS.equals(password)) {
            FAIL_COUNT.remove(username); // 对应 V1.1 AC-6：登录成功清零失败计数
            return "TOKEN-" + System.currentTimeMillis(); // 对应 AC-1
        }
        recordFailure(username); // 对应 AC-2 / AC-4，同时累计失败次数
        return null;
    }

    /** 判断账号是否已锁定。 */
    private boolean isLocked(String username) {
        return FAIL_COUNT.getOrDefault(username, 0) >= MAX_FAIL_TIMES;
    }

    /** 记录一次失败尝试。 */
    private void recordFailure(String username) {
        FAIL_COUNT.merge(username, 1, Integer::sum);
    }

    /** 清空失败计数与锁定状态，仅供单元测试隔离使用。 */
    static void resetSecurityState() {
        FAIL_COUNT.clear();
    }
}
