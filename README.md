# 志愿服务平台

一个面向高校的志愿服务管理系统后端，支持志愿者注册登录、活动浏览与报名。
核心解决**高并发报名场景下的超卖与重复报名**问题。

## 技术栈

| 分类 | 技术 |
|---|---|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.4、Spring MVC、MyBatis-Plus 3.5 |
| 数据库 | MySQL 5.7 |
| 缓存 | Redis |
| 认证 | JWT |
| 构建 | Maven |

## 核心特性

### 1. 高并发报名：防超卖 + 防重复

报名接口采用三层防护：

- **数据库条件更新**：`UPDATE activity SET current_count = current_count + 1
  WHERE id = ? AND current_count < max_volunteers`，依靠 InnoDB 行锁保证
  “判断 + 扣减”的原子性
- **唯一索引兜底**：`UNIQUE (volunteer_id, activity_id)`，从数据库层杜绝重复报名
- **事务回滚**：扣减失败抛异常，已插入的报名记录自动撤销

**验证**：JUnit 并发测试，50 个线程同时抢 10 个名额，最终恰好 10 人成功，
数据库报名记录与 `current_count` 均为 10，零超卖。

### 2. 缓存设计

- 活动详情采用 **Cache Aside** 模式，1000 次请求仅 1 次穿透到数据库
- 单次查询耗时 **2.7ms → 0.5ms**
- 写操作后失效缓存，删除动作放在**事务提交之后**执行，避免“事务未提交先删缓存”的时序问题
- **缓存空值**防止穿透：查询不存在的数据时写入 `"NULL"` 标记，TTL 1 分钟
- 缓存异常不影响主流程，Redis 不可用时自动降级为直查数据库

### 3. 无状态认证

- 登录使用 BCrypt 校验密码，签发 JWT，密钥通过配置注入
- 拦截器统一校验 Token，解析出的用户 ID 存入 ThreadLocal
- 业务接口从 `UserContext` 获取当前用户，不信任客户端传入的身份参数
- 请求结束后清理 ThreadLocal，避免线程池复用导致的数据串号

### 4. 工程规范

- 统一响应结构 `Result<T>`，异常统一映射为对应 HTTP 状态码
- 全局异常处理 `@RestControllerAdvice`，区分业务异常与系统异常
- 分页封装 `PageVO<T>`，隐藏框架内部字段
- 列表接口返回 VO，隔离敏感字段（密码哈希、手机号）
- 请求参数校验，数据库密码外置，通过 profile + 环境变量管理

## 快速开始

### 环境要求

- JDK 17
- MySQL 5.7+
- Redis 6+
- Maven 3.6+

### 1. 初始化数据库

```bash
mysql -uroot -p -e "CREATE DATABASE volunteer_platform DEFAULT CHARSET utf8mb4"
mysql -uroot -p volunteer_platform < src/main/resources/db/schema.sql
```

### 2. 配置

复制配置模板，填入你的数据库密码：

```bash
cp src/main/resources/application-local.yaml.example src/main/resources/application-local.yaml
```

```yaml
spring:
  datasource:
    password: your_password
```

### 3. 启动

```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`。

## 接口示例

```bash
# 注册
curl -X POST http://localhost:8080/volunteer/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"123456","realName":"Alice"}'

# 登录
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"123456"}'
# => {"code":200,"data":{"token":"eyJhbGci..."}}

# 活动列表（公开）
curl "http://localhost:8080/activity/list?current=1&size=10"

# 活动详情（公开，走缓存）
curl "http://localhost:8080/activity/1"

# 报名（需登录）
curl -X POST "http://localhost:8080/activity/1/signup" \
  -H "Authorization: Bearer <token>"
```

## 项目结构

```text
src/main/java/com/example/volunteerplatform/
├── common/        # 统一返回、异常、JWT、拦截器、UserContext
├── config/        # MyBatis-Plus 分页插件、MVC 拦截器配置
├── controller/    # 接口层
├── service/       # 业务层
├── mapper/        # 数据访问层
├── entity/        # 数据库实体
├── dto/           # 请求参数
└── vo/            # 响应对象
```

## 待完善

- [ ] 取消报名（释放名额）
- [ ] 我的报名列表
- [ ] 服务时长结算
