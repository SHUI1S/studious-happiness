# AI 学习助手与错题分析系统

> JavaEE 期末大作业 — DM.39C
>
> **技术基线：JavaEE 8（`javax.*`）+ Spring 5.3 + SpringMVC + MyBatis + Tomcat 9 + JDK 8 + Maven + MySQL 8。本项目未使用 JakartaEE、未使用 `jakarta.*` 包、未使用 Tomcat 10+。**

## 实验报告（实验一 ~ 实验八）

> 完整实验报告与配对部署确认单位于仓库根目录 **[`reports/`](reports/)**，与源码目录平级，可直接打开查阅。

## 一、项目介绍

本项目是一个基于 **SSM + Vue** 前后端分离架构的 AI 学习助手与错题分析系统，面向学生用户，提供题库管理、错题记录、错题统计分析和个性化学习报告等功能，帮助学生高效复习、查漏补缺。

### 核心功能模块

| 模块 | 功能说明 |
|------|----------|
| 用户登录/注册 | 登录态写入 Session，支持注销；区分学生/管理员角色 |
| 题库管理 | 题目录入、分类查询、学科筛选、关键词搜索、详情查看、加入错题本、删除（删除前校验错题引用） |
| 错题本 | 从题库加入错题、填写错选答案与错误原因、按学科/掌握状态筛选、标记掌握、移除错题；同一题目不可重复加入 |
| 错题分析 | 错题概览统计、学科分布饼图、题型分布柱状图、薄弱知识点 TOP5 |
| 学习报告 | 自动生成个性化学习建议，指出薄弱学科和知识点 |

## 二、技术栈

### 后端
- **框架**：Spring + SpringMVC + MyBatis（SSM）
- **JDK**：1.8
- **构建工具**：Maven 3.8+
- **数据库**：MySQL 8.0
- **连接池**：Druid
- **JSON 处理**：Jackson
- **日志**：Logback
- **Servlet API**：`javax.servlet-api 4.0.1`（provided）

### 前端
- **框架**：Vue 2.x
- **UI 组件库**：Element UI 2.x
- **图表库**：ECharts 5.x
- **HTTP 请求**：Axios
- **路由**：Vue Router 3.x

## 三、目录结构

```
studious-happiness/
├── backend/                        # SSM 后端 Maven 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dm/
│       │   ├── controller/          # Controller 层
│       │   │   ├── UserController.java
│       │   │   ├── QuestionController.java
│       │   │   ├── WrongQuestionController.java
│       │   │   └── AnalysisController.java
│       │   ├── service/            # Service 层（含 impl 实现类）
│       │   ├── mapper/             # MyBatis Mapper 接口
│       │   ├── entity/             # 实体类
│       │   ├── dto/                 # 数据传输对象
│       │   └── interceptor/        # 登录拦截器
│       ├── resources/
│       │   ├── spring/              # Spring / SpringMVC 配置
│       │   ├── mybatis/             # MyBatis 映射文件
│       │   └── jdbc.properties      # 数据库连接配置
│       └── webapp/WEB-INF/web.xml
├── src/                            # Vue 前端源码
│   ├── views/                     # 页面组件（Login/Layout/QuestionBank/WrongBook/Analysis）
│   ├── router/                    # 路由配置（含登录守卫）
│   ├── App.vue
│   └── main.js
├── public/index.html
├── sql/init.sql                    # 数据库初始化脚本（建库建表 + 测试数据）
├── package.json / vue.config.js    # 前端依赖与开发代理配置
├── mock-server.js                  # 前端演示用 Mock 服务（联调时走后端，勿与后端同端口启动）
├── DEPLOY.md                       # 部署与复现说明
├── CHECKLIST.md                    # 交付检查清单
├── reports/                        # 实验一~八报告与配对部署确认单（Word）
└── README.md
```

## 四、环境要求

| 软件 | 版本要求 |
|------|----------|
| JDK | 1.8（不要用高版本编译本工程） |
| Maven | 3.8+ |
| Tomcat | 9.0.x（**不要用 Tomcat 10+**） |
| MySQL | 8.0 |
| Node.js | 14+ |

## 五、快速开始

完整、可复现的部署步骤见 [DEPLOY.md](./DEPLOY.md)。概要：

1. 执行 `sql/init.sql` 初始化数据库 `dm_study`；
2. 修改 `backend/src/main/resources/jdbc.properties` 中的本机数据库账号密码；
3. 后端打包：`cd backend && mvn clean package -DskipTests`，将 `target/dm-study.war` 部署到 Tomcat 9；
4. 前端：根目录执行 `npm install && npm run serve`，访问 `http://localhost:8080`。

## 六、测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| student | 123456 | 学生 |
| admin | 123456 | 管理员 |

## 七、API 接口说明

### 用户模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/login | POST | 登录，成功后写入 Session |
| /api/user/register | POST | 注册 |
| /api/user/logout | POST | 注销，销毁会话 |
| /api/user/info | GET | 获取当前登录用户信息 |

### 题目模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/question/list | GET | 查询题目列表 |
| /api/question/{id} | GET | 查询题目详情 |
| /api/question | POST | 新增题目 |
| /api/question/{id} | PUT | 更新题目 |
| /api/question/{id} | DELETE | 删除题目 |
| /api/question/subjects | GET | 获取所有学科 |

### 错题模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/wrong/list | GET | 查询当前用户错题列表 |
| /api/wrong/{id} | GET | 查询错题详情 |
| /api/wrong | POST | 添加错题（归属当前登录用户，不可重复加入） |
| /api/wrong/{id} | PUT | 更新错题（标记掌握） |
| /api/wrong/{id} | DELETE | 删除错题 |

### 分析模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/analysis/overview | GET | 错题概览统计 |
| /api/analysis/bySubject | GET | 按学科统计 |
| /api/analysis/byKnowledge | GET | 按知识点统计 |
| /api/analysis/byType | GET | 按题型统计 |
| /api/analysis/report | GET | 生成学习报告 |

> 除登录、注册外，其余接口均需登录态；错题与分析数据按当前登录用户隔离，不再接收前端传入的 `userId`。

## 八、系统功能演示

### 1. 登录页
- 支持登录/注册切换；渐变紫色背景，卡片式设计。

### 2. 题库管理
- 左侧菜单栏切换；支持按学科、题型、关键词搜索；弹窗查看详情、弹窗新增题目；题库行可"加入错题本"，填写错选答案与错误原因。

### 3. 错题本
- 按学科和掌握状态筛选；红色标注错误答案，绿色标注正确答案；一键标记已掌握；错题详情弹窗展示完整解析。

### 4. 错题分析
- 顶部四个数据卡片：总数、已掌握、未掌握、掌握率；ECharts 饼图（学科分布）、柱状图（题型分布）；薄弱知识点 TOP5；自动生成学习建议。

## 九、配对部署验证

### 9.1 我方独立部署搭档项目（已完成）

- 搭档仓库：https://github.com/yunling-starter/tax-sytem （简易税务管理 Web 系统，Spring Boot 2.7 + Thymeleaf + MyBatis + MySQL8）
- 部署环境：Windows + JDK 1.8.0_504 + Maven 3.9.9 + MySQL 8.0.28；搭档项目以可执行 jar 运行于本机 8082 端口
- 结果：从 `git clone` 开始独立构建，未改动对方业务源码；登录、工作台、纳税人档案、申报管理页面实测通过，走查截图与部署步骤见实验六报告。

### 9.2 搭档独立部署本项目（已确认，环境版本与实拍截图待补）

> 搭档：柏丁龙（24110741097），已在其环境独立部署本仓库并确认运行成功；其操作系统 + JDK + Tomcat9 + MySQL 版本与实拍截图待补回后登记。

## 十、实验报告

实验一至实验八报告（Word）存放于根目录 `reports/`：

| 实验 | 文档 |
| --- | --- |
| 实验一 | `reports/实验一 JavaEE8开发环境与Servlet基础.docx` |
| 实验二 | `reports/实验二 JSP-Servlet-MVC与JDBC-CRUD.docx` |
| 实验三 | `reports/实验三 会话过滤器JSTL与分层重构.docx` |
| 实验四 | `reports/实验四 AI辅助编程入门与正式选题.docx` |
| 实验五 | `reports/实验五 核心业务闭环与首次部署.docx` |
| 实验六 | `reports/实验六 配对编程与搭档项目部署.docx` |
| 实验七 | `reports/实验七 双向部署确认与部署加固.docx` |
| 实验八 | `reports/实验八 GitHub最终提交与课程总结.docx` |
| 配套表单 | `reports/搭档部署本项目确认单.docx` |
