# Code 5.5: phát màn hình qua TCP, trường hợp 2 (tối ưu theo băng thông)

Server gửi khung JPEG có 4 byte độ dài; client trả 1 byte xác nhận sau mỗi khung, server đo thời gian tới lúc nhận xác nhận để ước lượng băng thông và chọn một trong năm mức (tỉ lệ thu nhỏ, chất lượng JPEG) cho khung sau. Tương ứng **Chương 5, mục 5.7.2 Trường hợp 2: tối ưu theo băng thông (Code 5.5)** của giáo trình (Mã nguồn 5.13, 5.14).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServerBangThong.java` | Server: nhận kết nối, chụp màn hình bằng `Robot`, hàm `maHoa` (thu nhỏ + JPEG) |
| `XulyBangThong.java` | Luồng gửi cho một client: vòng gửi theo băng thông (Mã nguồn 5.13) |
| `ScreenClientBangThong.java` | Client Swing: luồng mạng riêng, xác nhận từng khung (Mã nguồn 5.14) |

Cả ba tệp do giáo trình viết (bản tối ưu của Code 5.4). Code 5.6 dùng lại `maHoa` và `nhanKhung` của thư mục này.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Server cần màn hình thật; trên macOS cấp quyền **Screen Recording** cho Terminal hoặc IDE (System Settings, Privacy & Security), nếu không ảnh chỉ có hình nền. Client cần màn hình (Swing).

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Trên một máy** (hai cửa sổ dòng lệnh, server trước):
```bash
java -cp out Buoi07.ScreenServerBangThong 5556 10     # cổng, fps mục tiêu
java -cp out Buoi07.ScreenClientBangThong localhost 5556
```
**Hai máy trong cùng mạng LAN:** máy A (màn hình được phát) chạy server; tìm IP của A bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Máy B chạy `java -cp out Buoi07.ScreenClientBangThong <IP của A> 5556`. Mở TCP cổng 5556 chiều vào trên tường lửa của A. Client này báo lỗi ra màn hình: `Connection refused` là server chưa chạy hoặc sai cổng, treo lâu rồi `timed out` thường là tường lửa.

Muốn thấy server hạ mức, hạn băng thông máy A còn 2 Mbit/s bằng Network Link Conditioner (macOS) hoặc `tc qdisc add dev <card> root tbf rate 2mbit burst 32kbit latency 400ms` (Linux). Số đo trên đường giả lập 8 và 2 Mbit/s nằm trong `DoPhatManHinh` của thư mục `Code5.4`.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server | 5556 | đối số 1 của `ScreenServerBangThong` |
| Tốc độ khung mục tiêu | 10 khung/giây | đối số 2 của `ScreenServerBangThong` |
| Máy / cổng (client) | `localhost` / 5556 | đối số 1, 2 của `ScreenClientBangThong` |
| Năm mức (tỉ lệ, chất lượng) | 1.0/0.75, 0.75/0.7, 0.5/0.6, 0.375/0.5, 0.25/0.4 | `TI_LE`, `CHAT_LUONG` trong `XulyBangThong.java` |
| Trọng số làm trơn băng thông | 0.3 | `ALPHA` trong `XulyBangThong.java` |

## Kết quả mong đợi
Cửa sổ "Share Screen (truong hop 2)" hiện màn hình máy A, kéo cửa sổ vẫn mượt vì `paint()` không đọc mạng. Trên mạng LAN nhanh server giữ mức 0 (ảnh nét); khi băng thông thấp, ảnh nhỏ và mờ dần nhưng tốc độ khung giữ gần mức mục tiêu. Đóng cửa sổ client thì luồng gửi của server kết thúc, server vẫn chờ client khác. Số đo đối chiếu (từ `DoPhatManHinh`, ảnh tổng hợp 1280 x 720): `TH2 @8M: TB 70060 B, fps do 9.7, muc cuoi 1`; `TH2 @2M: TB 21213 B, fps do 8.9, muc cuoi 3`.

## Điểm cần chú ý khi đọc code
- Khung có 4 byte độ dài (`writeInt`) và được đọc bằng `readFully`, sửa hai lỗi khuôn của Code 5.4.
- Xác nhận 1 byte sau mỗi khung là thứ cho server đo được băng thông; giá là một vòng khứ hồi mỗi khung.
- Mạng được đọc trên luồng riêng, `paint()` chỉ vẽ ảnh mới nhất (biến `volatile anh`).
- Ước lượng băng thông làm trơn theo hàm mũ; quy tắc lên, xuống mức ở cuối vòng `for` (mục 5.7.2).
