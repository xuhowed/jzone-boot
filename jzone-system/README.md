# jzone-system — 系统基础业务层

## 模块定位
系统级业务模块，实现用户、角色、权限、字典、操作日志等所有后台管理系统必备的基础功能。是其他业务模块（jzone-module-xxx）的依赖基础。

## 实现功能

### 认证模块
- `AuthController` / `AuthService`：登录（BCrypt 密码校验 + Sa-Token 签发 Token）、注销
- `StpInterfaceImpl`：Sa-Token 权限加载器，从数据库查询当前用户的权限码列表

### 用户管理
- `SysUserController`：分页查询、详情、新增、编辑、删除、重置密码、分配角色
- `SysUserServiceImpl`：BCrypt 密码加密、用户名唯一校验、用户角色关系维护、编辑/分配后清除权限缓存
- `SysUserConvert`（MapStruct）：Entity ↔ VO/DTO 转换，屏蔽 password 字段

### 角色管理
- `SysRoleController`：分页查询、列表、详情、新增、编辑、删除、分配菜单
- `SysRoleServiceImpl`：角色权限字符串唯一校验、删除前校验用户绑定、维护角色菜单关系

### 菜单管理
- `SysMenuController`：菜单树查询、当前用户路由查询、新增、编辑、删除
- `SysMenuServiceImpl`：树形菜单构建、前端路由 VO 转换、删除前校验子菜单、菜单变更后清除权限/路由缓存

### 字典管理
- `SysDictController`：字典类型分页/新增/编辑/删除，字典数据列表/新增/编辑/删除，按类型查询启用字典数据、刷新缓存
- `SysDictServiceImpl`：字典类型唯一校验、删除前校验字典数据绑定、默认字典数据互斥、多级缓存（24h TTL）和变更后缓存失效
- `SysDictTypeConvert` / `SysDictDataConvert`（MapStruct）：Entity ↔ VO/DTO 转换，Controller 不直接返回 Entity

### 操作日志
- `OperLogConsumer`：RocketMQ 消费者，异步接收并持久化操作日志，解耦主业务链路

### 数据层
- `SysUserMapper.xml`：关联查询用户权限码（跨 jz_sys_user_role、jz_sys_role_menu、jz_sys_role、jz_sys_menu 四表）
- `SysMenuMapper.xml`：按角色/用户查询菜单列表
- `SysUserRoleMapper` / `SysRoleMenuMapper`：维护 RBAC 关联表的批量插入、删除和 ID 查询

## 关键学习点
- **RBAC 权限模型**：用户 → 角色 → 菜单/权限码，三张关联表，`selectPermsByUserId` 是核心 SQL
- **MapStruct 对象转换**：`@Mapping(target = "password", ignore = true)` 防止密码字段泄露到 VO
- **异步操作日志**：Controller 层通过 RocketMQ 发消息，Consumer 异步写库，主链路不阻塞
- **缓存与数据一致性**：用户编辑/删除后立即 `evict` 权限缓存，下次请求重新从 DB 加载
- **字典缓存模式**：运行时字典查询只返回启用数据并走 L1+L2 缓存；管理端查询全量数据，新增/编辑/删除后按字典类型清理缓存
- **BCrypt 密码**：不可逆哈希，每次加密结果不同，`BCrypt.checkpw` 验证，不能用 `equals`
