# syntax=docker/dockerfile:1

# ---- 构建阶段：安装依赖并打包静态文件 ----

FROM node:24-alpine AS build
WORKDIR /build

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build-only

# ---- 运行阶段：Nginx 托管静态文件，并把 /api 转给 server 容器 ----

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html

EXPOSE 80
