"""OCR 识别服务：把作文图片转成文本、位置和置信度。

只有两个接口：
    GET  /health   服务是否存活、模型是否可用
    POST /ocr      上传图片（multipart 字段名 file），返回逐行识别结果

本服务只做识别，不理解作文内容，也不调用大模型；那些都在 server 里完成。
"""

import logging

from fastapi import FastAPI, File, HTTPException, UploadFile

from app.engine import LOW_CONFIDENCE_THRESHOLD, MODEL_NAME, OcrEngine, OcrUnavailableError
from app.schemas import HealthResponse, OcrLine, OcrResponse

logger = logging.getLogger(__name__)

engine = OcrEngine()

app = FastAPI(title="essay-grading-analytics-ocr", version="0.1.0")

MAX_UPLOAD_BYTES = 20 * 1024 * 1024


@app.get("/health", response_model=HealthResponse)
def health() -> HealthResponse:
    if engine.ready:
        return HealthResponse(status="ok", ocr_ready=True)
    return HealthResponse(
        status="degraded",
        ocr_ready=False,
        detail=engine.error or "模型尚未加载，将在第一次识别时自动加载",
    )


# 写成普通函数：识别是耗时的 CPU 操作，FastAPI 会自动把它放进线程池，不阻塞其他请求
@app.post("/ocr", response_model=OcrResponse)
def ocr(file: UploadFile = File(...)) -> OcrResponse:
    if file.content_type is None or not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="只接受图片文件")

    image_bytes = file.file.read()
    if not image_bytes:
        raise HTTPException(status_code=400, detail="上传的图片为空")
    if len(image_bytes) > MAX_UPLOAD_BYTES:
        raise HTTPException(status_code=413, detail="图片不能超过 20MB")

    try:
        lines: list[OcrLine] = engine.recognize(image_bytes)
    except OcrUnavailableError as exc:
        raise HTTPException(status_code=503, detail=str(exc))
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc))

    low_confidence_lines = [
        index for index, line in enumerate(lines) if line.confidence < LOW_CONFIDENCE_THRESHOLD
    ]
    return OcrResponse(
        text="\n".join(line.text for line in lines),
        lines=lines,
        low_confidence_lines=low_confidence_lines,
        low_confidence_threshold=LOW_CONFIDENCE_THRESHOLD,
        model=MODEL_NAME,
    )
