# 作文批改与学情分析系统

基于大语言模型的小学语文作文批改与学情分析系统。AI 给出初步批改结果，教师复核后才发布给学生。

> 当前处于框架阶段：三部分都能启动，前后端链路已打通，业务功能尚未开始写。

## 目录结构

```
essay-grading-analytics/
├── server/     后端：Spring Boot 4 + MyBatis-Plus + Spring AI
├── web/        前端：Vue 3 + Vite + TypeScript + Element Plus
├── ocr/        OCR 识别服务：FastAPI + PaddleOCR
├── deploy/     容器编排（compose.yaml）与环境变量样例
├── scripts/    离线脚本：导入评分细则、批量评测、生成实验图表
├── docs/       需求、架构图、ER 图、接口文档
└── data/       本地数据（作文图片、数据库文件），不进版本库
```

三部分之间只有两个接口：前端通过 `/api/**` 调后端；后端通过 HTTP 调 OCR 服务。大模型由后端的 `modules/ai` 统一调用，业务模块只依赖 `GradingEngine` 接口，不直接接触模型。

## 环境要求

| 工具 | 版本 | 说明 |
|---|---|---|
| JDK | 21 及以上 | 只编译运行后端用。系统默认的 JDK 17 编译不了 |
| Maven | 3.9 及以上 | |
| Node | 22.18 或 24.12 及以上 | |
| Python | 3.10 | 只有 OCR 服务用 |
| Docker | 任意近期版本 + Compose v2 | 只在需要中间件或容器化部署时用 |

## 快速开始（不需要中间件）

```bash
make install      # 首次：安装三部分的依赖
make server-dev   # 终端 1：后端 http://localhost:8080
make web-dev      # 终端 2：前端 http://localhost:5173
make ocr-dev      # 终端 3：OCR 服务 http://localhost:8000（可选）
```

打开 http://localhost:5173，登录页可以先选身份进入，教师端的学情看板会显示与后端的连通状态。

后端不带参数启动时走 `local` 配置档：不连接 MySQL、Redis、Milvus，拿到代码就能跑。
`make help` 列出全部命令。

OCR 服务有两点要提前知道：

- `make install` 会装 PaddlePaddle 和 PaddleOCR，体积有几百 MB，第一次要等几分钟。
- 模型文件在第一次识别时才下载（约 140 MB，缓存在 `~/.paddlex/`）。本机实测首次调用约 23 秒，之后每张图约 4 秒（1200×640 的测试图，CPU 推理）。真实作文照片的耗时还没测过；嫌慢可以把 `app/engine.py` 里的模型换成 PP-OCRv5 的 mobile 系列。

## 配置

### 后端的两个配置档

| 配置档 | 何时使用 | 行为 |
|---|---|---|
| `local`（默认） | 中间件没启动 | 关闭数据库、MyBatis-Plus、Flyway、Milvus 的自动配置 |
| `dev` | 用 compose 起了中间件 | 连接本机的 MySQL / Redis / Milvus |

切换方式：`SPRING_PROFILES_ACTIVE=dev make server-dev`。

### 大模型

后端通过 OpenAI 兼容接口调用大模型，用环境变量配置，默认值是智谱开放平台：

```bash
export AI_API_KEY=你的key
export AI_BASE_URL=https://open.bigmodel.cn/api/paas/v4   # 可选
export AI_MODEL=glm-5.3-flash                             # 可选，以厂商控制台的型号名为准
```

通义千问等其他兼容 OpenAI 协议的服务，改 `AI_BASE_URL`、`AI_API_KEY`、`AI_MODEL` 即可，不用动代码。

## 中间件与部署

中间件目前**尚未部署**，配置文件已经备好并通过了语法校验。需要时：

```bash
cd deploy && cp .env.example .env     # 填上数据库密码和大模型的 key
make middleware                       # 只启动 MySQL / Redis / Milvus
make up                               # 构建并启动全部容器（中间件 + ocr + server + web）
make down                             # 停止
```

不带 `--profile app` 时只起中间件，适合本地开发：后端和前端照常在本机用 `make server-dev`、`make web-dev` 跑。
中间件端口只绑定到 127.0.0.1，不对公网开放；对外只开放前端的 80 端口。

## 测试与检查

```bash
make test      # 后端单测 + 前端类型检查和构建 + OCR 接口测试
make lint      # 前端代码检查 + 后端编译
```

## 开发时需要知道的几件事

- **Maven 镜像**：`server/.mvn/settings.xml` 把 central 指到阿里云镜像，由同目录的 `maven.config` 自动加载，不影响本机的 `~/.m2/settings.xml`。
  如果 IDE 里解析不了依赖，把 IDE 的 Maven「用户设置文件」手动指向 `server/.mvn/settings.xml`。
- **提示词占位符是单花括号**：Spring AI 2.x 写 `{变量名}`。写成旧文档里的 `{{变量名}}` 不会报错，但会被渲染成变量名本身。
- **国内网络**：`web/package-lock.json` 记录的是 npmmirror 的下载地址；装 Python 依赖可加 `-i https://mirrors.aliyun.com/pypi/simple/`。
  Docker Hub 的镜像需要在本机配置镜像加速才能拉取。
- **代码分包**：后端按业务模块分包（`modules/user`、`essay`、`grading`、`analytics`、`ai`、`ocr`），每个模块内部再按 controller、service、mapper、entity、dto 分层。
- **`data/` 不进版本库**：作文图片是学生原始资料，数据库文件也只在本机使用。

## 尚未验证的部分

- 三个 `Dockerfile` 没有实际构建过，只写了文件。
- `dev` 配置档没有连过真实的中间件。
- 大模型批改（`LlmGradingEngine`）只验证了编译和提示词渲染，没有用真实 key 调通过。
