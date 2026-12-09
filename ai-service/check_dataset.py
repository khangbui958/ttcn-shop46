"""Kiểm tra dataset YOLO của Nhóm 46 (chạy trước khi huấn luyện).

Cách chạy:
    python check_dataset.py /duong/dan/dataset/splits
Kiểm tra: ảnh có nhãn, nhãn có ảnh, class_id hợp lệ (0-3), toạ độ 0-1,
ảnh trùng giữa các tập, thống kê số ảnh/số khung theo class.
"""
import sys
import hashlib
from pathlib import Path
from collections import Counter

NAMES = ["jacket", "pants", "shirt", "t_shirt"]
IMG_EXT = {".jpg", ".jpeg", ".png", ".webp"}


def md5(p: Path) -> str:
    return hashlib.md5(p.read_bytes()).hexdigest()


def main(root: str) -> None:
    root = Path(root)
    problems = []
    hashes = {}  # md5 -> (split, file)
    for split in ["train", "val", "test"]:
        img_dir, lbl_dir = root / split / "images", root / split / "labels"
        if not img_dir.exists() or not lbl_dir.exists():
            problems.append(f"[{split}] thiếu thư mục images/labels")
            continue
        imgs = [p for p in img_dir.iterdir() if p.suffix.lower() in IMG_EXT]
        per_class = Counter()
        img_per_class = Counter()
        for img in imgs:
            h = md5(img)
            if h in hashes:
                problems.append(f"[{split}] ảnh trùng với {hashes[h]}: {img.name}")
            else:
                hashes[h] = f"{split}/{img.name}"
            lbl = lbl_dir / (img.stem + ".txt")
            if not lbl.exists():
                problems.append(f"[{split}] ảnh thiếu nhãn: {img.name}")
                continue
            seen = set()
            for i, line in enumerate(lbl.read_text().splitlines(), 1):
                if not line.strip():
                    continue
                parts = line.split()
                try:
                    cid = int(parts[0])
                    vals = [float(x) for x in parts[1:5]]
                    assert len(parts) == 5
                except Exception:
                    problems.append(f"[{split}] {lbl.name}:{i} sai định dạng")
                    continue
                if not 0 <= cid < len(NAMES):
                    problems.append(f"[{split}] {lbl.name}:{i} class_id {cid} ngoài 0-3")
                    continue
                if any(v < 0 or v > 1 for v in vals):
                    problems.append(f"[{split}] {lbl.name}:{i} toạ độ ngoài 0-1")
                per_class[cid] += 1
                seen.add(cid)
            for c in seen:
                img_per_class[c] += 1
        stems = {p.stem for p in imgs}
        for lbl in lbl_dir.glob("*.txt"):
            if lbl.stem not in stems:
                problems.append(f"[{split}] nhãn thiếu ảnh: {lbl.name}")
        print(f"\n== {split}: {len(imgs)} ảnh ==")
        for cid in sorted(per_class):
            print(f"  {cid:>2} {NAMES[cid]:<9} {img_per_class[cid]:>4} ảnh, {per_class[cid]:>4} khung")

    print("\n== KẾT QUẢ ==")
    if problems:
        print(f"Có {len(problems)} vấn đề:")
        for p in problems[:100]:
            print(" -", p)
    else:
        print("OK: không phát hiện lỗi.")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Dùng: python check_dataset.py <đường dẫn dataset/splits>")
    main(sys.argv[1])
