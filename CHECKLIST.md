# 实验八交付检查清单对照表

> 仓库：SHUI1S/studious-happiness　核查日期：2026-12-02
> 核查方式：源码静态审查 + 本机 `mvn clean package` 构建验证（JDK 1.8.0_504 / Maven 3.9.9）
> 最新状态：三轮加固后重新打包 **BUILD SUCCESS**，23 个源文件编译通过，产出 `target/dm-study.war`；本地与 `origin/main` 齐平，共 25 次提交

## 一、最终仓库检查清单（实验八要求）

| 序号 | 检查项 | 现状 | 结论 | 待办 |
| --- | --- | --- | --- | --- |
| 1 | README 含简介、技术栈（明确 JavaEE8 / `javax.*` / Tomcat9 / MySQL）、核心功能、本地启动方式、部署入口链接 DEPLOY.md | 已补基线声明、DEPLOY.md 链接，目录按真实结构改写 | ✅ 已修正 | — |
| 2 | DEPLOY.md 可从零复现，经搭档/教师至少一次独立验证 | 文档初稿已就位，尚未经第二人独立部署 | ⚠️ 待验证 | 实验六由搭档照文档独立部署，留存证据 |
| 3 | 源码分层完整，无"只在报告里、仓库里没有"的文件 | controller / service / impl / mapper / entity / dto / interceptor / exception / util 齐全，编译通过 | ✅ 符合 | — |
| 4 | 数据库初始化脚本 | 已删除根目录重复 `init.sql`，仅保留 `sql/init.sql` | ✅ 已去重 | — |
| 5 | 配对部署证据：README"配对部署验证"小节 + 搭档仓库记录 / issue / 截图 | README 已留占位小节，证据待补 | ❌ 待实验六、七 | 双向部署后填写搭档姓名、环境、证据链接 |
| 6 | 累计有意义 commit ≥15 次 | 本地共 25 次且已推送 `origin/main`，达标 | ✅ 符合 | 后续迭代按需继续补充 |
| 7 | 仓库无 `jakarta.*`、Tomcat10 配置、JakartaEE 依赖 | 全局搜索 `jakarta` 0 命中；pom 为 `javax.servlet-api 4.0.1` | ✅ 符合 | — |

## 二、技术基线核查（对照课程 JavaEE8 基线）

| 检查点 | 现状 | 结论 |
| --- | --- | --- |
| 打包方式 | `war` | ✅ |
| JDK 编译目标 | source/target = 8 | ✅ |
| Spring | 5.3.18（5.x，走 javax，非 Spring6/Boot3） | ✅ |
| MyBatis | 3.5.9 + mybatis-spring 2.0.7 | ✅ |
| 数据库驱动 | mysql-connector-java 8.0.28 + Druid 1.2.8 | ✅ |
| Servlet / JSP API | `javax.servlet-api 4.0.1` provided、`javax.servlet.jsp-api 2.3.3` provided | ✅ |
| 违禁依赖 | 未见 jakarta、Tomcat10、SpringBoot3 | ✅ |
| Maven 构建 | `mvn clean package -DskipTests` → **BUILD SUCCESS**，`target/dm-study.war` | ✅ |

## 三、已修复项

### 3.1 登录态与越权（第一轮）

| 类别 | 问题 | 修复措施 | 验证 |
| --- | --- | --- | --- |
| 登录态 | 登录未写 Session，后端无拦截 | 登录成功写入 `Session.loginUser`；新增 `LoginInterceptor` 并在 spring-mvc.xml 注册；补 `/api/user/logout` 注销接口 | 编译通过 |
| 越权访问 | 错题、分析接口信任前端传 `userId`，可改 ID 看他人数据 | 接口改为从登录态取当前用户 ID；前端移除所有 `userId` 传参 | 编译通过 |
| 前端守卫 | 未登录可直接进业务页 | `router.beforeEach` 校验本地登录态，未登录跳 `/login` | 待前端构建验证 |
| 业务规则 | 错题可重复加入；Service 纯透传无校验 | 错题按用户+题目去重，重复加入抛异常；补非空校验；题目学科/内容/答案必填校验 | 编译通过 |
| 文档一致性 | README 目录与实际不符、缺基线声明、缺 DEPLOY 链接 | README 按真实目录重写，补 JavaEE8/javax 基线声明与 DEPLOY.md 链接、配对验证占位 | — |
| 冗余文件 | 两份 init.sql 重复；缺 .gitignore | 删除根目录重复脚本；补 `.gitignore` 忽略 target/node_modules 等 | — |

### 3.2 安全与健壮性加固（第二轮）

| 类别 | 问题 | 修复措施 | 验证 |
| --- | --- | --- | --- |
| 密码存储 | 密码明文入库、明文比对 | 新增 `PasswordUtils`（SHA-256 + 固定盐）；注册入库哈希、登录比对哈希；`init.sql` 测试账号同步为哈希 | 编译通过 |
| 异常处理 | 无全局异常处理器，堆栈可能直接抛到前端 | 新增 `GlobalExceptionHandler`（`@RestControllerAdvice`），统一返回标准 JSON | 编译通过 |
| 跨域 | CORS `allowed-origins="*"` 全开 | 收紧为前端来源 `http://localhost:8080` | 配置生效 |
| 拦截器放行路径 | 放行路径误写 `/api/user/**`，而 Servlet 内路径不含 `/api`，会导致登录/注册被误拦 401 | 放行路径改为 Servlet 内路径 `/user/login`、`/user/register` | 配置核对 |
| 代理上下文 | 前端代理 target 未带后端上下文 `/dm-study`，部署易 404 | `vue.config.js` target 改为 `http://localhost:8081/dm-study` | 配置核对 |
| 代理会话保持 | 后端会话 Cookie 路径绑定 `/dm-study`，前端经代理访问 `/api` 路径时浏览器不回传 JSESSIONID，导致登录后接口仍 401 | web.xml 将会话 Cookie `path` 设为 `/`；代理 `cookiePathRewrite`/`cookieDomainRewrite` 重写；axios 开启 `withCredentials` | 浏览器实测登录后题库/错题/分析均正常 |
| 配置说明 | 数据库密码直接写在提交的配置里 | `jdbc.properties` 加注释，提示生产环境外置；值仍保留本地测试账号 | — |
| 越权（残余） | 错题单条 `getById/update/delete` 仅按错题 ID 操作，可遍历 ID 查看/改删他人错题 | Service 层 `mustOwn` 先查记录并与会话用户比对，非本人抛"无权操作他人错题记录"；Controller 传入当前用户 ID | 编译通过 |

### 3.3 现场演示健壮性加固（第三轮，P0）

| 类别 | 问题 | 修复措施 | 验证 |
| --- | --- | --- | --- |
| 初始化脚本 | `init.sql` 先删被外键引用的父表，二次执行报外键约束错误 | 关闭 `FOREIGN_KEY_CHECKS`，按错题表→题库表→用户表顺序删表，结束后恢复 | 脚本连续执行两遍退出码 0 |
| 删题健壮性 | 删除被错题引用的题目时外键异常可能把 SQL 片段透出到前端 | 删除前统计错题引用数，被引用时返回"已被 N 条错题引用"业务提示；`DataIntegrityViolationException` 统一兜底为友好提示 | 管理员实测：引用题提示引用数、不存在题提示不存在、学生越权提示无权限 |
| 业务闭环 | 前端无"加入错题本"入口，错题只能来自种子数据 | 题库行新增"加入错题本"弹窗，填写错选答案与错误原因后 `POST /api/wrong`，后端去重提示回显 | 接口实测加入成功、重复加入被拦截；前端生产构建通过 |
| 局域网访问 | devServer 仅监听 localhost，且 `cookieDomainRewrite: 'localhost'` 会让局域网 IP 访问时 Cookie 被丢弃 | `host: '0.0.0.0'`，`cookieDomainRewrite` 置空改为 host-only Cookie | 配置核对，dev server 已重启加载 |
| 未登录处理 | 拦截器只写 JSON 未设 HTTP 状态码，前端无统一 401 处理，会话过期易白屏 | 拦截器返回 `401`；axios 响应拦截器识别 401 后清理本地登录态并跳转登录页 | 未登录请求实测返回 HTTP 401 + 标准 JSON |

## 四、仍待改进项（报告审查时需说明）

| 类别 | 问题 | 建议 | 优先级 |
| --- | --- | --- | --- |
| 提交规范 | commit 次数需达到 ≥15 次有意义提交 | 已达 15+ 次并推送 | ✅ 符合 |
| 配对证据 | 尚未有搭档独立部署记录 | 实验六双向部署后回填 README 占位小节 | 高 |
| 越权（残余） | ~~错题单条遍历 ID 越权~~ 已在 Service 层补归属校验 | 已修复，回归测试时覆盖他人错题 ID 应被拒绝 | ✅ 已修复 |
| 角色权限 | 仅有角色字段，未做管理员/学生接口级鉴权 | 题目新增/修改/删除在后端 `requireAdmin` 校验 role=2，学生只读；前端按 role 隐藏添加/删除按钮 | ✅ 已修复 |
| 配置外置 | `jdbc.properties` 密码仍为本地明文（仅注释提醒） | 外置到环境变量或本地未提交模板，仓库放示例配置 | 中 |
| 联调验证 | 前端 `npm install && npm run build` 通过，并已在浏览器经代理走通登录、题库（10 题）、错题本（5 条）、错题分析（概览/图表/知识点 TOP5/建议）；后端部署 Tomcat 9.0.118 + MySQL 8.0.28，角色鉴权、错题去重、归属校验接口本机实测通过；页面截图存 `docs/screenshots/`；配对独立部署证据仍待实验六 | 保留本机联调截图；DEPLOY.md 待搭档/教师第二人独立复现 | 高 |
| 演示文件 | `mock-server.js` 为早期 Node 假后端，与后端同占 8081、保留明文密码 | 正式部署时不要启动；必要时移入 `demo/` 目录并注明用途 | 低 |

## 五、本机环境备忘

| 工具 | 路径 / 版本 |
| --- | --- |
| JDK 8 | `E:\jdk8`（javac 1.8.0_504，构建时 `JAVA_HOME` 指向此处） |
| Maven | `E:\apache-maven-3.9.9`（3.9.9） |
| Tomcat 9 | `E:\apache\apache-tomcat-9.0.118`、`E:\apache-tomcat-9.0.123` |
| Node / npm | v22.23.2 / 10.9.8 |
| 注意 | 命令行默认 `java` 为 25，编译/打包必须用 JDK8；前端 `npm install && npm run build` 已在本机通过，产物 `dist/` 已被 .gitignore 忽略 |
