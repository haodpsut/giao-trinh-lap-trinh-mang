# Code 1.1: Bài toán chia sẻ video (băng thông)

Chương trình giải bài toán chia sẻ video: phim dung lượng S MB, xem hết trong T phút, đường truyền của máy chủ B Mbps; tính thời gian tải trọn phim, số người xem cùng lúc tối đa và số lượt xem tối đa trong một ngày (theo hai cách hiểu đề bài). Tương ứng **Chương 1, mục 1.5.3 Bài toán chia sẻ video** của giáo trình (Mã nguồn 1.1).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `BangThong.java` | Chương trình do giáo trình viết thêm (không thuộc bộ code mẫu trên lớp). Mỗi hàm ứng với một dòng của thuật toán trong sách; tùy chọn `--tex` sinh số liệu cho sách. |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần mạng, không cần màn hình đồ họa.

## Biên dịch
Chạy từ trong thư mục này (lệnh giống nhau trên macOS, Linux và Windows):
```bash
javac --release 14 -encoding UTF-8 -d out BangThong.java
```

## Chạy
```bash
# bài mặc định của sách: phim 5 MB, xem 5 phút, đường 1 Mbps
java -cp out BangThong

# tham số khác: java -cp out BangThong [MB] [phút] [Mbps]
java -cp out BangThong 700 90 20

# thêm phép tự kiểm với lời giải tính tay và ghi số liệu cho sách
java -cp out BangThong --tex
```
Với `--tex`, chương trình ghi hai tệp `so-bangthong.tex` và `bangthong.dat` vào **thư mục hiện tại** (ghi đè nếu đã có). Phép tự kiểm chỉ có nghĩa với bộ tham số mặc định 5 5 1; với tham số khác nó báo `HONG` và không ghi tệp nào.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Dung lượng phim (MB) | 5 | đối số thứ nhất |
| Thời gian xem (phút) | 5 | đối số thứ hai |
| Băng thông đường truyền (Mbps) | 1 | đối số thứ ba |
| `--tex` | tắt | đặt làm đối số đầu tiên, các số theo sau (vd `--tex 5 5 1`) |

Quy ước cố định trong code: 1 Mbps = 10^6 bit/s; 1 MB tính theo cả hai quy ước 10^6 byte và 2^20 byte (hằng `MB_THAP_PHAN`, `MB_NHI_PHAN`).

## Kết quả mong đợi
Đầu ra thật của `java -cp out BangThong` (rút gọn):
```
phim 5.0 MB, xem 5.0 phut, duong 1.00 Mbps
== quy uoc thap phan (1 MB = 10^6 byte)
dung luong       = 40000000 bit
(1) thoi gian tai = 40.00 s
toc do phim      = 133.3 kbit/s
(2) cung luc      = 7 nguoi (ti so 7.500)
(3a) tai tron     = 2160 luot/ngay
(3b) phat luong   = 2016 luot/ngay (288 khe x 7 kenh)
== quy uoc nhi phan (1 MB = 2^20 byte)
...
(1) thoi gian tai = 41.94 s
(2) cung luc      = 7 nguoi (ti so 7.153)
(3a) tai tron     = 2059 luot/ngay
```
Với `700 90 20`: tải trọn 280 s, cùng lúc 19 người (quy ước thập phân), 18 người (quy ước nhị phân).
Với `--tex` có thêm dòng `kiem tinh tay (40 s, 7 nguoi, 2160 va 2016 luot): DAT`.

## Điểm cần chú ý khi đọc code
- `sanXuong` cộng thêm 1e-9 trước khi làm tròn xuống, để phép chia số thực như 86400/40 không ra 2159.9999 rồi bị làm tròn thành 2159.
- Số người xem cùng lúc phải làm tròn **xuống**: nửa luồng là giật hình.
- Câu (3) có hai cách hiểu: (3a) lần lượt từng người tải trọn phim với cả đường truyền; (3b) phát luồng, mỗi lượt giữ một kênh suốt T phút. Sách giải thích vì sao hai số khác nhau (mục 1.5.3).
- Quy ước MB thập phân và nhị phân cho kết quả lệch nhau vài phần trăm; chương trình in cả hai để thấy khi nào chênh lệch đổi được đáp số.
