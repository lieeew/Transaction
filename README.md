# Transaction

基于 Spring Boot 的 **Spring 声明式事务传播行为** 演示项目，通过 HTTP 接口触发内外层事务组合，便于对照理解 `REQUIRED`、`REQUIRES_NEW`、`NESTED` 等传播级别在实际提交、回滚下的表现。

## 技术栈

- Java **17**
- Spring Boot **3.5.x**（Web）
- MyBatis Spring Boot Starter **3.0.x**
- MySQL（JDBC）
- Lombok

## 环境准备

1. 安装 **JDK 17**、**Maven**（也可仅用仓库自带的 Maven Wrapper）。
2. 安装并启动 **MySQL**，确保能创建/连接数据库 `transaction`（`src/main/resources/sql/transaction_demo.sql` 中含 `CREATE DATABASE IF NOT EXISTS` 与建表语句；应用启动时由 `spring.sql.init` 执行该脚本）。

## 配置

编辑 `src/main/resources/application.yml` 中的数据源，按本机环境修改：

- `spring.datasource.url`（默认指向 `jdbc:mysql://127.0.0.1:3306/transaction`）
- `spring.datasource.username`
- `spring.datasource.password`

请勿将生产环境密码提交到版本库；本地密码请自行保管。

## 运行

**Windows（PowerShell / CMD）：**

```bat
.\mvnw.cmd spring-boot:run
```

**macOS / Linux：**

```sh
./mvnw spring-boot:run
```

默认 Web 端口为 **8080**（未在项目中自定义 `server.port` 时）。

运行单元测试：

```sh
./mvnw test
```

## HTTP API

基础路径：`/api/tx`。除特别说明外，演示类接口均需查询参数 **`scene`**（场景标识，用于区分与查询 `tx_record` 数据）。

### 模式列表

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/tx/modes` | 返回所有演示模式及说明 |

### 统一入口（按枚举名调用）

| 方法 | 路径 | 参数 |
|------|------|------|
| GET | `/api/tx/demo` | `mode`：枚举名（见下表），可用 `REQUIRED_NO_OUTER` 或 `REQUIRED-NO-OUTER` 等形式，连字符 `-` 会规范为 `_` 后解析；`scene`：场景标识（自定义字符串，用于读写演示数据） |

`mode` 取值与 `TxDemoMode` 一致，例如：`REQUIRED_NO_OUTER`、`REQUIRED_WITH_OUTER`、`SUPPORTS_NO_OUTER`、`SUPPORTS_WITH_OUTER`、`MANDATORY_NO_OUTER`、`MANDATORY_WITH_OUTER`、`REQUIRES_NEW_COMMIT`、`REQUIRES_NEW_OUTER_ROLLBACK`、`NOT_SUPPORTED_WITH_OUTER`、`NEVER_WITH_OUTER`、`NESTED_OUTER_COMMIT`。

### 快捷路径（与上述模式一一对应）

均需 `scene`。

| 方法 | 路径 |
|------|------|
| GET | `/api/tx/required/no-outer` |
| GET | `/api/tx/required/with-outer` |
| GET | `/api/tx/supports/no-outer` |
| GET | `/api/tx/supports/with-outer` |
| GET | `/api/tx/mandatory/no-outer` |
| GET | `/api/tx/mandatory/with-outer` |
| GET | `/api/tx/requires-new/commit` |
| GET | `/api/tx/requires-new/outer-rollback` |
| GET | `/api/tx/not-supported/with-outer` |
| GET | `/api/tx/never/with-outer` |
| GET | `/api/tx/nested/outer-commit` |

### 数据查看与清理

| 方法 | 路径 | 参数 |
|------|------|------|
| GET | `/api/tx/records` | `scene`：查询该场景下的记录 |
| DELETE | `/api/tx/cleanup` | `scene`：清理该场景数据 |

## 许可证

本项目采用 [MIT License](LICENSE)。
