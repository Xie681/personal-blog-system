# 基于Spring Boot的个人博客与文章发布系统

Java应用开发课程设计。系统包含游客、博主、管理员三类角色，支持文章发布、分类标签、AJAX后台管理、Markdown预览、相关文章推荐、评论审核、回收站、PV/UV访问统计及账号管理。

## 运行环境

- JDK 23（开发环境为23.0.1）
- Maven 3.9.15
- MySQL 8.0（开发环境为8.0.45），本机3306端口
- 浏览器：Microsoft Edge或其他现代浏览器
- Spring Boot内置Tomcat，默认8082端口

## 数据库初始化

在没有同名数据库的独立测试环境中，通过MySQL Workbench打开并执行`sql/blog_v2_db.sql`（File → Open SQL Script）。该文件包含7张表及导出时的测试数据和账号密码哈希。导入前执行`SHOW DATABASES LIKE 'blog_v2_db';`，如果已经存在同名数据库，先停止操作并备份，不得直接覆盖。程序的结构检查机制要求库名为`blog_v2_db`，请不要改为旧库名或任意其他库名。

## 启动项目

在项目根目录打开PowerShell，确认`java -version`及`mvn -v`均使用JDK 23。设置本机MySQL账号和密码：

```powershell
$env:BLOG_DB_USER = 'root'
$pwd = Read-Host 'MySQL password' -AsSecureString
$env:BLOG_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $pwd).Password
mvn spring-boot:run
```

输入MySQL数据库密码，不是博客登录密码。若使用其他MySQL账号，该账号须具有所需数据库访问及结构检查权限。密码由环境变量传入，不写入源码。服务器启动后打开 http://localhost:8082/ 。停止服务器按Ctrl+C；完成后可在当前PowerShell执行`Remove-Item Env:BLOG_DB_PASSWORD`清除环境变量。

## 系统入口

| 页面 | 地址 |
| --- | --- |
| 首页 | http://localhost:8082/ |
| 登录 | http://localhost:8082/login |
| 博主后台 | http://localhost:8082/blogger |
| 管理员后台 | http://localhost:8082/admin |
| 博主访问分析 | http://localhost:8082/blogger/analytics |
| 管理员账号管理 | http://localhost:8082/admin/accounts |

课程演示使用预置账号admin及blogger。若密码未修改，仍使用初始演示密码；请由提交者私下向教师提供确认有效的演示密码。不要将真实数据库密码或非演示账号密码放入仓库。

## 自动化测试

```powershell
mvn test
```

默认执行核心测试，并跳过需要正在运行的服务器和数据库的并发测试。实际并发测试仅在本地测试环境进行：先启动8082服务，再在另一PowerShell窗口设置同一数据库的账号和密码环境变量，然后执行：

```powershell
mvn '-Dtest=LiveConcurrencyTest' '-Dblog.liveTest=true' test
```

该测试临时创建一篇文章，发送20次HTTP请求，使用4个浏览器标识，校验PV和UV并在结束后清理临时文章。不得用于生产库。`tests/`中的文件是本次课程设计保留的实际测试记录，以真实日志为准。

## 提交文件说明

- `src/`：Java源代码、模板、静态资源与测试源码
- `pom.xml`：Maven依赖及构建配置
- `sql/`：最终数据库导出脚本
- `docs/`：课程设计报告
- `tests/`：已有自动化测试和HTTP检查记录
- `THIRD-PARTY-*.txt`：第三方组件许可说明

数据库和报告可能包含账号哈希、测试评论、访客标识或个人信息。仅用于课程验收，提交前检查内容，不应将真实凭据或个人数据公开发布。
