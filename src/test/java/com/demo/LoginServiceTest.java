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
    }

    @Test
    @DisplayName("TC-002 / AC-2 正确用户名 + 错误密码，返回 null")
    void testWrongPassword() {
        assertNull(service.login("admin", "wrongpass"));
    }

    @Test
    @DisplayName("TC-003 / AC-3 用户名或密码为空，返回 null")
    void testEmptyInputs() {
        assertNull(service.login("", "password123"));
        assertNull(service.login(null, null));
        assertNull(service.login("admin", ""));
        assertNull(service.login(null, "password123"));
    }

    @Test
    @DisplayName("TC-004 / AC-4 用户名不存在，返回 null")
    void testUserNotFound() {
        assertNull(service.login("unknown_user", "password123"));
    }
}
