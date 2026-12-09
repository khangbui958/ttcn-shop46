"""Hợp đồng API với TV3: mọi phản hồi đều có đúng 4 trường.
categoryName, confidence = null khi lỗi hoặc không nhận diện được.
confidence thang 0-1, làm tròn 2 chữ số.
"""
from typing import List, Optional
from pydantic import BaseModel, Field


class Detection(BaseModel):
    """Dùng nội bộ giữa yolo_service và main, không trả ra ngoài."""
    categoryName: str
    confidence: float = Field(..., ge=0, le=1)
    box: List[float] = Field(..., description="[x1, y1, x2, y2] theo pixel")


class PredictResponse(BaseModel):
    status: str = Field(..., examples=["success"])  # success | no_detection | error
    message: str = Field(..., examples=["Nhận diện thành công"])
    categoryName: Optional[str] = Field(None, examples=["t_shirt"])
    confidence: Optional[float] = Field(None, ge=0, le=1, examples=[0.91])