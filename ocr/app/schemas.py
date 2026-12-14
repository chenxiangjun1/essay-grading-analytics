"""接口的请求 / 响应模型。server 端的 OCR 客户端按这里的结构解析。"""

from pydantic import BaseModel, Field


class OcrLine(BaseModel):
    """一行识别结果。"""

    text: str
    confidence: float
    # 四个角点 [[x, y], ...]，前端据此把批注定位到原图上的位置
    box: list[list[int]]


class OcrResponse(BaseModel):
    text: str = Field(description="各行按阅读顺序用换行拼成的全文")
    lines: list[OcrLine]
    low_confidence_lines: list[int] = Field(description="置信度低于阈值的行号（在 lines 中的下标）")
    low_confidence_threshold: float
    model: str


class HealthResponse(BaseModel):
    status: str = Field(description="ok 表示可以识别；degraded 表示服务在，但模型不可用")
    ocr_ready: bool
    detail: str = ""
