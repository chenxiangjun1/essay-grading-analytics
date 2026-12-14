# 项目统一命令入口。在项目根目录执行，make help 查看全部命令。

# 构建后端需要 JDK 21+。本机系统默认的 java 是 17，未设置 JAVA_HOME 时回退到 Homebrew 的 OpenJDK。
JAVA_HOME ?= $(wildcard /opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home)
export JAVA_HOME

.PHONY: help install server-dev web-dev ocr-dev test lint build middleware up down logs

help: ## 显示全部命令
	@echo "make install      安装三部分的依赖（Maven、npm、Python 虚拟环境）"
	@echo "make server-dev   启动后端 http://localhost:8080（默认 local 配置档，不依赖中间件）"
	@echo "make web-dev      启动前端 http://localhost:5173"
	@echo "make ocr-dev      启动 OCR 服务 http://localhost:8000"
	@echo "make test         跑三部分的测试与类型检查"
	@echo "make lint         前端代码检查 + 后端编译"
	@echo "make build        构建后端 jar 和前端静态文件"
	@echo "make middleware   只启动中间件（MySQL / Redis / Milvus），需要 Docker"
	@echo "make up           构建并启动全部容器（中间件 + ocr + server + web）"
	@echo "make down         停止全部容器"
	@echo ""
	@echo "连接中间件启动后端：SPRING_PROFILES_ACTIVE=dev make server-dev"

install: ## 安装依赖
	cd server && mvn -B -ntp -DskipTests compile
	cd web && npm install
	cd ocr && test -d .venv || python3 -m venv .venv
	cd ocr && .venv/bin/python -m pip install -q -r requirements-dev.txt

server-dev: ## 启动后端
	cd server && mvn -B -ntp spring-boot:run

web-dev: ## 启动前端
	cd web && npm run dev

ocr-dev: ## 启动 OCR 服务
	cd ocr && .venv/bin/uvicorn app.main:app --reload --port 8000

test: ## 测试
	cd server && mvn -B -ntp test
	cd web && npm run build
	cd ocr && .venv/bin/python -m pytest -q

lint: ## 代码检查
	cd web && npm run lint
	cd server && mvn -B -ntp -DskipTests compile

build: ## 构建
	cd server && mvn -B -ntp -DskipTests package
	cd web && npm run build-only

middleware: ## 只启动中间件
	cd deploy && docker compose up -d

up: ## 构建并启动全部容器
	cd deploy && docker compose --profile app up -d --build

down: ## 停止全部容器
	cd deploy && docker compose down

logs: ## 查看容器日志
	cd deploy && docker compose logs -f --tail=100
