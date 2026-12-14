# syntax=docker/dockerfile:1

# PaddleOCR 运行时需要 libgomp。模型文件在第一次识别时自动下载。
# 构建时可通过 PIP_INDEX_URL 指定 pip 源（见 deploy/.env.example）。

FROM python:3.10-slim
RUN apt-get update \
    && apt-get install -y --no-install-recommends libgomp1 \
    && rm -rf /var/lib/apt/lists/*

ARG PIP_INDEX_URL=https://pypi.org/simple
WORKDIR /app
ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1

COPY requirements.txt .
RUN pip install -i "${PIP_INDEX_URL}" -r requirements.txt

COPY app app

EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
