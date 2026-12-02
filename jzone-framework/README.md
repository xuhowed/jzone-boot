# jzone-framework — 框架核心层

## 模块定位
中间件封装层，将 Redis、RocketMQ、MinIO、Sa-Token 等基础设施的配置和使用细节封装为业务友好的 Service/Config，业务模块只需注入使用，无需关心底层配置。

## 实现功能
- **多级缓存** `CacheService`：L1(Caffeine) + L2(Redis/Redisson)，Cache Aside 模式，`get/put/evict` 三个核心方法
- **MyBatis-Plus 配置** `MybatisPlusConfig`：分页插件、审计字段自动填充
- **Sa-Token 配置** `SaTokenConfig`：白名单路径、登录拦截器
- **Knife4j 配置** `Knife4jConfig`：OpenAPI 3 文档信息
- **MinIO 文件服务** `FileService`：上传、下载、预签名 URL、删除，统一封装
- **XXL-Job 配置** `XxlJobConfig`：分布式任务调度执行器注册
- **全局异常处理** `GlobalExceptionHandler`：统一捕获参数校验异常、业务异常、Sa-Token 异常
- **TraceId 过滤器** `TraceFilter`：请求入口生成 traceId，写入 MDC，响应头回传
- **EasyExcel 工具** `ExcelUtils`：简单导出和分批流式导出两种模式

## 关键学习点
- **多级缓存一致性**：写操作时同时失效 L1+L2（`evict` 方法），避免脏读
- **Cache Aside 模式**：先查缓存，未命中才查 DB，查完回填缓存，而不是写穿或写回
- **EasyExcel 防 OOM**：`exportWithBatch` 使用分批查询 + 流式写入，每批 1000~5000 条，不一次性加载全量数据
- **TraceId 链路追踪**：MDC 是 Logback 的线程上下文，配合 `logstash-logback-encoder` 自动输出到 JSON 日志字段
- **Sa-Token 白名单**：登录接口、文档接口、Druid 监控页必须加入白名单，否则无法访问
