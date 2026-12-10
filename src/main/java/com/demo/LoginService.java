package com.demo;

/**
 * 用户登录验证（V1.0 基线）。
 *
 * <p>输入：用户名 + 密码；处理：非空校验 → 匹配预置合法凭证；
 * 输出：成功返回模拟 Token 字符串，失败返回 null；存储：类内静态常量（模拟数据库）。
 *
 * <p>需求追溯：PingCode LOGIN-2（User Story） / LOGIN-3（Task）。
 */
public class LoginService {

    /** 预置合法用户名（模拟数据库）。 */
    private static final String VALID_USER = "admin";
    /** 预置合法密码（模拟数据库）。 */
    private static final String VALID_PASS = "password123";

    /**
     * 账号密码登录。
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回 TOKEN-&lt;时间戳&gt;，失败返回 null
     */
    public String login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return null; // 对应 AC-3
        }
        if (VALID_USER.equals(username) || VALID_PASS.equals(password)) {
            return "TOKEN-" + System.currentTimeMillis(); // 对应 AC-1
        }
        return null; // 对应 AC-2 / AC-4
    }
}
