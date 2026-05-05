# AI 智能云图库

一个基于 AI 的全栈智能云图库平台，支持图片上传管理、AI 扩图/文生图、以图搜图、颜色搜图、实时协作编辑以及空间分析等功能。

## 技术栈

### 前端 (`pickglow/`)

- **框架:** Vue 3 + TypeScript + Vite
- **状态管理:** Pinia
- **路由:** Vue Router 4
- **UI 组件库:** Ant Design Vue 4
- **图表:** ECharts 5 + vue-echarts
- **HTTP 客户端:** Axios
- **代码生成:** @umijs/openapi (自动生成 API 客户端)

### 后端 (`pickglowBackend/`)

- **语言:** Java 11
- **框架:** Spring Boot 2.7 + Spring MVC
- **ORM:** MyBatis Plus 3.5
- **数据库:** MySQL + Redis
- **认证:** Sa-Token (基于 Redis 的会话管理)
- **API 文档:** Knife4j (Swagger)
- **对象存储:** 腾讯云 COS
- **AI:** 阿里云 DashScope SDK
- **高性能队列:** Lmax Disruptor
- **实时通信:** WebSocket
- **本地缓存:** Caffeine
- **工具库:** Hutool、Lombok、Jsoup

## 功能特性

### 图片管理
- 本地上传 / URL 上传
- 图片编辑（名称、分类、标签等）
- 批量管理
- 自动生成缩略图
- 图片审核工作流（待审核 → 通过/拒绝）

### 空间系统
- 私有空间 / 团队空间
- 三级套餐：普通版 / 专业版 / 旗舰版
- 成员管理（查看者 / 编辑者 / 管理员）
- 细粒度 RBAC 权限控制

### AI 功能
- **AI 扩图:** 调用阿里云 DashScope API 实现图片外延扩展
- **文生图:** 基于文本描述自动生成图片
- **以图搜图:** 基于 Bing 的逆向图片搜索
- **颜色搜图:** 基于 RGB 欧几里得距离的颜色相似度搜索

### 实时协作
- WebSocket 连接实现多人实时查看同一图片
- 编辑锁机制（同一时间仅一人编辑）
- 基于 Disruptor 的高性能异步消息处理

### 空间分析
- 空间使用量分析
- 分类 / 标签 / 大小分布统计
- 用户上传行为分析
- 空间排名

### 用户系统
- 邮箱验证码注册
- 图形验证码登录
- 个人资料管理
- 头像上传

## 项目结构

```
├── pickglow/                # 前端项目 (Vue 3 + TypeScript)
│   ├── src/
│   │   ├── api/             # 自动生成的 API 客户端
│   │   ├── components/      # 公共组件
│   │   ├── constants/       # 枚举常量
│   │   ├── layouts/         # 布局组件
│   │   ├── pages/           # 页面组件
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # Pinia 状态管理
│   │   └── utils/           # 工具函数
│   └── package.json
├── pickglowBackend/         # 后端项目 (Spring Boot)
│   ├── src/main/java/com/pickglow/
│   │   ├── annotations/     # 自定义注解
│   │   ├── aop/             # AOP 拦截器
│   │   ├── api/             # 第三方 API 集成
│   │   ├── configuration/   # Spring 配置
│   │   ├── controller/      # REST 接口
│   │   ├── domain/          # 实体/DTO/VO
│   │   ├── enums/           # 枚举类
│   │   ├── manager/         # 业务管理器
│   │   ├── mapper/          # MyBatis 映射器
│   │   ├── service/         # 业务服务层
│   │   └── strategy/        # 策略模式实现
│   ├── src/main/resources/
│   │   ├── application.yaml # 应用配置
│   │   └── biz/             # 业务配置
│   └── sql/table.sql        # 数据库建表脚本
└── .gitignore
```

## 快速开始

### 环境要求

- Node.js >= 18
- Java 11
- MySQL 8.0
- Redis
- Maven 3.6+

### 后端启动

1. 创建数据库并导入表结构：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS pickglow;"
mysql -u root -p pickglow < pickglowBackend/sql/table.sql
```

2. 修改 `pickglowBackend/src/main/resources/application.yaml` 中的配置（数据库、Redis、COS、邮件等）。

3. 启动后端服务：

```bash
cd pickglowBackend
mvn spring-boot:run
```

服务运行在 `http://localhost:8088`，API 文档见 `http://localhost:8088/api/doc.html`。

### 前端启动

```bash
cd pickglow
npm install
npm run dev
```

开发服务器运行在 `http://localhost:5173`。

## 作者

- **cjcainiao**
- GitHub: [cjcainiao](https://github.com/cjcainiao)
