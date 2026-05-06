# OFD Pro 📄

一个前后端分离的文档转换与管理系统，聚焦 **OFD / PDF** 文件上传、转换、任务跟踪、历史记录和后台管理。

当前项目已经具备：

- ✨ 现代化 Vue 3 + Tailwind CSS 前端
- 🔐 JWT 登录鉴权与登录态时效控制
- ☁️ Cloudflare R2 文件存储
- ⚙️ 基于 Spring Boot 的任务流与后台管理
- 🔄 多种 OFD / PDF 互转与导出能力

---

## 🌟 项目亮点

- **前后端分离**
  - 后端：Spring Boot + MyBatis-Plus + Redis + R2
  - 前端：Vue 3 + Vite + Pinia + Tailwind CSS + ECharts
- **真实文件转换**
  - 当前真实转换已接入 OFDRW / PDFBox 路线
- **任务化处理**
  - 支持提交任务、查看进度、失败重试、历史追踪
- **管理员后台**
  - 支持用户、文件、任务、系统配置统一管理
- **现代 SaaS 风格 UI**
  - 不依赖 Element Plus，全部基于现有 Vue 项目 + Tailwind 实现

---

## 🧩 当前功能

### 👤 普通用户

- 用户注册、登录、退出
- JWT 鉴权与登录态有效期控制
- 查看和修改个人资料
- 上传源文件到 Cloudflare R2
- 查看源文件 / 结果文件
- 下载结果文件、删除文件
- 创建转换任务
- 查看任务列表、任务详情、任务状态与进度
- 对失败任务一键重试
- 查看转换历史
- 删除历史记录时联动删除结果文件
- 查看个人统计与趋势图

### 🛠️ 管理员

- 查看全站统计概览
- 用户管理
  - 查看用户列表
  - 禁用 / 启用普通用户
- 文件管理
  - 查看全站文件
  - 删除文件
- 任务管理
  - 查看全站任务
  - 查看任务详情
  - 对失败任务发起重试
- 系统配置
  - 设置统一文件保留天数（7 天 / 30 天）
  - 手动清理过期文件

---

## 🔄 当前真实转换能力

项目当前已经实现的真实转换能力如下：

### OFD 系列

- `OFD -> PDF`
- `OFD -> PNG`
- `OFD -> JPG`
- `OFD -> TXT`

### PDF 系列

- `PDF -> OFD`
- `PDF -> PNG`
- `PDF -> JPG`
- `PDF -> TXT`

> 说明：
> 当前项目**不再依赖 LibreOffice**，也没有保留 `DOCX / PPTX / XLSX -> PDF` 这条路线。

---

## 🧠 转换实现说明

### OFD 相关

- `OFD -> PDF / PNG / JPG / TXT`
- `PDF -> OFD`

主要依赖：

- `OFDRW`
- `ofdrw-converter`
- `Apache PDFBox`

### PDF 相关

- `PDF -> PNG / JPG / TXT`

主要依赖：

- `Apache PDFBox`

### 转换流程

1. 从数据库读取源文件记录
2. 根据 `objectKey` 从 Cloudflare R2 下载源文件
3. 按转换类型路由到具体 `ConvertHandler`
4. 在本地临时目录中执行真实转换
5. 将结果文件重新上传到 R2
6. 写入文件记录、任务结果和历史记录
7. 清理本地临时文件

---

## 🏗️ 技术栈

### 后端

- Java 17
- Spring Boot
- Spring Security
- JWT
- MyBatis-Plus
- MySQL
- Redis
- Cloudflare R2
- OFDRW
- Apache PDFBox
- Lombok
- Hutool

### 前端

- Vue 3
- Vite
- Vue Router
- Pinia
- Axios
- Tailwind CSS v4
- ECharts

---

## 📁 项目结构

```text
ofd-system
├── README.md
├── data
│   └── ofd_converter.sql
├── ofd-converter-backend
│   ├── pom.xml
│   ├── src/main/java/com/fanny/ofd
│   │   ├── common
│   │   ├── config
│   │   ├── controller
│   │   ├── dto
│   │   ├── entity
│   │   ├── mapper
│   │   ├── security
│   │   ├── service
│   │   ├── storage
│   │   ├── task
│   │   ├── util
│   │   └── vo
│   └── src/main/resources
│       ├── application.yml
│       ├── application-dev.yml
│       └── application-prod.yml
└── ofd-converter-frontend
    ├── package.json
    ├── src
    │   ├── api
    │   ├── components
    │   ├── layout
    │   ├── router
    │   ├── store
    │   ├── utils
    │   └── views
    └── public
```

---

## 🚀 快速开始

## 1. 环境准备

请确保本机已安装：

- JDK 17+
- Maven 3.8+
- Node.js 20+
- MySQL 8+
- Redis 6+
- Cloudflare R2 存储桶

推荐本地端口：

- 后端：`8080`
- 前端：`5173`
- MySQL：`3306`
- Redis：`6379`

---

## 2. 初始化数据库

创建数据库：

```sql
CREATE DATABASE ofd_converter
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

导入 SQL：

```bash
mysql -uroot -p ofd_converter < data/ofd_converter.sql
```

---

## 3. 初始化管理员账号

SQL 文件中已经预留了 `admin` 用户，但默认密码是占位符。  
可执行以下 SQL 使其可登录：

```sql
UPDATE sys_user
SET
  password = '$2a$10$P7Gq2W9CXKTPAW63tfmoWuWU0LK0v2GBWUeNDWkn3uBAg5cf/eYUa',
  role = 'ADMIN',
  status = 1,
  is_deleted = 0,
  update_time = NOW()
WHERE username = 'admin';
```

管理员账号：

```text
用户名：admin
密码：admin123456
```

---

## 4. 配置后端

配置文件位置：

- `ofd-converter-backend/src/main/resources/application.yml`
- `ofd-converter-backend/src/main/resources/application-dev.yml`
- `ofd-converter-backend/src/main/resources/application-prod.yml`

### MySQL

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ofd_converter?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root123456
```

### Redis

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
```

### Cloudflare R2

```yaml
r2:
  endpoint: https://your-account-id.r2.cloudflarestorage.com
  access-key: your-access-key
  secret-key: your-secret-key
  bucket-name: your-bucket-name
  public-url: https://your-public-domain
```

### 其他关键配置

```yaml
jwt:
  expiration: 7200000

app:
  file:
    expire-days: 30
  convert:
    temp-dir: ${java.io.tmpdir}/ofd-converter
    timeout-seconds: 120
```

说明：

- `jwt.expiration`：JWT 有效期，当前为 2 小时
- `app.file.expire-days`：默认文件保留天数
- `app.convert.temp-dir`：转换临时目录
- `app.convert.timeout-seconds`：单次转换超时秒数

> 建议：生产环境不要把真实密钥写入仓库，优先使用环境变量或部署平台 Secret。

---

## ▶️ 启动项目

### 启动后端

```bash
cd ofd-converter-backend
mvn spring-boot:run
```

打包运行：

```bash
cd ofd-converter-backend
mvn clean package -DskipTests
java -jar target/ofd-0.0.1-SNAPSHOT.jar
```

### 启动前端

```bash
cd ofd-converter-frontend
npm install
npm run dev
```

构建前端：

```bash
cd ofd-converter-frontend
npm run build
```

预览构建结果：

```bash
npm run preview
```

---

## 🧭 页面路由

### 公共页面

- `/login`：登录页
- `/register`：注册页

### 用户端

- `/dashboard`：用户工作台
- `/file`：文件中心
- `/task`：文件转换
- `/task/:id`：任务详情
- `/record`：转换历史
- `/profile`：个人中心

### 管理端

- `/admin/dashboard`：管理概览
- `/admin/users`：用户管理
- `/admin/files`：文件管理
- `/admin/tasks`：任务管理
- `/admin/tasks/:id`：管理员任务详情
- `/admin/settings`：系统配置

---

## 🔌 后端接口概览

### 认证

- `POST /auth/register`：注册
- `POST /auth/login`：登录

### 当前用户

- `GET /user/info`：获取当前登录用户信息
- `PUT /user/profile`：更新个人资料

### 文件

- `POST /file/upload`：上传文件
- `GET /file/list`：当前用户文件列表
- `DELETE /file/{id}`：删除文件
- `GET /file/download/{id}`：下载文件

### 任务

- `POST /task/submit`：提交转换任务
- `POST /task/{id}/retry`：重试失败任务
- `GET /task/list`：当前用户任务列表
- `GET /task/{id}`：任务详情

### 历史

- `GET /record/list`：当前用户转换历史
- `DELETE /record/{id}`：删除历史并联动删除结果文件

### 用户统计

- `GET /dashboard/stats`：用户个人统计

### 管理员

- `GET /admin/dashboard/stats`：全站统计
- `GET /admin/users`：用户列表
- `PUT /admin/users/{id}/enable`：启用用户
- `PUT /admin/users/{id}/disable`：禁用用户
- `GET /admin/files`：全站文件列表
- `DELETE /admin/files/{id}`：删除文件
- `GET /admin/tasks`：全站任务列表
- `GET /admin/tasks/{id}`：任务详情
- `POST /admin/tasks/{id}/retry`：管理员重试失败任务
- `GET /admin/config/file-expire-days`：获取保留天数
- `PUT /admin/config/file-expire-days`：修改保留天数
- `POST /admin/maintenance/clean-expired-files`：手动清理过期文件

---

## 🔐 登录态与安全说明

- JWT 登录鉴权
- 当前 JWT 有效期：**2 小时**
- 前端额外有空闲超时控制：**30 分钟**
- 管理员接口统一使用 `/admin/**`
- 普通用户仅能操作自己的文件、任务与历史

---

## 🎨 前端说明

- 当前 UI 已基于 **Vue 3 + Tailwind CSS** 重构
- **不依赖 Element Plus 作为主要页面 UI**
- 风格定位：
  - 低饱和蓝紫渐变
  - 玻璃拟态
  - 大圆角
  - 柔和阴影
  - 卡片式布局

---

## 🧱 核心设计约束

- 历史记录删除时：
  - 删除结果文件
  - 保留任务记录
- 任务重试：
  - 不是修改原任务
  - 而是创建一条新任务
- 文件保留策略：
  - 由管理员统一控制
  - 同时作用于源文件和结果文件

---

## ⚠️ 当前已知限制

- 当前只支持 **OFD / PDF** 系列真实转换
- 不包含 Office 文档转换路线
- `PDF -> OFD` 已接入，但复杂版式文件仍建议重点测试
- `OFD / PDF -> PNG/JPG` 当前输出为**纵向拼接长图**
- 首页图表相关依赖较大，前端打包体积仍有优化空间

---

## 🧪 常见问题

### 1. 登录后接口返回 401

请检查：

- token 是否正确保存
- 请求头是否带 `Authorization: Bearer <token>`
- token 是否过期
- 用户是否被管理员禁用

### 2. 前端提示跨域错误

请检查后端 CORS 是否允许：

```text
http://localhost:5173
```

### 3. 上传成功但转换提示源文件不存在

请检查：

- 提交任务时 `sourceFileId` 是否为空
- 前端选中文件是否正确更新
- 数据库 `file_info` 中该文件是否存在
- 当前用户是否拥有该文件

### 4. 任务卡住或进度不更新

请检查：

- Redis 是否正常运行
- 后端异步任务是否执行成功
- 前端轮询是否被中断
- 转换是否超时被标记失败

### 5. OFD / PDF 转换失败

请检查：

- 源文件是否真实有效
- R2 文件是否能正常下载
- `app.convert.temp-dir` 是否有写权限
- 文档中是否包含复杂字体、签章或特殊版式

---

## 🗺️ 后续优化方向

- 增加更细粒度的管理员权限模型
- 增加操作日志与审计日志
- 增加任务取消能力
- 增加批量上传 / 批量转换
- 增加文件预览能力
- 增加更多 OFD / PDF 增强操作
- 增加后端单元测试和接口自动化测试
- 优化 ECharts 包体与首页加载性能

---

## 📜 第三方库与许可证提示

本项目当前主要使用：

- `OFDRW`
- `Apache PDFBox`

其中 OFDRW 项目采用 Apache 2.0 协议。  
如果你计划将本项目用于正式商用环境，建议在发布前再次确认最终依赖树与许可证边界：

```bash
cd ofd-converter-backend
mvn dependency:tree
```

---

## ❤️ 致谢

感谢以下开源项目为本项目提供支持：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Tailwind CSS](https://tailwindcss.com/)
- [MyBatis-Plus](https://baomidou.com/)
- [Apache PDFBox](https://pdfbox.apache.org/)
- [OFDRW](https://github.com/ofdrw/ofdrw)

---

## 📌 说明

如果你正在把这个项目继续扩展成完整的 OFD 文档平台，建议优先沿用当前的：

- `ConvertHandler` 路由式转换架构
- 用户端 / 管理端分层路由
- R2 文件持久化设计
- Tailwind 原生 UI 方案

这样后续继续加新能力时，改动会更稳。
