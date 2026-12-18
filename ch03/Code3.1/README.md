# Code 3.1: Giao tiếp qua Pipe (hai luồng, rồi hai tiến trình)

Hai cửa sổ Swing trao đổi chuỗi qua một cặp `PipedOutputStream`, `PipedInputStream`: cửa sổ P1 ghi, cửa sổ P2 đọc. Thư mục có thêm bản sửa, một chương trình đo không giao diện và một chương trình hai tiến trình thật giao tiếp qua ống của hệ điều hành. Tương ứng **Chương 3, mục 3.2 Cầu nối: giao tiếp cục bộ qua Pipe** (3.2.1 đến 3.2.3) của giáo trình (Mã nguồn 3.1, 3.2, 3.3, 3.4, 3.5).

## Các tệp
Mọi lớp nằm trong gói `GiaoTiep2TienTrinh`.

| Tệp | Vai trò |
|---|---|
| `MainProgram.java` | Code mẫu dùng trên lớp: tạo cặp ống và hai cửa sổ (Mã nguồn 3.1). |
| `P1.java` | Code mẫu: cửa sổ ghi, mỗi lần bấm nút `Send` ghi một chuỗi vào ống (Mã nguồn 3.2). |
| `P2.java` | Code mẫu: cửa sổ đọc, một luồng đọc ống liên tục và cập nhật nhãn (Mã nguồn 3.3). Giữ nguyên lỗi để phân tích. |
| `P2Sua.java` | Bản sửa của `P2` do giáo trình viết (Mã nguồn 3.4). |
| `MainProgramSua.java` | Chạy `P1` cùng `P2Sua`, dựng cửa sổ trên luồng giao diện (EDT). |
| `PipeDo.java` | Chương trình đo do giáo trình viết: lõi của Code 3.1 bỏ giao diện, bốn phép đo và tự kiểm. |
| `HaiTienTrinh.java` | Chương trình do giáo trình viết: hai tiến trình thật (hai JVM, hai PID) trao đổi tin qua stdin, stdout (Mã nguồn 3.5). |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). `MainProgram`, `MainProgramSua` cần **máy có màn hình** (Swing). `PipeDo`, `HaiTienTrinh` chạy trên dòng lệnh, không cần màn hình, không cần mạng.

## Biên dịch
Chạy từ trong thư mục này (giống nhau trên macOS, Linux và Windows). Các tệp khai báo `package GiaoTiep2TienTrinh` nhưng đặt phẳng trong thư mục; `-d out` sẽ tự tạo `out/GiaoTiep2TienTrinh/`:
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```
Dùng Eclipse hay IntelliJ thì chép các tệp vào thư mục gói `src/GiaoTiep2TienTrinh/`.

## Chạy
Tên lớp phải ghi kèm tên gói.
```bash
# 1. Code mẫu có giao diện (cần màn hình): bấm Send vài lần
java -cp out GiaoTiep2TienTrinh.MainProgram

# 2. Bản sửa có giao diện
java -cp out GiaoTiep2TienTrinh.MainProgramSua

# 3. Bốn phép đo không giao diện (mất khoảng 3 giây)
java -Djava.awt.headless=true -cp out GiaoTiep2TienTrinh.PipeDo

# 4. Hai tiến trình thật, gửi n tin (mặc định 3)
java -cp out GiaoTiep2TienTrinh.HaiTienTrinh 3
```
`PipeDo --tex` ghi thêm `so-pipe.tex` và `so-maythat-pipe.tex` vào thư mục hiện tại để dựng sách; sinh viên không cần.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Số tin của `HaiTienTrinh` | 3 | đối số đầu tiên |
| `--tex` của `PipeDo` | tắt | đối số đầu tiên |
| Đối số `con` của `HaiTienTrinh` | | chỉ dùng nội bộ: tiến trình cha tự khởi động tiến trình con với đối số này, không gõ tay |

## Kết quả mong đợi
`MainProgram` (theo sách): hai cửa sổ "Tien Trinh 1" và "Tien Trinh 2"; bấm `Send` thì nhãn của cửa sổ 2 đổi thành chuỗi vừa gửi. Công cụ quản lý tiến trình (`jps`, Activity Monitor, Task Manager) chỉ thấy **một** tiến trình Java (`jps` liệt kê thêm chính nó); đóng một cửa sổ thì cả hai biến mất.

Đầu ra thật của `PipeDo` (PID và số ngoại lệ khác nhau mỗi lần chạy):
```
PID cua luong P1 = 70262, cua luong P2 = 70262
kiem hai luong cung mot PID (mot tien trinh): DAT
writeUTF("Toi 42 tuoi!"): 12 ky tu, 14 byte
writeUTF("Tôi 42 tuổi!"): 12 ky tu, 17 byte
P1 ghi xong 73 tin (1022 byte) roi bi chan; trong pipe co 1024 byte; P2 doc du 100 tin, P1 ket thuc: true
Code 3.1 (ban lop): doc 1 tin, nuot 101830 ngoai le trong 100 ms, loi dau: Write end dead
ban sua: doc 1 tin, 1 ngoai le roi thoat, loi: Write end dead
PipeDo: tat ca phep tu kiem DAT
```
Đầu ra thật của `HaiTienTrinh 3`:
```
PID cha = 70266, PID con = 70267
cha nhan: PID 70267 nhan: Toi 99 tuoi!
cha nhan: PID 70267 nhan: Toi 50 tuoi!
cha nhan: PID 70267 nhan: Toi 97 tuoi!
kiem hai tien trinh, hai PID, 3 tin: DAT
```

## Điểm cần chú ý khi đọc code
- Tên gói là "GiaoTiep2TienTrinh" nhưng code mẫu tạo **hai luồng trong một tiến trình** (cùng PID), không phải hai tiến trình; `HaiTienTrinh` mới là hai tiến trình thật (mục 3.2.2, 3.2.3).
- `P2.run()` gọi `l.setText(...)` ngoài luồng giao diện (EDT); bản sửa `P2Sua` dùng `SwingUtilities.invokeLater`.
- `P2` có `catch` rỗng trong `while (true)`: khi luồng ghi đã kết thúc, vòng lặp nuốt hàng chục nghìn ngoại lệ `Write end dead` mỗi 100 ms và chiếm trọn một lõi CPU; `P2Sua` thoát sau lỗi đầu tiên.
- Ống có sức chứa 1024 byte: P2 chưa đọc thì P1 ghi tới tin thứ 73 rồi bị chặn. Trong code mẫu P1 ghi trên EDT nên cửa sổ sẽ đứng hình (điều khiển luồng, giống cửa sổ nhận của TCP).
- `HaiTienTrinh`: bỏ dòng `dos.flush()` ở tiến trình cha thì hai tiến trình chờ nhau mãi (thực nghiệm mục 3.7).
