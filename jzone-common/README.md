# jzone-common — 通用基础层

## 模块定位
最底层模块，不依赖任何其他内部模块。提供整个系统共用的基础类型和工具，所有模块均可引用。

## 实现功能
- **统一响应体** `ResultBean<T>`：封装 code/msg/data，支持链式构建
- **响应状态码** `ResultCode`：枚举定义 200/400/401/403/500 等标准码
- **分页对象** `PageDTO` / `PageResult`：统一分页请求（`pageIndex`/`pageSize`/`orderBy`/`orderType`）和响应格式（`records`/`total`/`pageIndex`/`pageSize`/`pages`）
- **基础 PO** `BasePO`：包含 id、createBy、createTime、updateBy、updateTime 审计字段，主键自增（`IdType.AUTO`），MyBatis-Plus 自动填充
- **业务异常** `BusinessException`：携带 code 的运行时异常，由全局异常处理器统一捕获
- **通用枚举** `StatusEnum`：启用/禁用状态
- **缓存常量** `CacheKeyConstants`：统一按 `jzone:{模块}:{业务}:{标识}` 管理缓存 Key 前缀，防止 Key 冲突
- **MQ 常量** `MqConstants`：统一管理 RocketMQ Topic/Tag
- **TraceId 工具** `TraceUtils`：基于 ThreadLocal 的链路追踪 ID 管理

## 关键学习点
- 与 JZone-Fast 对齐的物理删除策略（删除前做关联校验，不引入通用 `deleted` 字段）
- `@TableField(fill = FieldFill.INSERT)` 配合 `MetaObjectHandler` 实现审计字段自动填充
- 为什么用枚举定义状态码而不是魔法数字：可读性、可维护性、IDE 跳转
