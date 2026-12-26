# login-mvp — 用户登录验证（软件过程综合项目实验）

基于 **PingCode + Git Flow + JUnit 5 + Maven** 的全流程工程化实践载体。业务代码被刻意压缩到「类 + 方法 + 返回值」的极简形态，全部精力用于需求追溯、分支协作与自动化测试这三条工程化主线。

## 1. 工程结构

```
login-mvp/
├── docs/design/
│   └── 接口契约.md                              # 接口契约与验收标准说明（与代码同版本管理）
├── pom.xml                                     # Maven 配置（JUnit 5 + surefire）
├── README.md
└── src/
    ├── main/java/com/demo/
    │   └── LoginService.java                   # 业务代码
    └── test/java/com/demo/
        └── LoginServiceTest.java               # JUnit 5 测试（5 个测试方法，覆盖 6 条用例）
```

## 2. 业务契约

| 项 | 说明 |
|---|---|
| 输入 | 用户名 `String` + 密码 `String` |
| 处理 | 非空校验 → 匹配预置合法凭证 |
| 输出 | 成功返回 `TOKEN-<时间戳>`；失败返回 `null` |
| 存储 | 类内常量（默认凭证，模拟数据库）；支持通过 `new LoginService(user, pass)` 注入自定义凭证（变更 LOGIN-7） |

预置合法凭证：`admin` / `password123`

详见 [`docs/design/接口契约.md`](docs/design/接口契约.md)。

## 3. 需求追溯矩阵

| 验收标准 | 场景 | 测试用例 | JUnit 方法 | 交付版本 |
|---|---|---|---|---|
| AC-1 | 正确用户名 + 正确密码 → 非空 Token | TC-001 | `testValidLogin` | V1.0 |
| AC-2 | 正确用户名 + 错误密码 → null | TC-002 | `testWrongPassword`、`testWrongPasswordRegression` | V1.0 / 缺陷 LOGIN-4 回归 |
| AC-3 | 用户名或密码为空 → null | TC-003 | `testEmptyInputs` | V1.0 |
| AC-4 | 用户名不存在 → null | TC-004 | `testUserNotFound` | V1.0 |

PingCode 工作项编号：

| 编号 | 类型 | 标题 |
|---|---|---|
| LOGIN-2 | User Story | 作为系统用户，我希望通过账号密码进行验证，以便获取访问凭证 |
| LOGIN-3 | Task | 实现 LoginService 核心登录验证逻辑 |
| LOGIN-4 | Bug | AC-2 场景下，错误密码仍返回 Token |

测试库 `LOGIN`：TC-001 ~ TC-004。

## 4. 分支策略（GitFlow 简化版）

| 分支 | 用途 | 合入方式 |
|---|---|---|
| `main` | 可交付基线，受保护分支，禁止直接 push | 仅接受 PR 合并 |
| `feature/login-auth-LOGIN-3` | 登录验证功能开发 | PR #1 → main（tag `v1.0`） |
| `fix/simulate-ac2-bug` | 缺陷复现道具分支（含「引入缺陷」提交） | **永不合并**，作为实验证据保留 |
| `fix/ac2-password-check-LOGIN-4` | 缺陷修复 + AC-2 回归用例 | PR #2 → main |

## 5. 构建与测试

```bash
mvn test
```

预期输出：`Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`，`BUILD SUCCESS`。

## 6. 覆盖率度量（JaCoCo）

`mvn test` 会在 `test` 阶段自动生成 JaCoCo 报告：

```
target/site/jacoco/index.html    # 浏览器打开即可查看
```

当前基线（`LoginService`）：指令覆盖 100%（41/41）、分支覆盖 100%（12/12）、行覆盖 100%（11/11）、方法覆盖 100%（3/3）。

