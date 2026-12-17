# Code 2.1: Kiểm tra lỗi bằng bit chẵn lẻ và khối chẵn lẻ

Chương trình cài đặt bit chẵn lẻ và khối chẵn lẻ r x c ở tầng liên kết dữ liệu: tạo, kiểm, sửa khối; đếm vét cạn các mẫu lỗi lọt qua; tính xác suất phát hiện lỗi theo hai mô hình (công thức và mô phỏng Monte Carlo); đối chiếu với CRC-32 của Ethernet. Tương ứng **Chương 2, mục 2.4 Kiểm tra lỗi ở tầng liên kết dữ liệu** (chính là 2.4.5 Thuật toán và chương trình) của giáo trình (Mã nguồn 2.1, 2.2, 2.3).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ChanLe.java` | Chương trình do giáo trình viết thêm (không thuộc bộ code mẫu trên lớp). Lời giải hai bài tập slide về bit chẵn lẻ và khối chẵn lẻ, kèm phép tự kiểm và phần sinh số liệu, bảng, hình cho sách (`--tex`). |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần mạng, không cần màn hình đồ họa. Chạy mất khoảng 2 đến 3 giây (phần vét cạn duyệt tới 2^24 mẫu lỗi).

## Biên dịch
Chạy từ trong thư mục này (lệnh giống nhau trên macOS, Linux và Windows):
```bash
javac --release 14 -encoding UTF-8 -d out ChanLe.java
```

## Chạy
```bash
# in kết quả
java -cp out ChanLe

# thêm 10 phép tự kiểm và ghi số liệu, bảng, hình cho sách
java -cp out ChanLe --tex
```
Với `--tex`, chương trình ghi vào **thư mục hiện tại** (ghi đè nếu đã có) các tệp: `so-chanle.tex`, `so-hinhmoi.tex`, `bang-vidubit.tex`, `bang-somau.tex`, `bang-vetcan.tex`, `bang-mhai.tex`, `hinh-khoi.tex`, `hinh-crc.tex`, `xacsuat.dat`, `mc.dat`. Sinh viên chỉ cần đọc đầu ra màn hình; các tệp này dùng để dựng sách.

## Cấu hình
Chương trình không nhận tham số nào ngoài `--tex`. Các giá trị dưới đây là hằng số trong `ChanLe.java`, sửa trực tiếp nếu muốn thử:

| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Các khối nhỏ để vét cạn | 2x3, 3x3, 3x4, 4x4, 4x5, 3x7, 4x6 | mảng `coKhoi` trong `main` |
| Hạt gieo Monte Carlo | `2026 + t` (kết quả lặp lại được) | lời gọi `monteCarlo(p, soLan, 2026 + t)` trong `main` |
| Đa thức CRC-32 | `0x04C11DB7` | hằng `DA_THUC` |

Khối chính 4 x 8 (dữ liệu 3 x 7) được ghi ở nhiều chỗ trong `main`, không phải một tham số duy nhất.

## Kết quả mong đợi
Đầu ra thật của `java -cp out ChanLe` (rút gọn):
```
bit chan le 7+1: 255 mau loi, lot 127, phat hien 128, M1 phat hien = 0.50196
khoi 4x8: mau lot khac khong = 2097151, M1 phat hien = 0.99951172, a4 = 168, a6 = 1344, a8 = 12796
vet can 2x3: lot 4 (cong thuc 4), nho nhat 4 bit, 4 bit lot 3 (cong thuc 3)
...
vet can 4x6: lot 32768 (cong thuc 32768), nho nhat 4 bit, 4 bit lot 90 (cong thuc 90)
loi 1 bit: 32 mau, phat hien 32, sua dung 32, sua sai 0
loi 2 bit: 496 mau, phat hien 496, sua dung 0, sua sai 0
loi 3 bit: 4960 mau, phat hien 4960, sua dung 0, sua sai 672
p=0.100: bit lot|loi 2.6938e-01 (MC 2.7014e-01), khoi lot|loi 1.0116e-03 (MC 1.0179e-03)
...
CRC-32("123456789") = CBF43926 (java.util.zip CBF43926); khung 12144 bit: lot 2 bit 0, lot 3 bit 0
```
Với `--tex` có thêm 10 dòng `kiem ...: DAT` và danh sách tệp đã ghi.

## Điểm cần chú ý khi đọc code
- Khối r x c lưu trong một số `long`, ô (i, j) là bit thứ `i*c + j`; lật một ô chỉ là một phép XOR. `hangLe`, `cotLe` trả về mặt nạ các hàng, cột lẻ.
- Mẫu lỗi lọt qua không phụ thuộc dữ liệu gửi, nên vét cạn chỉ cần đếm các mẫu `e` mà `kiemKhoi(e)` trả về đúng; kết quả khớp công thức 2^((r-1)(c-1)) (mục 2.4.4).
- Lỗi 3 bit luôn được phát hiện nhưng có thể bị "sửa sai" (672 mẫu với khối 4 x 8): khối chẵn lẻ chỉ sửa đúng khi có đúng một bit lỗi.
- Hai mô hình xác suất: M1 mọi mẫu lỗi khác không đồng khả năng; M2 mỗi bit lỗi độc lập với xác suất p. Tại p = 1/2 hai mô hình trùng nhau.
- Phần CRC-32 tính từng bit và đối chiếu với `java.util.zip.CRC32` (mục 2.4.6).
