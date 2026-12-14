"""PaddleOCR 的薄封装。

模型有几十 MB、首次加载要几秒，所以做成延迟初始化：服务启动不依赖模型，第一次识别时才加载。
没装 paddleocr、模型文件下载失败或加载出错时，服务照常启动，识别接口返回 503。
模型加载失败后如果是因为依赖损坏（比如缺包），修好依赖后需要重启服务，光重试是恢复不了的。
"""

import io
import logging
import threading

from app.schemas import OcrLine

logger = logging.getLogger(__name__)

# 文字检测与识别模型。显式写出来是为了结果可复现：paddleocr 升级后默认模型可能变化。
# 这是 PaddleOCR 3.8 对中文的默认组合，精度优先、速度中等；追求速度可换 PP-OCRv5 的 mobile 系列。
TEXT_DETECTION_MODEL = "PP-OCRv6_medium_det"
TEXT_RECOGNITION_MODEL = "PP-OCRv6_medium_rec"

MODEL_NAME = f"{TEXT_DETECTION_MODEL}+{TEXT_RECOGNITION_MODEL}"

# 低于这个置信度的行标记为「可能识别有误」，由后端提示教师人工核对
LOW_CONFIDENCE_THRESHOLD = 0.85


class OcrUnavailableError(RuntimeError):
    """模型未就绪：依赖没装、模型文件下载失败或加载出错。"""


class OcrEngine:
    """线程安全的单例式封装：模型只加载一次。"""

    def __init__(self) -> None:
        self._predictor = None
        self._lock = threading.Lock()
        self._error: str | None = None

    @property
    def ready(self) -> bool:
        return self._predictor is not None

    @property
    def error(self) -> str | None:
        return self._error

    def recognize(self, image_bytes: bytes) -> list[OcrLine]:
        """识别一张图片，返回按阅读顺序排列的各行。"""
        predictor = self._get_predictor()
        image = self._to_array(image_bytes)
        return self._to_lines(predictor.predict(image))

    def _get_predictor(self):
        if self._predictor is not None:
            return self._predictor
        with self._lock:
            if self._predictor is None:
                self._predictor = self._create_predictor()
                self._error = None
        return self._predictor

    def _create_predictor(self):
        # 延迟导入：这样没装 paddleocr 时服务仍然可以启动
        try:
            from paddleocr import PaddleOCR
        except ImportError as exc:
            self._error = f"未安装 paddleocr: {exc}"
            raise OcrUnavailableError(self._error) from exc

        logger.info("正在加载 OCR 模型，首次需要几秒到几十秒")
        try:
            # 作文是手机竖拍的单一页面，用不到文档方向纠正和去弯曲，关掉可以少加载两个模型。
            # 指定了模型名后 lang 参数会被忽略，所以这里不传。
            predictor = PaddleOCR(
                text_detection_model_name=TEXT_DETECTION_MODEL,
                text_recognition_model_name=TEXT_RECOGNITION_MODEL,
                use_doc_orientation_classify=False,
                use_doc_unwarping=False,
                use_textline_orientation=False,
            )
        except Exception as exc:
            self._error = f"OCR 模型加载失败: {exc}"
            logger.exception("OCR 模型加载失败")
            raise OcrUnavailableError(self._error) from exc
        logger.info("OCR 模型加载完成")
        return predictor

    @staticmethod
    def _to_array(image_bytes: bytes):
        """把图片字节解码成 PaddleOCR 需要的 numpy 数组。"""
        try:
            import numpy as np
            from PIL import Image
        except ImportError as exc:
            raise OcrUnavailableError(f"缺少图像处理依赖（numpy / Pillow）: {exc}") from exc

        try:
            with Image.open(io.BytesIO(image_bytes)) as image:
                rgb = np.array(image.convert("RGB"))
        except Exception as exc:
            raise ValueError("无法解析图片，请确认上传的是 jpg / png 等常见图片格式") from exc
        # PaddleOCR 按 OpenCV 的惯例使用 BGR 通道顺序
        return rgb[:, :, ::-1]

    @staticmethod
    def _to_lines(results) -> list[OcrLine]:
        """把 PaddleOCR 的返回结果整理成 OcrLine 列表。"""
        lines: list[OcrLine] = []
        for result in results:
            data = result.json["res"]
            texts = data["rec_texts"]
            scores = data["rec_scores"]
            polygons = data.get("rec_polys") or data.get("dt_polys") or []
            for text, score, polygon in zip(texts, scores, polygons):
                lines.append(
                    OcrLine(
                        text=text,
                        confidence=round(float(score), 4),
                        box=[[int(point[0]), int(point[1])] for point in polygon],
                    )
                )
        return lines
