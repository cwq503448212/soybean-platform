# SoybeanAdmin 全栈后台管理平台

> 以开源前端模板 [soybean-admin](https://github.com/soybeanjs/soybean-admin) 为 UI 底座，配套自研 **Spring Boot + MySQL** 后端，把「登录 → 权限 → 菜单 → 动态路由」整条链路真正跑通的后台管理脚手架。

![首页](docs/images/02-home.png)

## 这个项目是干嘛的

`soybean-admin` 本身是优秀的中后台**前端模板**，页面齐全，但数据来自在线 Mock：登录不落库、增删改查不保存、菜单写死在前端。

本项目保留它的界面与交互，按前端既有的接口约定实现了一套真实后端，于是它从「演示模板」变成了能真正使用的系统：数据库里的账号才能登录，菜单与按钮权限由后端按角色下发，不同角色登录后看到的菜单不一样。

### 与 soybean-admin 的关系

- 前端目录 `soybean-admin/` 基于开源项目 **soybean-admin 2.3.1**（作者 SoybeanJS，MIT 协议）改造：路由切换为动态模式、接口地址指向本地后端、用户/角色等页面改为对接真实接口。
- 后端目录 `soybean-server/` 是本项目新增的 Spring Boot 服务，用于替代原模板的 Mock 数据。
- 前端版权归原作者所有，本项目仅用于学习与二次开发。

## 功能

| 模块 | 说明 |
| --- | --- |
| 登录认证 | 账号密码登录、Token 自动续期、登出 |
| 用户管理 | 分页查询、新增、编辑、单条/批量删除 |
| 角色管理 | 角色 CRUD、角色菜单授权、角色按钮授权、角色首页路由 |
| 菜单管理 | 菜单树 CRUD、按角色下发菜单与按钮，前端据此生成动态路由 |
| 部门管理 | 树形结构增删改，员工关联部门 |
| 字典管理 | 树形字典，支持性别、状态等下拉数据维护 |
| 员工管理 | 完整的员工档案 CRUD，可作为新业务模块的参考示例 |
| 门禁管理 | 门禁设备档案与出入记录 |
| 药品管理 | 药品分类（树形）与药品档案，编码、批准文号唯一校验 |
| 通用能力 | 按钮级权限 `v-auth`、中英文切换、多标签页、统一响应与全局异常 |

## 界面预览

| 登录 | 药品档案 |
| --- | --- |
| ![登录](docs/images/01-login.png) | ![药品档案](docs/images/04-drug-list.png) |

| 药品分类 | 员工管理 |
| --- | --- |
| ![药品分类](docs/images/05-drug-category.png) | ![员工管理](docs/images/06-employee.png) |

## 技术栈

- **前端**：Vue 3、Vite、TypeScript、Pinia、Vue Router、Naive UI、UnoCSS、vue-i18n、pnpm monorepo
- **后端**：Java 13、Spring Boot 2.3.1、Spring MVC、Spring Data JPA、Hibernate、Maven
- **数据库**：MySQL 8（启动自动建库建表）
- **认证**：无状态 Token（HMAC-SHA256 签名），不依赖 Redis

## 快速开始

### 环境要求

| 依赖 | 版本 |
| --- | --- |
| JDK | 13 |
| Maven | 3.3+ |
| Node.js | >= 20.19.0 |
| pnpm | >= 10.5.0 |
| MySQL | 8.x（本地 3306） |

数据库无需手动创建，后端会自动建库建表；账号密码在 `soybean-server/src/main/resources/application.yml` 中修改。

### 一键启动（Windows）

```bat
docs\start.bat
```

脚本会检查环境、按需打包后端，然后分别启动后端（8080）与前端（9527）。

### 手动启动

```bash
# 后端
cd soybean-server
mvn -o -DskipTests package
java -jar target/soybean-server-1.0.0.jar

# 前端
cd soybean-admin
pnpm install
pnpm dev
```

打开 **http://localhost:9527** 即可访问。

### 默认账号

密码统一为 `123456`：

| 用户名 | 角色 | 可见范围 |
| --- | --- | --- |
| Soybean | 超级管理员 | 全部菜单与按钮 |
| Admin | 管理员 | 用户、菜单、字典、员工、门禁、药品等 |
| User | 普通用户 | 公共页面 |

## 目录结构

```text
soybean-workspace/
├── soybean-admin/     # 前端（基于 soybean-admin 2.3.1）
├── soybean-server/    # 后端 Spring Boot 服务
├── docs/              # 启动脚本、截图、说明文档
└── README.md
```

## License

[MIT](LICENSE)。前端部分基于 soybean-admin（MIT），版权归原作者 SoybeanJS 所有。
