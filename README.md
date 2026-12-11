# JZone-Boot

<p align="center">
  <strong>全功能企业级多模块后台管理系统脚手架 / Enterprise Multi-Module Admin Scaffold</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-17+-orange.svg" alt="JDK 17+" />
  <img src="https://img.shields.io/badge/SpringBoot-3.2.5-brightgreen.svg" alt="SpringBoot 3.2.5" />
  <img src="https://img.shields.io/badge/MyBatis--Plus-3.5.7-blue.svg" alt="MyBatis-Plus 3.5.7" />
  <img src="https://img.shields.io/badge/Sa--Token-1.38.0-red.svg" alt="Sa-Token 1.38.0" />
  <img src="https://img.shields.io/badge/Vue-3.4+-green.svg" alt="Vue 3" />
  <img src="https://img.shields.io/badge/Element--Plus-2.7+-blue.svg" alt="Element Plus" />
  <img src="https://img.shields.io/badge/Vite-5.4+-purple.svg" alt="Vite 5" />
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License MIT" />
</p>

---

## 1. 项目简介

**JZone-Boot** 是一套面向企业级开发与技术学习的全功能后台管理系统脚手架。

项目采用 **Maven 多模块解耦架构**，完整集成了多级缓存（Caffeine + Redis/Redisson）、Nacos 动态配置、RocketMQ 异步解耦、MinIO 对象存储、EasyExcel 流式导出、XXL-Job 分布式任务调度、Knife4j API 文档与 Druid 监控，并提供可视化的**中间件体验面板**，帮助开发者快速落地企业级项目或系统学习主流后端中间件实践。

---

## 2. 模块架构

```mermaid
flowchart LR
    common["jzone-common<br/>公共基类 / 异常 / 分页 / 常量 / 注解"]
    framework["jzone-framework<br/>多级缓存 / 安全 / AOP / 文件 / Excel"]
    system["jzone-system<br/>用户 / 角色 / 菜单 / 字典 / 操作日志"]
    demo["jzone-module-demo<br/>商品示例 / 中间件体验面板"]
    admin["jzone-admin<br/>聚合启动模块 / 配置文件"]

    common --> framework
    framework --> system
    system --> demo
    demo --> admin
```

- **严格单向依赖**：`jzone-common` → `jzone-framework` → `jzone-system` → `jzone-module-xxx` → `jzone-admin`，杜绝循环依赖。
- **可插拔业务模块**：通过 Maven Profile 控制业务模块是否参与构建，方便按项目需求裁剪。

---

## 3. 核心特性

- **统一安全与 RBAC 权限体系**：基于 **Sa-Token**，支持滑块拼图验证码、密码连续失败锁定、动态菜单路由与前端按钮级权限控制。
- **L1 + L2 多级缓存**：使用Caffeine + Redisson，采用 Cache Aside 模式，加速字典与权限热点查询，并在变更时精准失效缓存。
- **Nacos 动态配置中心**：支持从 Nacos 动态加载与实时刷新配置（含 `@RefreshScope` 动态重建 `MinioClient`），并保留本地 `application.yml` 兜底默认值与 `${ENV:default}` 环境变量注入。
- **RocketMQ 异步操作日志**：提供 `@OperLog` 注解与 `OperLogAspect` AOP 切面，自动脱敏敏感字段并异步发送至 RocketMQ，由 `OperLogConsumer` 消费落库 `jz_sys_oper_log`。
- **EasyExcel 大数据流式导出**：封装分批查询 + 流式写入工具。
- **可视化中间件体验面板**：内置 Nacos、RocketMQ Dashboard、MinIO Console、Druid、XXL-Job、Knife4j 入口与实时在线状态探测，支持页面直接体验 RocketMQ 收发、MinIO 上传与多级缓存读写。

---

## 4. 界面预览

| 登录页 | 首页工作台 |
| :---: | :---: |
| ![登录页](docs/images/login.png) | ![首页工作台](docs/images/dashboard.png) |

| 用户管理 | 菜单管理 |
| :---: | :---: |
| ![用户管理](docs/images/system-user.png) | ![菜单管理](docs/images/system-menu.png) |

| 商品管理（EasyExcel 示例） | 中间件体验面板 |
| :---: | :---: |
| ![商品管理](docs/images/demo-product.png) | ![中间件体验面板](docs/images/middleware.png) |

---

## 5. 技术栈

### 后端技术栈

| 组件                                         | 版本           | 用途                                         |
|:-------------------------------------------- |:-------------- |:-------------------------------------------- |
| **JDK / Spring Boot**                        | 17+ / 3.2.5    | 核心运行时与 Web 框架                        |
| **MyBatis-Plus / Druid**                     | 3.5.7 / 1.2.23 | ORM 增强与数据库连接池监控                   |
| **Sa-Token**                                 | 1.38.0         | 认证鉴权与权限注解                           |
| **Caffeine + Redisson**                      | 3.1.8 / 3.32.0 | L1 本地 + L2 分布式多级缓存                  |
| **Nacos Config**                             | 2023.0.1.0     | 动态配置管理（仅作配置中心）                 |
| **RocketMQ**                                 | 2.3.0          | 异步解耦与操作日志消费                       |
| **MinIO**                                    | 8.5.11         | 对象存储服务封装                             |
| **XXL-Job**                                  | 2.4.1          | 分布式任务调度                               |
| **MapStruct / Hutool / EasyExcel / Knife4j** | -              | 对象转换、工具集、流式 Excel、OpenAPI 3 文档 |

### 前端技术栈

- **Vue 3**（`<script setup>`）+ **Vite 5** + **Element Plus** + **Pinia** + **Vue Router 4** + **Axios** + **Sass**

---

## 6. 快速开始

### 6.1 环境要求

- **JDK**: 17+
- **Maven**: 3.8+
- **Node.js**: 18+
- **Docker / Docker Compose**: 用于一键启动中间件

### 6.2 启动基础中间件

```bash
docker compose up -d
```

> 说明：如在本地 Docker 中启动 RocketMQ Broker，请确保 `rocketmq/broker.conf` 中的 `brokerIP1` 指向当前宿主机可访问地址（如本机局域网 IP 或 `127.0.0.1`）。

### 6.3 初始化数据库

使用 `docker compose up -d` 首次启动 MySQL 时会自动执行系统初始化脚本与 Nacos 初始化脚本；若使用外部已有 MySQL，请手动创建数据库 `jzone-boot`（字符集 `utf8mb4`）并按需执行：

- 系统与示例表：[sql/init.sql](sql/init.sql)
- Nacos 配置库（自动创建 `nacos_config` 库）：[sql/nacos-mysql.sql](sql/nacos-mysql.sql)
- 如需使用 XXL-Job，另执行：[sql/xxl-job.sql](sql/xxl-job.sql)

### 6.4 启动后端

```bash
# 编译打包
mvn clean package -DskipTests

# 启动聚合模块（支持通过环境变量覆盖敏感配置）
java -jar jzone-admin/target/jzone-admin-1.0.0.jar
```

常用环境变量覆盖示例：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`SPRING_DATA_REDIS_PASSWORD`、`NACOS_SERVER_ADDR`、`MINIO_ENDPOINT`、`MINIO_ACCESS_KEY`、`MINIO_SECRET_KEY`。

### 6.5 启动前端

```bash
cd jzone-web
npm install
npm run dev
```

访问地址：`http://localhost:5173`

- 默认管理员账号：`admin` / `admin123`
- API 文档（Knife4j）：`http://localhost:8080/doc.html`
- Druid 监控：`http://localhost:8080/druid`（默认 `admin` / `jzone@druid`）

---

## 7. 相关项目

- **JZone-Boot** 是轻量级快速开发脚手架 **JZone-Fast** 的企业级多模块升级版；如果你只需要更轻量的单体脚手架，欢迎了解：[JZone-Fast](https://github.com/xuhowed/jzone-fast)

---

## 8. 开源协议

本项目基于 [MIT License](./LICENSE) 开源，可自由用于学习、个人及商业项目。
