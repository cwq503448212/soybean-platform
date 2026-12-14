# SoybeanAdmin 全栈后台管理平台

> 以开源前端模板 [SoybeanAdmin](https://github.com/soybeanjs/soybean-admin) 为 UI 底座，配套自研 Spring Boot + MySQL 后端，把「登录 → 权限 → 菜单 → 动态路由」整条链路真正跑通的全栈后台管理脚手架。

## 这个项目是做什么的

`soybean-admin` 本身是一个高颜值的中后台**前端模板**，登录、用户管理、角色管理、菜单管理这些页面虽然都有，但数据来自 ApiFox 在线 Mock，无法保存、无法真实鉴权，只能看不能跑。

本项目做的事情是：**保留 soybean-admin 的前端界面与交互方式，按照前端已经定义好的接口路径和数据结构，实现一套真实的后端服务**。于是这个平台从「演示模板」变成了可以真正使用的后台系统：

- 用数据库里真实存在的账号登录，签发真实 token；
- 用户、角色、菜单的增删改查会真正落库；
- 菜单与按钮权限由后端按角色下发，前端据此生成动态路由和菜单；
- 不同角色登录后看到的菜单、能点的按钮不一样；
- 附带「员工管理」模块作为业务开发的参考示例。

### 与 soybean-admin 的关系（重要备注）

- 前端目录 `soybean-admin/` 来自 GitHub 开源项目 **soybean-admin**（作者 SoybeanJS，MIT 协议，版本 2.3.1），本仓库在其基础上做了少量改造：
  - 路由模式切换为动态路由（`VITE_AUTH_ROUTE_MODE=dynamic`），菜单完全由后端下发；
  - 测试环境接口地址指向本地后端（`.env.test` → `http://localhost:8080`）；
  - 用户管理、角色管理对接真实接口，补齐单条删除与批量删除。
- 后端目录 `soybean-server/` 是本项目**新增**的 Spring Boot 服务，用于替代原模板的 Mock 数据。
- 前端模板本身的版权归原作者所有，遵循 MIT 协议；本仓库仅做学习与二次开发用途。

## 技术栈

| 端 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite 8、TypeScript、Pinia、Vue Router、NaiveUI、UnoCSS、pnpm monorepo |
| 后端 | Java 13、Spring Boot 2.3.1、Spring MVC、Spring Data JPA、Hibernate、Maven |
| 数据库 | MySQL 8（自动建库建表） |
| 认证 | 无状态 Token（payload + HMAC-SHA256 签名），不依赖 Redis / JWT 库 |

## 目录结构

```text
soybean-workspace/
├── soybean-admin/                 # 前端（基于开源 soybean-admin 2.3.1 改造）
│   ├── src/service/api/           # 接口封装：auth.ts / route.ts / system-manage.ts
│   ├── src/store/modules/         # auth（登录态、用户信息）、route（动态路由与菜单）
│   ├── src/views/manage/          # 用户、角色、菜单管理页面
│   ├── src/views/employee/        # 员工管理示例页面
│   ├── .env                       # 通用配置（路由模式、响应码约定等）
│   ├── .env.test                  # 测试/开发环境后端地址
│   └── .env.prod                  # 生产环境后端地址
├── soybean-server/                # 后端 Spring Boot 服务
│   ├── src/main/java/com/soybean/server/
│   │   ├── controller/            # Auth / Route / User / Role / Menu / Employee
│   │   ├── service/               # 业务逻辑
│   │   ├── repository/            # JPA 数据访问
│   │   ├── entity/                # 用户、角色、菜单、按钮、员工等实体
│   │   ├── dto/                   # 请求 / 响应对象
│   │   ├── common/                # 统一响应、异常、Token、密码工具
│   │   └── config/                # 拦截器、CORS、数据初始化
│   └── src/main/resources/
│       ├── application.yml        # 端口、数据源、token 配置
│       └── menu-seed.json         # 菜单与按钮种子数据（82 条菜单、12 个按钮）
├── docs/
│   ├── start.bat                  # 一键启动后端 + 前端
│   ├── 默认账号密码.md            # 默认账号说明
│   └── 推送到GitHub.md            # 本机代理下推送到 GitHub 的步骤
└── README.md
```

## 功能清单

### 已实现（真实接口 + 数据库）

- **登录认证**：账号密码登录、获取用户信息、刷新 Token、Token 过期自动续期、登出清理。
- **用户管理**：分页查询（支持用户名 / 昵称 / 性别 / 手机号 / 邮箱 / 状态筛选）、新增、编辑、单条删除、批量删除；新增时密码可留空，默认 `123456`。
- **角色管理**：分页查询、角色下拉列表、新增、编辑、单条删除、批量删除；支持配置角色首页路由。
- **菜单管理**：菜单树查询、分页查询、新增、编辑、删除、批量删除、按钮管理（如 `user:add`、`user:edit`、`user:delete`）。
- **角色授权**：角色-菜单授权、角色-按钮授权，前端「菜单权限」「按钮权限」弹窗已对接。
- **动态路由**：常量路由、当前用户路由、路由是否存在三个接口；前端按后端返回的 `routes` 与 `home` 动态挂载路由并生成侧边菜单。
- **按钮权限**：`/auth/getUserInfo` 返回当前用户的 `roles` 与 `buttons`，配合前端 `v-auth` 控制按钮显示。
- **员工管理（示例模块）**：工号、姓名、性别、年龄、身份证、电话、邮箱、部门、岗位、入职日期、状态等字段的完整 CRUD，可作为新业务模块的参考。
- **统一响应与全局异常**：`{ code, msg, data }`，业务异常与参数异常统一处理。
- **启动初始化**：首次启动自动创建角色、演示账号、菜单与授权数据（幂等，重复启动不会重复插入）。

### 关于模板自带的其它页面

`plugin/`、`function/`、`pro-naive/`、`alova/`、`multi-menu/` 等页面是 soybean-admin 模板自带的前端演示页，目前仍按原样保留，不依赖本后端。本项目的重点是把**平台骨架**（认证、RBAC、菜单、路由）做成真实可用的。

## 快速开始

### 环境要求

| 依赖 | 版本要求 |
| --- | --- |
| JDK | 13（项目以 13 编译；`docs/start.bat` 中默认使用 `D:\soft\java13\bin\java.exe`） |
| Maven | 3.3+ |
| Node.js | >= 20.19.0 |
| pnpm | >= 10.5.0 |
| MySQL | 8.x，本地 `localhost:3306` |

### 1. 准备数据库

无需手动建库建表。后端 JDBC 连接串带有 `createDatabaseIfNotExist=true`，JPA 配置为 `ddl-auto: update`，启动时会自动创建 `soybean` 库和全部表。

默认连接配置见 [application.yml](soybean-server/src/main/resources/application.yml)：

```yaml
url: jdbc:mysql://localhost:3306/soybean?...&createDatabaseIfNotExist=true
username: root
password: 'r*=KY*#gCK>D:bA'
```

如果本机 MySQL 账号密码不同，改这里即可（注意密码含特殊字符时保留单引号）。

### 2. 启动后端

```bash
cd soybean-server
mvn -o -DskipTests package
java -jar target/soybean-server-1.0.0.jar
```

看到 `Started SoybeanServerApplication` 即启动成功，端口 **8080**。

> 改了后端 Java 代码后必须重新 `package` 才会生效；使用 `-DskipTests` 时不要误以为 jar 会自动更新。

### 3. 启动前端

```bash
cd soybean-admin
pnpm install
pnpm dev
```

浏览器访问 **http://localhost:9527**。

开发模式下前端请求走 Vite 代理：`/proxy-default` → `.env.test` 中配置的 `http://localhost:8080`。

### 4. 一键启动（Windows）

双击或在命令行执行：

```bat
docs\start.bat
```

脚本会依次检查 JDK、前端目录、pnpm，后端 jar 不存在时自动执行 Maven 打包，然后分别启动 8080（后端）和 9527（前端）两个窗口。

## 默认账号

服务启动时自动初始化以下账号，密码统一为 `123456`：

| 用户名 | 昵称 | 角色 | 可见范围 |
| --- | --- | --- | --- |
| Soybean | Soybean | 超级管理员（R_SUPER） | 全部菜单与按钮 |
| Super | 超级管理员 | 超级管理员（R_SUPER） | 全部菜单与按钮 |
| Admin | 管理员 | 管理员（R_ADMIN） | 用户管理、菜单管理、员工管理 |
| User | 普通用户 | 普通用户（R_USER） | 公共页面（首页、关于、多级菜单、插件示例等） |

更多说明见 [默认账号密码.md](docs/默认账号密码.md)。密码使用 SHA-256 + 随机盐存储（格式 `salt$hash`），数据库中不保存明文。

## 接口一览

所有接口统一返回：

```json
{ "code": "0000", "msg": "ok", "data": {} }
```

### 响应码约定

| code | 含义 | 前端行为 |
| --- | --- | --- |
| `0000` | 成功 | 正常处理 |
| `1001` | 业务异常 | 提示 `msg` |
| `1002` | 参数错误 | 提示 `msg` |
| `5000` | 服务器异常 | 提示 `msg` |
| `8888` | 未登录 / Token 无效 | 清除登录态，跳转登录页 |
| `9999` | Token 过期 | 自动刷新 Token 后重试请求 |

### 认证接口

| 方法 | 路径 | 说明 | 是否需要登录 |
| --- | --- | --- | --- |
| POST | `/auth/login` | 账号密码登录，返回 `token`、`refreshToken` | 否 |
| GET | `/auth/getUserInfo` | 当前用户 `userId`、`userName`、`roles`、`buttons` | 是 |
| POST | `/auth/refreshToken` | 使用刷新令牌换取新 Token | 否 |

### 动态路由接口

| 方法 | 路径 | 说明 | 是否需要登录 |
| --- | --- | --- | --- |
| GET | `/route/getConstantRoutes` | 常量路由（403/404/500/login 等） | 否 |
| GET | `/route/getUserRoutes` | 当前用户被授权的路由树与首页 | 是 |
| GET | `/route/isRouteExist` | 判断路由名称是否存在且启用 | 是 |

### 系统管理接口（`/systemManage`）

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 用户 | GET | `/getUserList` | 分页查询用户 |
| 用户 | POST | `/addUser` | 新增用户 |
| 用户 | PUT | `/updateUser/{id}` | 编辑用户 |
| 用户 | DELETE | `/deleteUser/{id}` | 删除用户 |
| 用户 | POST | `/batchDeleteUser` | 批量删除用户 |
| 角色 | GET | `/getRoleList` | 分页查询角色 |
| 角色 | GET | `/getAllRoles` | 获取全部启用角色 |
| 角色 | POST | `/addRole` | 新增角色 |
| 角色 | PUT | `/updateRole/{id}` | 编辑角色 |
| 角色 | DELETE | `/deleteRole/{id}` | 删除角色 |
| 角色 | POST | `/batchDeleteRole` | 批量删除角色 |
| 菜单 | GET | `/getMenuList/v2` | 分页查询菜单 |
| 菜单 | GET | `/getMenuTree` | 菜单树 |
| 菜单 | GET | `/getAllPages` | 全部页面路由名 |
| 菜单 | POST | `/addMenu` | 新增菜单 |
| 菜单 | PUT | `/updateMenu/{id}` | 编辑菜单 |
| 菜单 | DELETE | `/deleteMenu/{id}` | 删除菜单 |
| 菜单 | POST | `/batchDeleteMenu` | 批量删除菜单 |
| 授权 | GET | `/getRoleMenuAuth` | 查询角色菜单授权 |
| 授权 | POST | `/updateRoleMenuAuth` | 保存角色菜单授权 |
| 授权 | POST | `/updateRoleHome` | 设置角色首页路由 |
| 授权 | GET | `/getAllButtons` | 全部按钮（按菜单分组） |
| 授权 | GET | `/getRoleButtonAuth` | 查询角色按钮授权 |
| 授权 | POST | `/updateRoleButtonAuth` | 保存角色按钮授权 |
| 员工 | GET | `/getEmployeeList` | 分页查询员工（支持关键词、状态） |
| 员工 | POST | `/addEmployee` | 新增员工 |
| 员工 | PUT | `/updateEmployee/{id}` | 编辑员工 |
| 员工 | DELETE | `/deleteEmployee/{id}` | 删除员工 |
| 员工 | POST | `/batchDeleteEmployee` | 批量删除员工 |

## 认证与权限设计

### 无状态 Token

- Token 结构：`base64url(payload) + "." + base64url(HmacSHA256(payload))`，payload 为 `userId|userName|type|expireAt`。
- 访问令牌默认有效期 120 分钟，刷新令牌默认 7 天，可在 `application.yml` 的 `soybean.token` 下调整。
- 不依赖 Redis，服务重启后已签发的 Token 仍然有效。
- 登录拦截器 `AuthInterceptor` 校验 `Authorization: Bearer <token>`，放行 `/auth/login`、`/auth/refreshToken`、`/route/getConstantRoutes` 和 OPTIONS 预检请求。

### 菜单到路由的链路

1. 前端启动时请求 `/route/getConstantRoutes` 注册常量路由；
2. 登录成功后请求 `/auth/getUserInfo` 获取角色和按钮权限；
3. 前端请求 `/route/getUserRoutes`，后端按「用户角色 → 角色菜单授权 → 补全祖先菜单 → 组装路由树」返回 `{ routes, home }`；
4. 前端把路由动态挂载到 Vue Router，并据此生成侧边菜单；
5. 页面按钮通过 `v-auth` 与 `buttons` 列表比对，决定是否渲染。

### 初始化授权规则

`DataInitializer` 在每次启动时执行（幂等）：

- 创建角色：`R_SUPER`（超级管理员）、`R_ADMIN`（管理员）、`R_USER`（普通用户）；
- 创建账号：`Soybean`、`Super`、`Admin`、`User`，密码 `123456`；
- 从 `menu-seed.json` 导入菜单与按钮，已存在的按路由名称跳过；
- 授权表为空时初始化授权：
  - `R_SUPER`：全部菜单与按钮；
  - `R_ADMIN`：种子中声明 `R_ADMIN` 的菜单（系统管理 → 用户管理 / 菜单管理、员工管理）及其祖先；
  - `R_USER`：未限定角色的公共页面。
- 授权表已有数据时，仅对新增菜单按种子中声明的角色做增量授权。

## 配置说明

| 文件 | 作用 |
| --- | --- |
| `soybean-server/src/main/resources/application.yml` | 端口 8080、MySQL 连接、JPA、Token 密钥与有效期、日志级别 |
| `soybean-server/src/main/resources/menu-seed.json` | 菜单 / 按钮种子数据，82 条菜单（含 5 条常量路由）、12 个按钮 |
| `soybean-admin/.env` | 路由模式（dynamic）、成功码 / 登出码 / 过期码约定、存储前缀等 |
| `soybean-admin/.env.test` | 开发环境后端地址 `http://localhost:8080` |
| `soybean-admin/.env.prod` | 生产环境后端地址（默认仍是模板的 Mock 地址，部署时需改成自己的后端） |

## 常见问题

**Q：后端启动报 Lombok / 编译相关错误？**

项目使用 JDK 13，Lombok 固定为 `1.18.30`；`1.18.6` 不支持 JDK 13 的注解处理。请确认 Maven 使用的是 JDK 13。

**Q：修改了后端代码，重启后接口没变化？**

`mvn -o -DskipTests package` 在部分情况下不会重新打包，先删除旧的 `target/soybean-server-1.0.0.jar` 或重新执行打包命令，再启动。

**Q：前端启动报软链接 / 模块找不到？**

项目目录移动或重命名后，`node_modules` 里的 pnpm 软链接会失效。删除 `soybean-admin/node_modules` 后重新 `pnpm install`。

**Q：前端页面能打开但接口 404 / 跨域？**

确认后端已在 8080 启动，`.env.test` 中 `VITE_SERVICE_BASE_URL` 指向 `http://localhost:8080`，且开发模式启用了 Vite 代理（`VITE_HTTP_PROXY=Y`）。后端已开启全局 CORS，生产环境建议收敛允许的来源。

**Q：账号密码在哪里重置？**

初始化是幂等的：账号已存在时不会覆盖数据库密码。需要重置时删除 `sys_user` 中对应记录后重启后端，或在用户管理中直接编辑密码。

**Q：Token 密钥和数据库密码是明文配置？**

这是本地开发配置。部署到生产前请修改 `application.yml` 中的数据库账号密码与 `soybean.token.secret`，不要把真实密钥提交到公开仓库。

## 后续可以做的事

- 员工卡页面目前是占位页，可按员工管理模块的方式继续实现；
- 将模板自带的其它演示页面（插件、图表、表单等）逐步替换为真实数据；
- 用 JWT 标准库替换自定义 Token、接入 Redis 做登出黑名单；
- 补充单元测试与接口文档（如 SpringDoc / Swagger）；
- 抽取通用 CRUD 基类，降低新增业务模块的重复代码。

## 参考与文档

- 前端模板：[soybean-admin（GitHub）](https://github.com/soybeanjs/soybean-admin)
- 模板文档：[https://docs.soybeanjs.cn](https://docs.soybeanjs.cn)
- 默认账号：[docs/默认账号密码.md](docs/默认账号密码.md)
- 推送到 GitHub（含本机代理配置）：[docs/推送到GitHub.md](docs/推送到GitHub.md)

## License

本项目遵循 [MIT License](LICENSE)。前端部分基于 soybean-admin（MIT），版权归原作者 SoybeanJS 所有。
