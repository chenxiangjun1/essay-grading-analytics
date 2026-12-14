"""不加载真实模型，只验证接口的行为：健康检查、参数校验、错误码和结果组装。"""

import base64

from fastapi.testclient import TestClient

from app.engine import LOW_CONFIDENCE_THRESHOLD, OcrUnavailableError
from app.main import app
from app.schemas import OcrLine

client = TestClient(app)

# 1x1 像素的 PNG，只用来通过「是图片」的校验
PNG = base64.b64decode(
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg=="
)


def upload(content: bytes = PNG, filename: str = "essay.png", content_type: str = "image/png"):
    return client.post("/ocr", files={"file": (filename, content, content_type)})


def test_health_reports_degraded_before_model_is_loaded():
    response = client.get("/health")

    assert response.status_code == 200
    body = response.json()
    assert body["status"] == "degraded"
    assert body["ocr_ready"] is False


def test_ocr_rejects_non_image_upload():
    response = upload(content=b"not an image", filename="essay.txt", content_type="text/plain")

    assert response.status_code == 400


def test_ocr_returns_503_when_model_is_unavailable(monkeypatch):
    def fail(_image_bytes):
        raise OcrUnavailableError("未安装 paddleocr")

    monkeypatch.setattr("app.main.engine.recognize", fail)

    response = upload()

    assert response.status_code == 503
    assert "未安装 paddleocr" in response.json()["detail"]


def test_ocr_assembles_text_and_marks_low_confidence_lines(monkeypatch):
    lines = [
        OcrLine(text="今天天气很好。", confidence=0.98, box=[[0, 0], [10, 0], [10, 10], [0, 10]]),
        OcrLine(text="我和小明去公园玩。", confidence=0.60, box=[[0, 20], [10, 20], [10, 30], [0, 30]]),
    ]
    monkeypatch.setattr("app.main.engine.recognize", lambda _image_bytes: lines)

    response = upload()

    assert response.status_code == 200
    body = response.json()
    assert body["text"] == "今天天气很好。\n我和小明去公园玩。"
    assert len(body["lines"]) == 2
    assert body["lines"][0]["box"] == [[0, 0], [10, 0], [10, 10], [0, 10]]
    assert body["low_confidence_lines"] == [1]
    assert body["low_confidence_threshold"] == LOW_CONFIDENCE_THRESHOLD
