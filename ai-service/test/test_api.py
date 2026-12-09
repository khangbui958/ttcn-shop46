"""Thử API theo API_Contract. Chạy khi uvicorn đang chạy:
    python test/test_api.py
    python test/test_api.py http://192.168.1.5:8000   (máy khác)
"""
import io
import sys

import httpx
from PIL import Image

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8000"
URL = f"{BASE}/api/v1/predict"
KEYS = {"status", "message", "categoryName", "confidence"}
CATS = {"jacket", "pants", "shirt", "t_shirt"}


def make_image(fmt="JPEG", size=(640, 640)):
    buf = io.BytesIO()
    Image.effect_noise(size, 64).convert("RGB").save(buf, fmt)
    return buf.getvalue()


# (tên ca, files gửi lên, mã HTTP mong đợi, status mong đợi, message mong đợi hoặc None)
CASES = [
    ("Ảnh jpg hợp lệ", {"file": ("a.jpg", make_image("JPEG"), "image/jpeg")}, 200, {"success", "no_detection"}, None),
    ("Ảnh png hợp lệ", {"file": ("a.png", make_image("PNG"), "image/png")}, 200, {"success", "no_detection"}, None),
    ("Ảnh webp hợp lệ", {"file": ("a.webp", make_image("WEBP"), "image/webp")}, 200, {"success", "no_detection"}, None),
    ("Sai định dạng (.txt)", {"file": ("a.txt", b"hello", "text/plain")}, 400, {"error"}, "Chỉ nhận ảnh jpg, jpeg, png hoặc webp"),
    ("Sai định dạng (.gif)", {"file": ("a.gif", make_image("GIF"), "image/gif")}, 400, {"error"}, "Chỉ nhận ảnh jpg, jpeg, png hoặc webp"),
    ("Ảnh hỏng (đuôi .jpg)", {"file": ("a.jpg", b"khong phai anh" * 50, "image/jpeg")}, 400, {"error"}, "Không đọc được ảnh"),
    ("Sai tên khóa file", {"image": ("a.jpg", make_image(), "image/jpeg")}, 400, {"error"}, "Thiếu file ảnh"),
    ("Không gửi file", None, 400, {"error"}, "Thiếu file ảnh"),
    ("Ảnh quá 5MB", {"file": ("big.jpg", b"\xff\xd8\xff" + b"0" * (6 * 1024 * 1024), "image/jpeg")}, 413, {"error"}, "Ảnh vượt quá 5MB"),
]

fails = 0
for name, files, code, statuses, msg in CASES:
    try:
        r = httpx.post(URL, files=files, timeout=15) if files else httpx.post(URL, timeout=15)
        body = r.json()
    except Exception as e:
        print(f"[LỖI ] {name}: {e}")
        fails += 1
        continue

    problems = []
    if r.status_code != code:
        problems.append(f"mã {r.status_code} (cần {code})")
    if set(body) != KEYS:
        problems.append(f"trường {sorted(body)} (cần {sorted(KEYS)})")
    if body.get("status") not in statuses:
        problems.append(f"status={body.get('status')!r}")
    if msg and body.get("message") != msg:
        problems.append(f"message={body.get('message')!r}")
    if body.get("status") == "success":
        if body.get("categoryName") not in CATS:
            problems.append(f"categoryName={body.get('categoryName')!r}")
        c = body.get("confidence")
        if not isinstance(c, (int, float)) or not 0 <= c <= 1:
            problems.append(f"confidence={c!r}")
    elif body.get("categoryName") is not None or body.get("confidence") is not None:
        problems.append("lỗi/no_detection thì categoryName và confidence phải là null")

    if problems:
        fails += 1
        print(f"[SAI ] {name}: " + "; ".join(problems))
    else:
        print(f"[ĐẠT ] {name}")

print(f"\n{len(CASES) - fails}/{len(CASES)} ca đạt")
sys.exit(1 if fails else 0)