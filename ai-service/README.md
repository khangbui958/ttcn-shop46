# AI Service - Nhóm 46 (TV5)

Nhận 1 ảnh, nhận diện loại trang phục bằng YOLOv8, trả JSON.
4 class: `jacket`(0), `pants`(1), `shirt`(2), `t_shirt`(3).

## Chạy

```
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

- Địa chỉ: http://localhost:8000  |  Swagger UI: http://localhost:8000/docs
- Đặt trọng số tại `weights/best.pt`. Chưa có file này thì dịch vụ tự chạy
  **chế độ giả** (luôn trả `t_shirt`, 0.91) để thử API; `GET /health` cho biết `mockMode`.

## API

`POST /api/v1/predict` - multipart/form-data, trường `file` (JPG/PNG/WEBP, tối đa 5 MB)

Thành công (HTTP 200):
```json
{
  "categoryName": "t_shirt",
  "confidence": 0.91,
  "detections": [{"categoryName": "t_shirt", "confidence": 0.91, "box": [30.0, 20.0, 270.0, 180.0]}],
  "message": "Prediction successful",
  "status": "success"
}
```

Không nhận diện được món nào (HTTP 200): `categoryName: null`, `status: "no_detection"`.

Lỗi: body cùng dạng, `status: "error"`, `categoryName: null`.

| HTTP | Nguyên nhân |
|---|---|
| 400 | Thiếu trường `file`, file rỗng, ảnh hỏng |
| 413 | File vượt 5 MB |
| 415 | Không phải JPG/PNG/WEBP |
| 500 | Lỗi khi chạy mô hình |

- `confidence` dùng thang 0-1.
- `categoryName` là tên class chuẩn, Website giữ nguyên khi lọc.

## Cấu hình
Xem `.env.example` (đường dẫn mô hình, ngưỡng tin cậy, giới hạn dung lượng, chế độ giả).
