"""AI Service Nhóm 46 - FastAPI.

Chạy:  uvicorn app.main:app --host 0.0.0.0 --port 8000
Swagger UI: http://localhost:8000/docs
"""
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, File, UploadFile
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.schemas import PredictResponse
from app.services.image_processing import ImageError, load_image
from app.services.yolo_service import service

logging.basicConfig(level=logging.INFO)


@asynccontextmanager
async def lifespan(app: FastAPI):
    service.load()
    yield


app = FastAPI(title="Nhom46 AI Service", version="1.0.0", lifespan=lifespan)


def error_response(http_status: int, message: str) -> JSONResponse:
    body = PredictResponse(status="error", message=message,
                           categoryName=None, confidence=None)
    return JSONResponse(status_code=http_status, content=body.model_dump())


@app.exception_handler(RequestValidationError)
async def validation_handler(request, exc):
    # Thiếu file hoặc sai tên khóa file
    return error_response(400, "Thiếu file ảnh")


@app.exception_handler(StarletteHTTPException)
async def http_handler(request, exc):
    # 404, 405... cũng trả đúng định dạng 4 trường
    return error_response(exc.status_code, "Yêu cầu không hợp lệ")


@app.get("/health")
def health():
    return {"status": "ok", "mockMode": service.mock}


@app.post("/api/v1/predict", response_model=PredictResponse)
async def predict(file: UploadFile = File(...)):
    """Nhận 1 ảnh (multipart, trường 'file'), trả loại trang phục + độ tin cậy."""
    data = await file.read()
    try:
        img = load_image(data, file.content_type)
    except ImageError as e:
        return error_response(e.http_status, e.message)

    try:
        detections = service.predict(img)
    except Exception:
        logging.exception("Lỗi khi chạy mô hình")
        return error_response(500, "Lỗi hệ thống, vui lòng thử lại")

    if not detections:
        return PredictResponse(status="no_detection",
                               message="Không nhận diện được trang phục trong ảnh",
                               categoryName=None, confidence=None)

    top = max(detections, key=lambda d: d.confidence)
    msg = "Nhận diện thành công" if not service.mock \
        else "Kết quả mô phỏng (mock), chưa dùng mô hình thật"
    return PredictResponse(status="success", message=msg,
                           categoryName=top.categoryName,
                           confidence=round(top.confidence, 2))