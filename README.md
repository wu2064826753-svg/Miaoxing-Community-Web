# 喵星研究所 · Miaoxing Community Web
### Full-Stack Cat Encyclopedia & Community Platform (Spring Boot 2.7 + MySQL 8 + Vanilla JS / Bootstrap 5)

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.14-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Auth](https://img.shields.io/badge/Auth-JWT%20%2B%20BCrypt-FF4D1C)](#二-技术架构与模块拆解--architecture)

> **项目简介 / Overview**  
> 一个完整的前后端分离全栈 Web 应用，提供 **猫咪品种百科、知识科普、社区发帖与评论互动、数据统计可视化、意见反馈、个人中心与本地收藏、以及基于 JWT + BCrypt 的用户认证体系**。

---

## 一、 核心功能模块 / Key Features

* **品种百科与详情（`breeds.html` / `breed-detail.html`）**：结构化展示多品种猫咪数据，支持分类筛选、关键词检索与详情页浏览。
* **知识科普（`knowledge.html` / `knowledge-detail.html`）**：涵盖新手指南、健康预防、绝育与睡眠等专题科普文章。
* **社区广场（`community.html`）**：支持用户注册登录后发帖、点赞、评论与动态刷新，完整对接后端 RESTful API。
* **数据统计（`statistics.html`）**：后端聚合接口（`/api/statistics/overview`）驱动的站点与品种数据统计展示。
* **个人中心与意见反馈（`profile.html` / `feedback.html`）**：用户资料管理、收藏列表（`localStorage` 持久化）与反馈提交。
* **安全认证（`login.html` / `register.html`）**：`Spring Security Crypto (BCrypt)` 密码加盐哈希 + `jjwt 0.11.5` HS256 JWT 无状态鉴权。

---

## 二、 技术架构与模块拆解 / Architecture

### 后端分层（32 个 Java 类 · `src/main/java/com/miaoxing/community/`）
```text
com.miaoxing.community/
├─ CommunityApplication.java     # Spring Boot 入口
├─ config/                       # SecurityConfig, WebConfig (CORS & 静态资源配置)
├─ controller/                   # 6 个 REST Controller: Breed, Comment, Feedback, Post, Statistics, User
├─ service/                      # 6 个 Service 业务逻辑层
├─ repository/                   # 5 个 Spring Data JPA Repository 接口
├─ model/                        # 5 个 JPA 实体 (Breed, Comment, Feedback, Post, User) + 4 个 DTO
├─ security/                     # JwtUtils (Token 签发与校验)
└─ exception/                    # GlobalExceptionHandler, ResourceNotFoundException
```

### 前端页面与资源（`src/main/resources/static/`）
* **11 个 HTML 页面** + **10 个模块化 CSS** + **8 个原生 ES6 JS 脚本**（Bootstrap 5.3.3 + Font Awesome 6.5.2），零构建依赖，通过 Fetch/AJAX 调用后端 `/api/*` 接口。

---

## 三、 本地运行指南 / Getting Started

### 环境要求
* **JDK 17**（推荐使用 Azul Zulu JDK 17；注意 Lombok `1.18.34` 需搭配 JDK 17）
* **Maven 3.6+**
* **MySQL 8.0+**

### 1. 创建数据库
```sql
CREATE DATABASE IF NOT EXISTS miaoxing_community
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;
```

### 2. 配置环境变量（或修改 `src/main/resources/application.yml`）
配置文件已做脱敏处理，默认读取以下环境变量：
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_secure_random_jwt_secret_at_least_32_characters"
```

### 3. 启动服务
```powershell
mvn spring-boot:run
```
启动成功后访问：
* 网站首页：`http://localhost:8080/index.html`
* 接口自检：`http://localhost:8080/api/breeds` · `http://localhost:8080/api/statistics/overview` · `http://localhost:8080/api/posts`

---

## 四、 说明与边界 / Notes

* 本仓库为网页设计与全栈开发课程综合项目，仅收录后端源码、配置模板与前端静态文件（已排除 `target/`、`logs/`、`.idea/`、`uploads/`、本地安装包及演示视频）。
* `static/images/` 下的展示配图仅用于课程项目本地演示与学习研究，不作任何商业用途。
