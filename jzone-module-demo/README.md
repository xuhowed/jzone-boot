# jzone-module-demo — 示例业务模块

## 模块定位
示例业务模块，用商品管理演示 jzone-boot 中业务模块的标准分层、参数校验、MapStruct 转换、MyBatis-Plus CRUD 和 EasyExcel 导入导出；用中间件体验页演示 RocketMQ、MinIO、Nacos、Druid、XXL-Job、Knife4j、Redis 多级缓存的常见入口和基础操作。

## 实现功能
- 商品分页查询、详情、新增、编辑、删除。
- 商品 Excel 导出，使用 EasyExcel 分批流式写入，避免一次性加载全量数据。
- 商品 Excel 导入，校验文件类型、必填字段、价格/库存格式和商品编号唯一性。
- 商品导入模板下载。
- 中间件控制台入口聚合，支持跳转 Nacos、RocketMQ Dashboard、MinIO Console、Druid、XXL-Job、Knife4j。
- RocketMQ 示例消息发送和消费者最近接收记录展示。
- MinIO 文件上传并返回 objectName 与预签名访问地址。
- Redis + Caffeine 多级缓存写入、读取和删除。

## 解决的需求
- 给初学者提供完整业务 CRUD 示例。
- 演示后台管理系统常见的 Excel 导入/导出工作流。
- 提供可视化中间件体验入口，在没有真实业务场景时也能理解中间件的作用和调用链路。
- 展示业务模块与系统模块解耦的 Maven 模块组织方式。

## 关键学习点
- Controller 只接收参数并返回 VO，不直接返回 Entity。
- DTO 使用 Validation 注解约束入参。
- Entity、DTO、VO 通过 MapStruct 转换。
- 简单 CRUD 使用 MyBatis-Plus，唯一性校验在 Service 层处理。
- 大数据导出使用分批查询 + EasyExcel 流式写入。
- RocketMQ 生产者发送消息，消费者异步接收并写入内存窗口供前端轮询展示。
- MinIO 通过统一 FileService 上传文件，业务层不直接暴露客户端细节。
- CacheService 按 L1 Caffeine → L2 Redis 的 Cache Aside 模式读写缓存。
