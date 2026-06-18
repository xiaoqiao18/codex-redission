# Redisson 分布式锁学习项目

这是一个 Spring Boot 3 + Redisson + MySQL 8 示例项目，用来学习和压测 Redis 单机模式下的常见 Redisson 分布式锁。

## 技术栈

- JDK 17+
- Spring Boot 3.3.x
- Redisson 3.39.x
- MySQL 8
- Redis 单机版
- Maven

## 本地依赖

默认连接：

| 依赖 | 地址 | 默认值 |
| --- | --- | --- |
| Redis | `127.0.0.1:6379` | database `0` |
| MySQL | `127.0.0.1:3306` | database `redisson_lock_demo` |
| MySQL 用户 | 环境变量 `MYSQL_USERNAME` | `root` |
| MySQL 密码 | 环境变量 `MYSQL_PASSWORD` | `123456` |
| 应用端口 | 环境变量 `SERVER_PORT` | `8080` |

可以通过环境变量修改：

```bash
SERVER_PORT=8081
MYSQL_HOST=127.0.0.1
MYSQL_PORT=3306
MYSQL_DATABASE=redisson_lock_demo
MYSQL_USERNAME=root
MYSQL_PASSWORD=123456
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_DATABASE=0
```

## MySQL 建表语句

项目内也提供了 [schema.sql](src/main/resources/schema.sql)。

```sql
CREATE DATABASE IF NOT EXISTS redisson_lock_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE redisson_lock_demo;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    stock INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_orders_user_id (user_id),
    CONSTRAINT fk_orders_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO users (id, username, balance, stock)
VALUES (1, 'demo-user', 10000.00, 1000)
ON DUPLICATE KEY UPDATE username = VALUES(username);
```

## 启动

```bash
mvn spring-boot:run
```

启动多个 Spring Boot 实例测试分布式锁：

```bash
SERVER_PORT=8080 mvn spring-boot:run
SERVER_PORT=8081 mvn spring-boot:run
SERVER_PORT=8082 mvn spring-boot:run
```

Windows PowerShell 示例：

```powershell
$env:SERVER_PORT=8081
mvn spring-boot:run
```

## 通用压测请求体

大部分锁订单接口都使用相同 JSON：

```json
{
  "userId": 1,
  "amount": 9.90,
  "quantity": 1,
  "waitSeconds": 5,
  "leaseSeconds": 10,
  "simulateMillis": 200
}
```

字段说明：

| 字段 | 说明 |
| --- | --- |
| `userId` | 操作的用户 ID，同一个 ID 会使用同一把业务锁 |
| `amount` | 创建订单金额 |
| `quantity` | 扣减库存数量 |
| `waitSeconds` | 尝试获取锁的最长等待时间 |
| `leaseSeconds` | 锁自动释放时间，避免应用异常导致死锁 |
| `simulateMillis` | 拿到锁后模拟业务耗时，方便 JMeter 观察并发等待 |

## 用户接口

### 创建用户

`POST /api/users`

```json
{
  "username": "test-user",
  "balance": 1000.00,
  "stock": 100
}
```

返回用户自增 ID。

### 查询用户

`GET /api/users/{id}`

## 订单接口

### 不加 Redisson 锁创建订单

`POST /api/orders`

```json
{
  "userId": 1,
  "orderNo": "MANUAL-001",
  "amount": 9.90
}
```

### 查询用户订单

`GET /api/orders/user/{userId}`

## Redisson 锁接口

### 可重入锁 RLock

`POST /api/locks/reentrant/order`

适合大多数“同一个资源同一时间只能一个线程修改”的场景。本项目用它保护同一用户的库存扣减和订单创建。

### 公平锁 RFairLock

`POST /api/locks/fair/order`

按请求排队顺序获取锁，适合更关注先来后到的场景。吞吐通常比普通锁低。

### 读写锁 RReadWriteLock

写锁创建订单：

`POST /api/locks/read-write/write/order`

读锁查询用户：

`POST /api/locks/read-write/read/user/{userId}?waitSeconds=5&leaseSeconds=10&simulateMillis=1000`

读锁可以并发读，写锁会和读锁、写锁互斥。可以用 JMeter 同时压读接口和写接口观察阻塞关系。

### 信号量 RSemaphore

初始化许可数量：

`POST /api/locks/semaphore/{userId}/init?permits=3`

创建订单：

`POST /api/locks/semaphore/order`

信号量允许同一资源同时通过固定数量的请求。比如 `permits=3` 时，同一用户最多 3 个线程同时进入数据库操作。

### 联锁 RMultiLock

`POST /api/locks/multi/order`

同时获取多把锁，本示例会同时获取用户锁和全局订单创建锁。适合一个业务操作必须同时锁住多个资源的场景。

### 闭锁 RCountDownLatch

初始化计数：

`POST /api/locks/latch/test-latch/init?count=3`

等待计数归零后创建订单：

`POST /api/locks/latch/test-latch/await-order`

计数减一：

`POST /api/locks/latch/test-latch/count-down`

JMeter 可以先并发请求 `await-order`，这些请求会等待；再调用 3 次 `count-down`，等待中的请求会继续执行业务并写入 MySQL。

## JMeter 建议

1. 先执行建表 SQL，并确认 `users` 表中有 `id=1` 的用户。
2. 添加 HTTP Request，方法选 `POST`。
3. Header 加 `Content-Type: application/json`。
4. Body 使用“通用压测请求体”。
5. 多个线程组可以分别打到 `localhost:8080`、`localhost:8081`、`localhost:8082`。
6. 观察 `users.stock` 是否按请求数量正确扣减，`orders` 是否成功生成。

## 项目结构

```text
src/main/java/com/example/redissonlockdemo
├── config/RedissonConfig.java
├── controller/
├── dto/
├── exception/
├── repository/
└── service/
    ├── OrderService.java
    ├── UserService.java
    └── lock/
        ├── ReentrantLockService.java
        ├── FairLockService.java
        ├── ReadWriteLockService.java
        ├── SemaphoreLockService.java
        ├── MultiLockService.java
        └── CountDownLatchService.java
```

## 注意点

- 本项目连接的是 Redis 单机版，不演示 Redis Cluster 或 Sentinel。
- Redisson 的 `leaseSeconds` 会触发自动释放；如果业务执行时间超过 lease 时间，锁可能提前释放。压测时可以故意把 `simulateMillis` 调大观察这个问题。
- MySQL 更新语句里也带了 `stock >= quantity` 条件，这是数据库层面的最后保护，方便你对比“只靠数据库”和“Redis 分布式锁 + 数据库条件更新”的行为。
