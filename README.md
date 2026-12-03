# 志愿服务平台

一个面向高校的志愿服务管理系统后端，支持志愿者注册登录、活动发布与报名、
服务时长记录。核心解决**高并发报名场景下的超卖与重复报名**问题。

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
- 更新活动时**删除缓存**（而非更新），配合 TTL 保证最终一致
- **缓存空值**防止穿透：查询不存在的数据时写入 `"NULL"` 标记，TTL 1 分钟

### 3. 无状态认证

- 登录使用 BCrypt 校验密码，签发 JWT
- 拦截器统一校验 Token，解析出的用户 ID 存入 ThreadLocal
- 业务接口从 `UserContext` 获取当前用户，不信任客户端传入的身份参数
- 请求结束后清理 ThreadLocal，避免线程池复用导致的数据串号

### 4. 工程规范

- 统一响应结构 `Result<T>`
- 全局异常处理 `@RestControllerAdvice`，区分业务异常与系统异常
- 分页封装 `PageVO<T>`，隐藏框架内部字段
- 数据库密码外置，通过 profile + 环境变量管理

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
