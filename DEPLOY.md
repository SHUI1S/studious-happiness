# DEPLOY.md — 部署与复现说明

> 项目：AI 学习助手与错题分析系统（dm-study）
> 技术基线：**JavaEE 8（`javax.*`）+ Spring 5.3 + SpringMVC + MyBatis + Tomcat 9 + JDK 8 + Maven 3.8+ + MySQL 8**；前端 Vue 2 + Element UI + ECharts + Axios。
> 本文件目标：让一个没有参与开发的人，照着步骤从零把项目跑起来。
> 说明：后端 WAR 已在 JDK 1.8.0_504 + Maven 3.9.9 下 `mvn clean package` 构建通过；下方启动、数据库、前端步骤需执行人在本机实际验证并截图留存。

## 一、环境前提

| 软件 | 版本要求 | 本机已验证版本（参考） |
| --- | --- | --- |
| JDK | 8（推荐 1.8.x），不使用高版本编译 | 1.8.0_504 |
| Maven | 3.8+ | 3.9.9 |
| Tomcat | 9.0.x（**不要用 Tomcat 10+**） | 9.0.118 / 9.0.123 |
| MySQL | 8.0.x | 8.0.28（绿色版，datadir `E:\mysql\data`） |
| Node.js | 14+（前端构建） | — |
| 浏览器 | Chrome / Edge 现代版本 | — |

> 红线：项目使用 `javax.servlet.*`，**不得**改用 Tomcat 10、`jakarta.*` 包或 SpringBoot 3。

## 二、目录与端口约定

```
studious-happiness/
├── backend/                 # SSM 后端 Maven 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dm/     # controller / service / mapper / entity / dto / interceptor / exception / util
│       ├── resources/       # spring 配置、mybatis 映射、jdbc.properties
│       └── webapp/WEB-INF/web.xml
├── src/                     # Vue 前端源码（views / router / main.js）
├── public/index.html
├── sql/init.sql             # 数据库初始化脚本（建库建表 + 测试数据）
├── package.json / vue.config.js
└── DEPLOY.md
```

| 项 | 默认值 | 说明 |
| --- | --- | --- |
| 后端 Tomcat 端口 | 8081 | 与前端 `vue.config.js` 代理 target 保持一致 |
| 后端上下文路径 | `/dm-study` | WAR 包名 `dm-study.war`，接口前缀 `/dm-study/api` |
| 前端开发端口 | 8080 | `npm run serve` |
| 数据库名 | `dm_study` | 见 `sql/init.sql` |
| 数据库账号 | `root` / `root` | 见 `backend/src/main/resources/jdbc.properties`，部署时按本机修改 |

## 三、第一步：初始化数据库

1. 启动 MySQL 8，确认 `localhost:3306` 可连接。
2. 执行初始化脚本（二选一）：

```bash
# 方式 A：命令行
mysql -u root -p < sql/init.sql

# 方式 B：客户端（Navicat / DBeaver / MySQL Workbench）
# 打开 sql/init.sql，整份执行
```

3. 校验：应生成数据库 `dm_study`，三张表 `user`、`question`、`wrong_question`，并写入 2 个用户、10 道题、5 条错题。脚本已关闭外键检查并按子表到父表顺序删表，可重复执行不会报外键约束错误。

默认测试账号（数据库中存储的是 SHA-256 加盐哈希，登录时仍输入下面的明文密码）：

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| student | 123456 | 学生 |
| admin | 123456 | 管理员 |

## 四、第二步：构建并部署后端

### 4.1 修改数据库连接

编辑 `backend/src/main/resources/jdbc.properties`，按本机实际填写：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/dm_study?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
jdbc.username=root
jdbc.password=你的本机MySQL密码
```

### 4.2 打包 WAR

在 `backend/` 目录下执行：

```bash
mvn clean package -DskipTests
```

构建成功后产物：`backend/target/dm-study.war`。

### 4.3 部署到 Tomcat 9

**方式 A：手动部署（推荐用于脱离 IDE 验证）**

1. 把 `dm-study.war` 复制到 Tomcat 的 `webapps/` 目录；
2. 启动 Tomcat：`bin/startup.bat`（Windows）或 `bin/startup.sh`（Linux）；
3. 等待 `webapps/dm-study` 自动解压；
4. 确认 Tomcat `conf/server.xml` 中连接器端口为 8081（或与前端代理一致的端口）。

**方式 B：IDE 部署**

在 IDEA / Eclipse 中配置 Tomcat 9 实例，以 exploded 方式部署 `backend` 工程，上下文路径 `/dm-study`。

### 4.4 后端验证

浏览器或 Postman 访问（上下文路径按实际）：

```
GET http://localhost:8081/dm-study/api/question/subjects
```

返回 JSON（学科列表）即说明后端 + 数据库连通正常。

## 五、第三步：启动前端

### 5.1 开发模式（联调推荐）

在仓库根目录执行：

```bash
npm install
npm run serve
```

访问 `http://localhost:8080`，登录页出现即前端启动成功。前端通过 `vue.config.js` 把 `/api` 代理到后端 `http://localhost:8081/dm-study`（已带后端上下文路径）。

> 注意：仓库根目录的 `mock-server.js` 是早期纯前端演示用的 Node 假后端，占用 8081 端口。联调 SSM 后端时**不要同时启动它**，以免端口冲突；正式交付以后端工程为准。

### 5.3 本机浏览器走查记录（2026-12-02）

前端经代理 `http://localhost:8080` 登录 `student / 123456` 后，依次走通：题库管理（10 道题，学生视角无添加/删除按钮）、错题本（5 条错题及掌握状态）、错题分析（总数/已掌握/未掌握/掌握率卡片、学科与题型分布图、薄弱知识点 TOP5、学习建议）。截图见 `docs/screenshots/`：`01-login.png`、`02-question-bank.png`、`03-wrong-book.png`、`04-analysis.png`。

> 会话保持说明：后端会话 Cookie 路径已设为 `/`，前端代理对 Cookie 做了 `cookiePathRewrite`，`cookieDomainRewrite` 置空改为 host-only Cookie（避免按 localhost 写 Domain 导致局域网 IP 访问时被浏览器丢弃），axios 开启 `withCredentials`，避免代理场景下 JSESSIONID 不回传导致登录后接口 401。devServer 监听 `0.0.0.0`，允许同一局域网内其他设备通过本机 IP 访问。

### 5.2 生产构建（可选）

```bash
npm run build
```

产物在 `dist/`，可由 Tomcat / Nginx 托管静态文件，接口仍指向后端地址。

## 六、完整功能验证清单

1. 用 `student / 123456` 登录，进入题库管理页；
2. 题库列表可按学科、题型、关键词筛选；
3. 新增一道题目，列表刷新后可见；
4. 在题库选择题目"加入错题本"，填写错选答案与错误原因；进入错题本可查看错题、按学科/掌握状态筛选、标记掌握；
5. 进入错题分析，概览卡片、学科饼图、题型柱状图、薄弱知识点 TOP5 与学习建议正常展示；
6. 数据库客户端中可查到新增的题目/错题记录。

### 本机实测记录（2026-12-02）

环境：JDK 1.8.0_504 + Maven 3.9.9 + Tomcat 9.0.118（端口 8081）+ MySQL 8.0.28，后端上下文 `/dm-study`。

已通过的接口实测：

| 用例 | 请求 | 结果 |
| --- | --- | --- |
| 未登录访问受保护接口 | `GET /dm-study/api/question/subjects` | HTTP `401`，返回 `code=401`，提示先登录 |
| 学生登录 | `POST /user/login`（student/123456） | `code=200`，返回用户（role=1，密码不回传） |
| 学科列表 | `GET /question/subjects` | 返回 5 个学科 |
| 错题列表 | `GET /wrong/list` | 返回当前用户 5 条错题及关联题目 |
| 分析概览 | `GET /analysis/overview` | total=5, mastered=2, notMastered=3, masterRate=40.0 |
| 按学科/题型统计 | `GET /analysis/bySubject`、`/analysis/byType` | 统计数量与占比正确 |
| 学生越权加题 | `POST /question`（role=1） | `code=500`，"无权限：仅管理员可维护题库" |
| 管理员加题 | admin 登录后 `POST /question` | `code=200`，添加成功（测试数据已清理） |
| 加入错题本 | `POST /wrong`（新题目，带错选答案与错因） | `code=200`，添加成功（测试记录已清理） |
| 错题重复加入 | `POST /wrong`（题目已存在） | "该题目已在错题本中，请勿重复添加" |
| 删除被引用题目 | `DELETE /question/1`（已被错题引用） | "该题目已被 1 条错题引用，不能删除"，未透出数据库异常 |
| 删除不存在题目 | `DELETE /question/999` | "题目不存在或已被删除" |
| 访问不存在错题 | `GET /wrong/999` | "错题记录不存在" |


> 实验五要求：除本机浏览器外，需用**另一台电脑或手机**访问同一地址（`http://<本机IP>:端口/...`），截图保留地址栏 URL 作为外部部署证据。

## 七、常见问题排查

| 现象 | 排查方向 | 处理 |
| --- | --- | --- |
| 前端接口 404 / 代理不通 | 后端 WAR 未解压、上下文路径与代理不一致 | 确认 `webapps/dm-study` 已解压；核对代理 target 与 context 路径 |
| 代理路径对不上 | `vue.config.js` 代理 target 未带 `/dm-study` | 当前代理已配置 `http://localhost:8081/dm-study`；若 WAR 改名 `ROOT.war` 部署到根路径，则去掉 target 中的 `/dm-study` |
| 数据库连接失败 | 账号密码、端口、库名、驱动 | 核对 `jdbc.properties`；确认 MySQL 已启动、`dm_study` 已建库 |
| 端口被占用 | 8080 / 8081 / 3306 冲突 | 改 Tomcat 端口或前端端口，并同步修改代理配置 |
| 中文乱码 | 编码过滤器、JDBC URL、页面编码 | 已配置 `CharacterEncodingFilter` 与 UTF-8；确认 JDBC URL 带 `characterEncoding=utf8` |
| WAR 未自动解压 | Tomcat 部署策略 | 检查 Tomcat 日志；确认 war 完整复制到 `webapps` |
| 依赖下载失败 | 网络 / 仓库镜像 | 配置 Maven 国内镜像（阿里云）到 `settings.xml` |

## 八、部署工件清单（对应仓库实际路径）

| 工件 | 路径 |
| --- | --- |
| 后端 Maven 工程 | `backend/` |
| 后端构建配置 | `backend/pom.xml` |
| 数据库初始化脚本 | `sql/init.sql` |
| 前端工程 | `src/`、`public/`、`package.json`、`vue.config.js` |
| 本部署文档 | `DEPLOY.md` |

> 待补充（实验五/七要求）：`Dockerfile`、`docker-compose.yml`（如采用容器部署）；数据库密码等外置为环境变量或配置模板；健康检查页面或部署验证脚本。
