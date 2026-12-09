"""Nạp YOLOv8 và dự đoán.

- Nếu có weights/best.pt: dùng mô hình thật.
- Nếu không có (hoặc FORCE_MOCK=1): chế độ giả, trả kết quả mẫu để
  TV3 thử API trước khi mô hình huấn luyện xong.
"""
import logging
from typing import List

from PIL import Image

from app import config
from app.schemas import Detection

log = logging.getLogger("ai-service")


class YoloService:
    def __init__(self) -> None:
        self.model = None
        self.mock = True

    def load(self) -> None:
        if config.FORCE_MOCK:
            log.warning("FORCE_MOCK=1: dùng kết quả giả")
            return
        if not config.MODEL_PATH.exists():
            log.warning("Không thấy %s: chạy chế độ GIẢ", config.MODEL_PATH)
            return
        from ultralytics import YOLO  # import trễ để chế độ giả không cần torch

        self.model = YOLO(str(config.MODEL_PATH))
        self.mock = False
        log.info("Đã nạp mô hình: %s", config.MODEL_PATH)

    def predict(self, img: Image.Image) -> List[Detection]:
        """Trả danh sách phát hiện, sắp theo độ tin cậy giảm dần."""
        if self.mock:
            w, h = img.size
            return [Detection(categoryName="t_shirt", confidence=0.91,
                              box=[w * 0.1, h * 0.1, w * 0.9, h * 0.9])]

        results = self.model.predict(
            source=img, conf=config.CONF_THRESHOLD, imgsz=config.IMG_SIZE,
            max_det=config.MAX_DETECTIONS, verbose=False,
        )
        detections: List[Detection] = []
        for box in results[0].boxes:
            name = self.model.names[int(box.cls)]
            if name not in config.CLASS_NAMES:
                log.error("Class lạ từ mô hình: %s (kiểm tra data.yaml)", name)
                continue
            detections.append(Detection(
                categoryName=name,
                confidence=round(float(box.conf), 4),
                box=[round(float(v), 1) for v in box.xyxy[0].tolist()],
            ))
        detections.sort(key=lambda d: d.confidence, reverse=True)
        return detections


service = YoloService()
