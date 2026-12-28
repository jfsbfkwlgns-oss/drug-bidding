# 药品在线招投标管理信息系统

课程设计题目编号 **002**｜技术栈：JSP + Servlet + JDBC + MySQL 8

> 本目录同时是**可运行系统源码**与**全部交付文档**的存放位置。
> 代码已通过 `javac` 编译（24 个类，0 错误）与 Tomcat Jasper 的 JSP 预编译（15 个页面，0 错误）。
> **已在真实环境跑通**：Tomcat 9.0.123 + MySQL 8.0.29 + JDK 21，23 条用例全部通过，界面截图见 `docs/screens/`。

---

## 零、最快启动（已在本机验证）

双击工作区根目录的 **`run-demo.bat`**，它会依次启动 MySQL、Tomcat 并自动打开浏览器。停止服务运行 `stop-demo.bat`。

访问地址 `http://localhost:8080/drug-bidding/`，演示账号 `admin` / `huadong` / `jianmin`，密码均为 `123456`。

如果只想恢复到干净的初始数据（3 个账号、3 个项目、2 份投标、3 条留言），执行：

```bash
"D:/develop/mysql-8.0.29/bin/mysql.exe" -uroot -p123456 --default-character-set=utf8mb4 < sql/schema.sql
```

---

## 一、环境要求

| 组件 | 版本要求 | 说明 |
|---|---|---|
| JDK | 8 及以上（实测 21 可用） | 编译与运行 |
| Tomcat | **必须 9.x** | Tomcat 10 起包名改为 `jakarta.servlet`，本项目用 `javax.servlet`，放 10 上必然 500 |
| MySQL | 8.0 及以上 | 字符集必须是 utf8mb4 |
| 驱动 | mysql-connector-j 8.4.0 | **已放在 `web/WEB-INF/lib/`，无需另下** |

---

## 二、目录结构

```
drug-bidding/
├── sql/
│   └── schema.sql                 建库脚本（5 张表 + 演示数据，可重复执行）
├── src/
│   ├── db.properties              数据库连接配置（只改这里）
│   └── com/drug/
│       ├── util/                  DBUtil（连接）、PasswordUtil（加盐哈希）
│       ├── entity/                User / Tender / Bid / Message / Log
│       ├── dao/                   五个 DAO，全部 SQL 集中于此
│       ├── servlet/               9 个 Servlet + Web 工具类
│       └── filter/                EncodingFilter、AuthFilter
├── web/
│   ├── index.jsp                  入口，重定向到 /index
│   ├── css/style.css              全站样式（单文件，无框架）
│   └── WEB-INF/
│       ├── web.xml                部署描述符（Servlet / Filter / 错误页 / 会话）
│       ├── lib/                   mysql-connector-j-8.4.0.jar（已附）
│       └── jsp/                   12 个页面 + common/header.jspf、footer.jspf
├── lib-compile/
│   └── servlet-api-4.0.1.jar      仅供命令行编译使用，不要部署到 Tomcat
├── build/                         编译产物（可删）
└── docs/                          ★ 交付文档
    ├── 软件需求规格说明书.docx        24 页
    ├── 软件设计说明书.docx            27 页（含 8 张真实运行截图）
    ├── 软件工程课程设计报告.docx       22 页（含 3 张真实运行截图、23 条实测用例）
    ├── 软件工程课程设计情况记录表.docx  预填完成情况对照表
    ├── 答辩演示文稿.pptx              15 页
    ├── figs/                        架构图、模块图、ER 图、流程图等（矢量绘制）
    ├── screens/                     系统实际运行截图（13 张，Edge 无头渲染）
    └── src/                         文档的 Markdown 源文件
```

---

## 三、部署步骤（按顺序做，每步都有验证方式）

### 第 1 步：建库

1. 打开命令行，执行 `mysql -u root -p`，输入密码
2. 执行 `source D:/Work buddy/软件工程课程设计/outputs/drug-bidding/sql/schema.sql`
3. **验证**：`USE drug_bidding; SHOW TABLES;` 应看到 5 张表；`SELECT username, role FROM t_user;` 应看到 admin / huadong / jianmin

### 第 2 步：改连接配置

打开 `src/db.properties`，把 `jdbc.password` 改成你本机 MySQL 的 root 密码，其余不动。

### 第 3 步：建 Eclipse（或 IDEA）项目

**Eclipse**：File → New → Dynamic Web Project，名字 `drug-bidding`，Target runtime 选 Apache Tomcat v9.0；把本目录 `src` 覆盖到项目 `src`，`web` 覆盖到 `WebContent`。

**IDEA**：New Project → Java Enterprise → Web Application，把 `src` 标为 Sources、`web` 标为 Web Resource Directory，Artifact 里把 `web/WEB-INF/lib` 加入。

### 第 4 步：启动

1. 部署到 Tomcat 9 并启动
2. 浏览器访问 `http://localhost:8080/drug-bidding/`
3. **验证**：能看到登录页；用 `admin / 123456` 进管理员后台，用 `jianmin / 123456` 进投标单位工作台

### 附：不用 IDE，纯命令行编译

```bash
cd outputs/drug-bidding
mkdir -p build/classes
javac -encoding UTF-8 -cp lib-compile/servlet-api-4.0.1.jar \
      -d build/classes $(find src -name "*.java")
# 然后把 build/classes 与 src/db.properties 一并复制到 web/WEB-INF/classes/
```

---

## 四、默认账号

| 账号 | 密码 | 角色 | 单位 |
|---|---|---|---|
| admin | 123456 | 系统管理员 | 系统管理中心 |
| huadong | 123456 | 招标单位 | 华东医药股份公司 |
| jianmin | 123456 | 投标单位 | 济民药业有限公司 |

密码在库中存的是 `SHA-256(salt + 明文)` 的 64 位十六进制哈希。三条初始记录的哈希由 MySQL 的 `SHA2()` 在建库时现算，与 Java 端 `PasswordUtil.hash()` 的算法完全一致（已用 Python hashlib 交叉验证）。

---

## 五、演示动线（答辩时按这个顺序走，5 分钟内跑完整链路）

先跑一次 `schema.sql` 恢复初始数据，然后：

1. `jianmin` 登录 → 工作台显示"3 个正在招标、2 个我的投标"，可投项目里 `ZB2026001`、`ZB2026002` 已显示"已投标"，只有 `ZB2026003` 还能投
2. 点 `ZB2026003` 详情 → 参与投标 → 填金额 780000 提交 → "我的投标"出现一条"待审"
3. 再点一次 `ZB2026003` 的投标入口 → 被拦下，提示已投过（**这一层是应用层校验**）
4. 切到 `huadong` 登录 → 我的招标 → `ZB2026003` 查看投标 → 点"定为中标"
5. 切回 `jianmin` → 我的投标 → 状态变为"中标"；再去招标列表，`ZB2026003` 已变"已开标"，投标按钮消失（**这一步能证明定标与项目状态是联动的**）
6. 切到 `admin` → 单位管理（禁用 / 重置密码）→ 操作日志（能看到第 1 到第 5 步每一动作的记录，含时间与来源 IP）

第 3 步和第 5 步是答辩时最容易被问到的两个点：一是"重复投标怎么防"，答应用层 + 数据库唯一索引双保险；二是"定标之后项目还能不能投"，答状态联动，定标即转入已开标。

---

## 六、坑点（都是实测会遇到的）

**坑 1：Tomcat 10 起 JSP 一片 500**
- 现象：`ClassNotFoundException: javax.servlet.http.HttpServlet`
- 原因：Tomcat 10 把 API 迁到 `jakarta.servlet`
- 规避：用 Tomcat 9.x。别试图混用两套包

**坑 2：中文变问号**
- 三个环节任一未设 UTF-8 都会乱码：建库字符集（脚本已设 utf8mb4）、连接串 `characterEncoding=utf8`（已设）、请求编码（`EncodingFilter` 已设）
- 过滤器在 web.xml 中必须排在 AuthFilter **之前**

**坑 3：`数据库配置加载失败`**
- 原因：`db.properties` 没在 `src` 根目录，或编译后没出现在 `WEB-INF/classes/`
- 规避：必须放 `src` 根目录

**坑 4：`Public Key Retrieval is not allowed`**
- 连接串已加 `allowPublicKeyRetrieval=true&useSSL=false`，照抄即可

**坑 5：删除招标报 `Cannot delete or update a parent row`**
- 这是设计行为：有投标的项目不允许删除。代码已先查 `bidCount` 并提示改用"已截止"

**坑 6：`javax.servlet` 找不到（命令行编译时）**
- 用 `-cp lib-compile/servlet-api-4.0.1.jar`，别把这个 jar 放进 `web/WEB-INF/lib`（Tomcat 自己带）

**坑 7：导航栏和页脚中文全是乱码，正文却正常**
- 现象：页面主体中文没问题，顶部导航显示成由 `ç`、`å` 拼成的怪字符
- 原因：主 JSP 有 `contentType="text/html;charset=UTF-8"`，容器据此推断出 UTF-8；但 `header.jspf` / `footer.jspf` 是被静态包含的片段，自身没有编码声明，容器按 ISO-8859-1 解析，一个中文字被拆成三个单字节
- 规避：在 `web.xml` 里用 `jsp-config` 统一声明 `*.jsp` 与 `*.jspf` 的 `page-encoding`（本项目已配）。**不要**在片段里加 `pageEncoding`，静态包含时会和包含页冲突报错

**坑 8：mysqld 启动即退出，报 `Can't find error-message file ...\share\errmsg.sys`**
- 原因：MySQL 装在**含中文或空格**的路径下，mysqld 处理不了，basedir 解析错乱
- 规避：MySQL 本体和数据目录都放纯 ASCII 路径。本项目放在 `D:\develop\mysql-8.0.29` 与 `D:\develop\mysql-8.0.29-data`

**坑 9：命令行启动 Tomcat 报 `ClassNotFoundException: org.apache.catalina.startup.Catalina`**
- 原因：直接用 `java -cp bootstrap.jar Bootstrap start` 时没给 `catalina.home`，Tomcat 把当前工作目录当成了自己的主目录，于是去 `工作目录\lib` 找 jar
- 规避：必须显式加 `-Dcatalina.home="<tomcat 目录>" -Dcatalina.base="<tomcat 目录>"`（`run-demo.bat` 里已处理）

**坑 10：登录一点就 500，报 `数据库配置加载失败：未找到 db.properties`**
- 原因：`db.properties` 在 `src` 根目录，编译后没有随字节码复制进 `WEB-INF/classes`，运行时类路径里没有这个文件
- 规避：编译后必须把 `src/db.properties` 一并复制到 `WEB-INF/classes/`。这条编译期查不出来，只有真正登录时才暴露

---

## 七、交付进度

| 批次 | 内容 | 状态 |
|---|---|---|
| 1 | 建库 SQL、连接工具、密码工具、实体、DAO | 已完成，javac 零错误 |
| 2 | 9 个 Servlet、2 个过滤器、12 个 JSP、web.xml、CSS | 已完成，JSP 预编译零错误 |
| 3 | 软件需求规格说明书（24 页，≥15 页要求） | 已完成 |
| 4 | 软件设计说明书（27 页，≥15 页要求，含真实截图） | 已完成 |
| 5 | 课程设计报告（22 页，字符数 11850 ≥ 5000） | 已完成 |
| 6 | 演示 PPT（15 页）、情况记录表（预填） | 已完成 |
| 7 | 真实环境部署 + 冒烟测试 + 界面截图 | 已完成，23/23 通过 |

文档由脚本生成，改内容只需改 `docs/src/*.md` 后重新运行：

```bash
python tools/make_docs.py        # 三份文档全部重出
python tools/make_figs.py        # 重画架构图/ER图等矢量图
python tools/make_ppt.py         # 重出 PPT
```

测试与截图脚本（工作区 `tools/` 下）：

```bash
python tools/smoke_test.py       # 23 条用例跑一遍，输出 PASS/FAIL
python tools/shot_demo.py        # 重新截 13 张界面图到 docs/screens/
```
