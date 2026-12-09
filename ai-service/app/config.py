"""Cấu hình AI Service - Nhóm 46.

Giá trị mặc định chạy được ngay; muốn đổi thì đặt biến môi trường
(xem .env.example). Không để mật khẩu/khóa bí mật trong file này.
"""
import os
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent

# 4 class chuẩn - KHÔNG đổi thứ tự/ID (khớp dataset/data.yaml)
CLASS_NAMES = ["jacket", "pants", "shirt", "t_shirt"]

# Mô hình
MODEL_PATH = Path(os.getenv("MODEL_PATH", BASE_DIR / "weights" / "best.pt"))
CONF_THRESHOLD = float(os.getenv("CONF_THRESHOLD", "0.25"))
IMG_SIZE = int(os.getenv("IMG_SIZE", "640"))
MAX_DETECTIONS = int(os.getenv("MAX_DETECTIONS", "5"))

# Chế độ giả: =1 thì luôn trả kết quả mẫu (để TV3 thử API khi chưa có mô hình)
# Nếu không có best.pt, dịch vụ tự chuyển sang chế độ giả.
FORCE_MOCK = os.getenv("FORCE_MOCK", "0") == "1"

# Giới hạn ảnh tải lên (cần khớp quy định chung của nhóm)
MAX_FILE_MB = float(os.getenv("MAX_FILE_MB", "5"))
MAX_FILE_BYTES = int(MAX_FILE_MB * 1024 * 1024)
ALLOWED_CONTENT_TYPES = {"image/jpeg", "image/png", "image/webp"}
ALLOWED_FORMATS = {"JPEG", "PNG", "WEBP"}
