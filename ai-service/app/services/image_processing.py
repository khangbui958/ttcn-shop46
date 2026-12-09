"""Kiểm tra và tiền xử lý ảnh đầu vào."""
import io

from PIL import Image, UnidentifiedImageError

from app import config

MSG_BAD_FORMAT = "Chỉ nhận ảnh jpg, jpeg, png hoặc webp"
MSG_EMPTY = "Thiếu file ảnh"
MSG_TOO_LARGE = f"Ảnh vượt quá {config.MAX_FILE_MB:g}MB"
MSG_CORRUPT = "Không đọc được ảnh"


class ImageError(Exception):
    """Lỗi ảnh đầu vào. http_status dùng để trả mã lỗi cho Website."""

    def __init__(self, http_status: int, message: str):
        super().__init__(message)
        self.http_status = http_status
        self.message = message


def load_image(data: bytes, content_type: str | None) -> Image.Image:
    """Kiểm tra ảnh hợp lệ rồi trả về ảnh PIL (RGB)."""
    if content_type not in config.ALLOWED_CONTENT_TYPES:
        raise ImageError(400, MSG_BAD_FORMAT)
    if not data:
        raise ImageError(400, MSG_EMPTY)
    if len(data) > config.MAX_FILE_BYTES:
        raise ImageError(413, MSG_TOO_LARGE)

    try:
        # verify() kiểm tra file có đúng là ảnh; phải mở lại sau khi verify
        probe = Image.open(io.BytesIO(data))
        probe.verify()
        img = Image.open(io.BytesIO(data))
        if img.format not in config.ALLOWED_FORMATS:
            raise ImageError(400, MSG_BAD_FORMAT)
        img.load()
    except ImageError:
        raise
    except (UnidentifiedImageError, OSError, ValueError, Image.DecompressionBombError):
        raise ImageError(400, MSG_CORRUPT)

    # Chuyển về RGB (bỏ kênh alpha, ảnh xám -> 3 kênh)
    return img.convert("RGB")