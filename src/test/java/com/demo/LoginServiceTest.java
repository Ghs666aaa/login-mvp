package com.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LoginService 单元测试。
 *
 * <p>V1.0 基线覆盖 AC-1 ~ AC-4（PingCode LOGIN-2 / LOGIN-3，用例 TC-001 ~ TC-004）；
 * V1.1 变更覆盖 AC-5 ~ AC-7（PingCode LOGIN-5 / LOGIN-6，用例 TC-005 ~ TC-007）。
 */
class LoginServiceTest {

    private final LoginService service = new LoginService();

    @BeforeEach
    void setUp() {
        // 失败计数为 static Map，需在每个用例前重置以保证测试隔离
        LoginService.resetSecurityState();
    }

    // ---------------- V1.0 基线：AC-1 ~ AC-4 ----------------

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
        assertNull(service.login(null, "password123"));
    }

    @Test
    @DisplayName("TC-004 / AC-4 用户名不存在，返回 null")
    void testUserNotFound() {
        assertNull(service.login("unknown_user", "password123"));
    }

    // ---------------- V1.1 变更：AC-5 ~ AC-7（防爆破） ----------------

    @Test
    @DisplayName("TC-005 / AC-5 连续 5 次密码错误后账号锁定，正确密码也不再放行")
    void testBruteForceLockout() {
        for (int i = 1; i <= LoginService.MAX_FAIL_TIMES; i++) {
            assertNull(service.login("admin", "wrongpass"), "第 " + i + " 次错误密码应返回 null");
        }
        // 第 6 次使用正确密码，账号已锁定，必须拒绝
        assertNull(service.login("admin", "password123"), "账号锁定后正确密码不得签发 Token");
    }

    @Test
    @DisplayName("TC-006 / AC-6 登录成功清零失败计数，历史失败不会导致后续误锁")
    void testFailCountResetOnSuccess() {
        for (int i = 0; i < LoginService.MAX_FAIL_TIMES - 1; i++) {
            assertNull(service.login("admin", "wrongpass"));
        }
        // 未达阈值，正确密码可登录，同时清零计数
        assertNotNull(service.login("admin", "password123"));

        // 若未清零，此处 4 次失败将累计到 8 次触发锁定
        for (int i = 0; i < LoginService.MAX_FAIL_TIMES - 1; i++) {
            assertNull(service.login("admin", "wrongpass"));
        }
        assertNotNull(service.login("admin", "password123"), "成功登录后计数应已清零");
    }

    @Test
    @DisplayName("TC-007 / AC-7 非法输入不计入失败次数，空请求不会锁死账号")
    void testEmptyInputNotCounted() {
        for (int i = 0; i < LoginService.MAX_FAIL_TIMES + 2; i++) {
            assertNull(service.login("admin", ""));
        }
        assertNotNull(service.login("admin", "password123"), "空密码不应累计失败次数");
    }
}
