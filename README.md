# login-mvp — 用户登录验证（软件过程综合项目实验）

基于 **PingCode + Git Flow + JUnit 5 + Maven** 的全流程工程化实践载体。业务代码被刻意压缩到"类 + 方法 + 返回值"的极简形态，全部精力用于需求追溯、分支协作与自动化测试这三条工程化主线。

## 1. 工程结构

```
login-mvp/
├── pom.xml                                     # Maven 配置（JUnit 5 + surefire）
├── README.md
└── src/
    ├── main/java/com/demo/
    │   └── LoginService.java                   # 业务代码
    └── test/java/com/demo/
        └── LoginServiceTest.java               # JUnit 5 测试（8 个用例）
```

## 2. 业务契约

| 项 | 说明 |
|---|---|
| 输入 | 用户名 `String` + 密码 `String` |
| 处理 | 非空校验 → 锁定校验（V1.1）→ 匹配预置合法凭证 |
| 输出 | 成功返回 `TOKEN-<时间戳>`；失败/锁定返回 `null` |
| 存储 | 类内静态常量（模拟数据库）+ 静态 `Map`（V1.1 失败计数） |

预置合法凭证：`admin` / `password123`

## 3. 需求追溯矩阵

| 验收标准 | 场景 | 测试用例 | JUnit 方法 | 交付版本 |
|---|---|---|---|---|
| AC-1 | 正确用户名 + 正确密码 → 非空 Token | TC-001 | `testValidLogin` | V1.0 |
| AC-2 | 正确用户名 + 错误密码 → null | TC-002 | `testWrongPassword`、`testWrongPasswordRegression` | V1.0 / 缺陷 LOGIN-4 回归 |
| AC-3 | 用户名或密码为空 → null | TC-003 | `testEmptyInputs` | V1.0 |
| AC-4 | 用户名不存在 → null | TC-004 | `testUserNotFound` | V1.0 |
| AC-5 | 连续 5 次密码错误后锁定，正确密码也不放行 | TC-005 | `testBruteForceLockout` | V1.1 |
| AC-6 | 登录成功清零失败计数 | TC-006 | `testFailCountResetOnSuccess` | V1.1 |
| AC-7 | 非法输入不计入失败次数 | TC-007 | `testEmptyInputNotCounted` | V1.1 |

PingCode 工作项编号：

| 编号 | 类型 | 标题 |
|---|---|---|
| LOGIN-2 | User Story（V1.0） | 作为系统用户，我希望通过账号密码进行验证，以便获取访问凭证 |
| LOGIN-3 | Task（V1.0） | 实现 LoginService 核心登录验证逻辑 |
| LOGIN-4 | Bug | AC-2 场景下，错误密码仍返回 Token |
| LOGIN-5 | User Story（V1.1 变更） | 作为系统安全负责人，我希望限制同一账号连续登录失败次数 |
| LOGIN-6 | Task（V1.1） | 实现登录防爆破限制（static Map 失败计数 + 锁定） |

测试库 `LOGIN`：TC-001 ~ TC-004（V1.0）、TC-005 ~ TC-007（V1.1）。

## 4. 分支策略（GitFlow 简化版）

| 分支 | 用途 | 合入方式 |
|---|---|---|
| `main` | 可交付基线，受保护分支，禁止直接 push | 仅接受 PR 合并 |
| `feature/login-auth-LOGIN-3` | V1.0 登录验证功能开发 | PR #1 → main（tag `v1.0`） |
| `fix/simulate-ac2-bug` | 缺陷复现道具分支（含"引入缺陷"提交） | **永不合并**，作为实验证据保留 |
| `fix/ac2-password-check-LOGIN-4` | 缺陷修复 + AC-2 回归用例 | PR #2 → main |
| `feature/anti-brute-force-LOGIN-6` | V1.1 防爆破变更 | PR #3 → main（tag `v1.1`） |

### main 零污染

`main` 的提交历史中不出现"引入缺陷"的提交：

```
* fix: 修复 AC-2 密码校验逻辑 #LOGIN-4 (#2)
* fix(auth): 修复密码校验逻辑 #LOGIN-4
* feat: 用户登录验证 #LOGIN-3 (#1)
* test(auth): 补充覆盖 AC-1~AC-4 的 JUnit5 单元测试 #LOGIN-3
* feat(auth): 实现基础登录验证逻辑 #LOGIN-3
* chore: 初始化 Maven 工程骨架与构建配置 #LOGIN-2
```

缺陷复现提交 `test: 模拟AC-2 校验失效场景` 仅存在于 `fix/simulate-ac2-bug` 分支。由于该分支相对 `main` 的净变更为零（改坏 + 改回互相抵消），修复通过 `fix/ac2-password-check-LOGIN-4` 分支单独承载，经 PR #2 合入主线——这正是"修复生效"而非"污染"。

## 5. 提交规范

```
<type>(<scope>): <subject> #<PingCode 工作项编号>
```

- `type`：`feat` / `fix` / `test` / `chore` / `docs`
- 编号必须是 PingCode 真实工作项编号（如 `#LOGIN-3`、`#LOGIN-4`），`#12` 这类不完整编号无效
- 追溯关系只在 `git commit` 那一刻通过 Commit Message 建立，事后不在缺陷单上手工关联代码

## 6. 构建与测试

```bash
mvn clean test        # 运行全部 8 个 JUnit 5 用例
mvn -Dtest=LoginServiceTest#testBruteForceLockout test   # 单用例
```

期望输出：

```
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 7. 版本

| 版本 | 内容 | Tag |
|---|---|---|
| V1.0 | 登录验证，AC-1 ~ AC-4 | `v1.0` |
| V1.1 | 防爆破限制（static Map 失败计数 + 锁定），AC-5 ~ AC-7 | `v1.1` |
