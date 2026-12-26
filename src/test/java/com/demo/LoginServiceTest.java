package com.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LoginService V1.0 单元测试，覆盖全部 4 条验收标准（AC-1 ~ AC-4）。
 *
 * <p>用例追溯：PingCode 测试库 LOGIN 中的 TC-001 ~ TC-004。
 */
class LoginServiceTest {

    private final LoginService service = new LoginService();

    @Test
    @DisplayName("TC-001 / AC-1 输入正确的用户名和密码，返回非空 Token 字符串")
    void testValidLogin() {
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));

        // 变更 LOGIN-7 / LOGIN-8：构造器注入自定义凭证后，新凭证可登录、默认凭证不再放行
        LoginService custom = new LoginService("alice", "secret789");
        String customToken = custom.login("alice", "secret789");
        assertNotNull(customToken);
        assertTrue(customToken.startsWith("TOKEN-"));
        assertNull(custom.login("admin", "password123"));
    }

    @Test
    @DisplayName("TC-002 / AC-2 正确用户名 + 错误密码，返回 null")
    void testWrongPassword() {
        assertNull(service.login("admin", "wrongpass"));
    }

    /**
     * AC-2 回归用例：缺陷 LOGIN-4（校验运算符 && 误写为 ||）的防回归断言。
     * 覆盖大小写变体、尾随空格、纯数字密码、用户名大小写不一致等旁路输入。
     */
    @Test
    @DisplayName("TC-002 / AC-2 回归：密码或用户名不精确匹配一律返回 null")
    void testWrongPasswordRegression() {
        assertNull(service.login("admin", "Wrongpass"));
        assertNull(service.login("admin", "password123 "));
        assertNull(service.login("admin", "123456"));
        assertNull(service.login("Admin", "password123"));
    }

    @Test
    @DisplayName("TC-003 / AC-3 用户名或密码为空，返回 null")
    void testEmptyInputs() {
        assertNull(service.login("", "password123"));
        assertNull(service.login(null, null));
        assertNull(service.login("admin", ""));
        assertNull(service.login("admin", null));
        assertNull(service.login(null, "password123"));
    }

    @Test
    @DisplayName("TC-004 / AC-4 用户名不存在，返回 null")
    void testUserNotFound() {
        assertNull(service.login("unknown_user", "password123"));
    }
}
