# 职径 · 就业指导系统（后端）

基于 Spring Boot 3 + MyBatis-Plus + MySQL + JWT 的就业指导平台后端，为前端仓库 `career-frontend` 提供 REST 接口。

## 技术栈

| 依赖 | 版本 |
| --- | --- |
| Java | 17 |
| Spring Boot | 3.2.12 |
| MyBatis-Plus | 3.5.7 |
| MySQL | 8.x |
| JWT（jjwt） | 0.12.6 |
| 密码加密 | spring-security-crypto（BCrypt） |

## 本地运行

环境要求：JDK 17、Maven、MySQL 8，已创建 `career_guide` 库并导入数据。

```bash
# 方式一：直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/career-guide-backend-0.0.1-SNAPSHOT.jar
```

服务默认监听 `http://localhost:8080`。

## 配置说明（`src/main/resources/application.yml`）

| 配置 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | `8080` | 服务端口 |
| `spring.datasource.*` | `localhost:3306/career_guide`，`root / 123456` | 按实际环境修改 |
| `jwt.secret` | 示例密钥 | HS256 要求 ≥ 32 字节，部署前务必更换 |
| `jwt.expire-days` | `7` | 登录令牌有效期（天） |
| `mybatis-plus.configuration.log-impl` | 控制台打印 SQL | 生产环境可去掉 |

## 鉴权机制

- 除 `/api/auth/login` 外，`/api/**` 均需携带请求头 `Authorization: Bearer <token>`。
- `AuthInterceptor` 校验 JWT，并将登录人写入 `UserContext`，请求结束后清理。
- `/api/admin/**` 仅允许 `ADMIN` 角色访问；Service 层再用 `AdminGuard.require()` 兜底。
- 密码以 BCrypt 存储；登录用户名大小写不敏感（`LOWER(username)` 匹配）。

## 响应结构

所有接口统一返回 `Result<T>`：

```json
{ "code": 200, "message": "ok", "data": {} }
```

`code = 200` 为成功，其余为业务错误码（400 / 401 / 403 等），由 `GlobalExceptionHandler` 统一处理。
分页数据使用 `PageResult<T>` 包装。

## 接口模块

| 前缀 | 说明 |
| --- | --- |
| `/api/auth` | 登录 |
| `/api/users` | 当前用户信息、专业偏好、修改用户名 / 密码 |
| `/api/majors` `/api/occupations` `/api/skills` | 学生端专业 / 职业 / 技能库及详情 |
| `/api/submissions` | 学生提交与「我的提交」 |
| `/api/admin/stats` | 管理端数据总览 |
| `/api/admin/submissions` | 提交审核（通过 / 驳回）与详情 |
| `/api/admin/logs` | 审核日志 |
| `/api/admin/majors` `/api/admin/occupations` `/api/admin/skills` | 专业 / 职业 / 技能维护 |
| `/api/admin/links` | 专业—职业、职业—技能关联关系及统计、孤儿数据补关联 |

## 测试账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123qwe |
| 学生 | lhs | 123123 |

## 目录结构

```
src/main/java/com/careerguide
├── common/       统一响应 Result、业务异常、JWT、登录上下文、状态常量
├── config/       Web 拦截器注册、MyBatis-Plus 分页、密码配置
├── controller/   学生端 / 管理端 REST 控制器
├── dto/          请求体与响应 VO
├── entity/       数据库实体
├── interceptor/  登录与角色拦截器
├── mapper/       MyBatis-Plus Mapper
├── service/      业务逻辑
└── util/         字符串、别名、校验等工具类
```
