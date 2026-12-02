# jzone-admin — 启动模块

## 模块定位
唯一的可执行模块，聚合所有业务模块，包含 SpringBoot 启动类、多环境配置、日志配置。不包含任何业务逻辑代码。

## 实现功能
- `JZoneAdminApplication`：SpringBoot 启动入口，`scanBasePackages = "com.jzone"` 扫描所有子模块
- `application.yml`：完整的应用配置（数据库、Redis、Nacos、RocketMQ、MinIO、Sa-Token、Knife4j、XXL-Job）
- `logback-spring.xml`：多环境日志策略
  - `dev` Profile：控制台彩色输出，含 traceId
  - `prod/test` Profile：JSON 结构化输出（logstash-logback-encoder），供 ELK 采集

## 关键学习点
- **Maven Profile 与 Spring Profile 联动**：`@profiles.active@` 占位符在 Maven 构建时替换，实现打包时指定环境
- **Nacos 配置中心**：`bootstrap.yml` 中配置 Nacos 地址，应用启动时优先从 Nacos 拉取配置，本地 `application.yml` 作为默认值兜底
- **logback-spring.xml vs logback.xml**：前者支持 `<springProfile>` 标签，可按 Spring Profile 切换日志策略
- **为什么启动模块不写业务代码**：职责分离，业务代码在各自模块，启动模块只负责"组装"，便于后续拆分微服务

## 启动步骤
1. 执行 `docker compose up -d` 启动所有中间件
2. 等待 MySQL 健康检查通过后，数据库和表结构自动初始化（`sql/init.sql`）
3. 运行 `JZoneAdminApplication.main()`
4. 访问 `http://localhost:8080/doc.html` 查看 API 文档
5. 访问 `http://localhost:8080/druid` 查看数据库连接池监控（admin/jzone@druid）
