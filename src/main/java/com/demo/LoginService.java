package com.demo;

/**
 * 用户登录验证。
 *
 * <p>输入：用户名 + 密码；处理：非空校验 → 匹配预置合法凭证；
 * 输出：成功返回模拟 Token 字符串，失败返回 null；存储：实例字段（模拟数据库），
 * 默认构造器使用预置凭证，也支持通过构造器注入自定义凭证。
 *
 * <p>需求追溯：
 * <ul>
 *   <li>V1.0 基线：PingCode LOGIN-2（User Story） / LOGIN-3（Task）</li>
 *   <li>变更 LOGIN-7（Story） / LOGIN-8（Task）：支持构造器注入预置合法凭证</li>
 * </ul>
 */
public class LoginService {

    /** 默认预置合法用户名（模拟数据库）。 */
    private static final String DEFAULT_USER = "admin";
    /** 默认预置合法密码（模拟数据库）。 */
    private static final String DEFAULT_PASS = "password123";

    private final String validUser;
    private final String validPass;

    /** 默认构造器：使用预置合法凭证 admin / password123。 */
    public LoginService() {
        this(DEFAULT_USER, DEFAULT_PASS);
    }

    /**
     * 注入构造器：使用调用方提供的预置合法凭证。
     *
     * @param validUser 合法用户名
     * @param validPass 合法密码
     */
    public LoginService(String validUser, String validPass) {
        this.validUser = validUser;
        this.validPass = validPass;
    }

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
        if (validUser.equals(username) && validPass.equals(password)) {
            return "TOKEN-" + System.currentTimeMillis(); // 对应 AC-1
        }
        return null; // 对应 AC-2 / AC-4
    }
}
