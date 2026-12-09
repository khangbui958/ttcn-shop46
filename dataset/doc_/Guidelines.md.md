# QUY TAC THONG NHAT CLASS & GAN NHAN DATASET - NHOM 46

## 1. Danh sach 4 class chuan (`data.yaml`) 
Ten class viet thuong, khong dau cach, dung dau gach duoi (`_`), giu co dinh thu tu Class ID tu `0` den `3`:

 Class ID, Ten class chuan, Ten tieng Viet, Quy tac nhan dien 
 `0`, `jacket` , Ao khoac | Ao khoac mac ngoai (khong tinh ao len chui dau, cardigan, hoodie) 
`1`, `pants` , Quan dai | Quan mac phan than duoi, chieu dai qua dau goi 
 `2`, `shirt`, Ao so mi | Ao kieu so mi, thuong co co ao va hang cuc phia truoc 
  `3` , `t_shirt`, Ao thun | Ao chat lieu/kieu ao thun co tron hoac co tim (khong gop vao `shirt`) 

## 2. Quy tac ve khung bao (Bounding Box) tren Roboflow
- **Do sat khung:** Keo khung om sat vien trang phuc, khong cat mat phan co, tay ao hay ong quan, nhung khong lay thua qua nhieu nen xung quanh.
- **Anh co nhieu mon do:** Neu anh co ca ao va quan thuoc 4 class tren (vi du nguoi mac `t_shirt` va `pants`), phai gan nhan day du ca 2 mon.
- **Anh loi / khong ro:** Anh qua mo, thieu sang, bi vat can che khuat hoac kho phan biet loai trang phuc thi loai bo ngay, khong doan bua.
- **Tranh mau nhap nhang:** Khong dua ao hoodie co mu, ao cardigan vao `jacket`; khong dua quan short/vay vao `pants`; han che lay cac mau ao de gay nham giua `t_shirt` va `shirt`.

## 3. Quy tac quan ly du lieu & kiem tra cheo
- **Giu nguyen anh goc:** Toan bo anh thu thap ban dau luu tai `dataset/raw_images/` tren Google Drive chung, khong ghi de khi chinh sua.
- **Ghi nhan nguoi lam:** Ghi ro ten nguoi gan nhan tung lo anh de phuc vu buoc kiem tra cheo .
- **Khong trung anh giua cac tap:** Khi chia tap `train` / `val` / `test`, dam bao anh goc khong nam trung lap giua cac tap..