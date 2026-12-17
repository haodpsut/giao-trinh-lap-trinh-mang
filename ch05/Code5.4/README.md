# Code 5.4: phát trực tiếp màn hình qua TCP, trường hợp 1 (không tối ưu)

Server chụp toàn màn hình bằng `Robot`, nén JPEG và gửi liên tục từng khung (3 byte độ dài + ảnh) cho mỗi client; client đọc khung và vẽ ngay trong `paint()`. Tương ứng **Chương 5, mục 5.7.1 Trường hợp 1: truyền không tối ưu (Code 5.4)** của giáo trình (Mã nguồn 5.11, 5.12).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServer.java` | Code mẫu dùng trên lớp: server, lớp `Xuly` phát cho một client (Mã nguồn 5.11) |
| `ScreenClient.java` | Code mẫu: client Swing, đọc mạng trong `paint()` (Mã nguồn 5.12) |
| `KhungDoDai.java` | Hai cách ghi độ dài khung: 3 byte cơ số 100 (code mẫu) và 4 byte nhị phân |
| `AnhTongHop.java`, `LuongHam.java` | Lớp phụ của chương trình đo: ảnh tổng hợp thay ảnh chụp, giả lập băng thông |
| `DoPhatManHinh.java` | Chương trình đo do giáo trình viết thêm, so sánh cả ba trường hợp 5.4, 5.5, 5.6 |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Server cần máy có màn hình thật: trên macOS phải cấp quyền **Screen Recording** cho chương trình chạy Java (System Settings, Privacy & Security, Screen Recording: thêm Terminal hoặc IDE, rồi mở lại nó), nếu không ảnh chụp chỉ có hình nền; trên Linux cần phiên đồ hoạ. Client cần màn hình (Swing).

## Biên dịch
Bộ code mẫu (server, client) biên dịch độc lập:
```bash
javac --release 14 -encoding UTF-8 -d out ScreenServer.java ScreenClient.java
```
`DoPhatManHinh` dùng lớp của Code 5.5 và Code 5.6 nên phải biên dịch kèm hai thư mục bên cạnh (Windows: `..\Code5.5\*.java ..\Code5.6\*.java`):
```bash
javac --release 14 -encoding UTF-8 -d out *.java ../Code5.5/*.java ../Code5.6/*.java
```

## Chạy
**Trên một máy** (hai cửa sổ dòng lệnh, server trước):
```bash
java -cp out Buoi07.ScreenServer 5555
java -cp out Buoi07.ScreenClient localhost 5555
```
**Hai máy trong cùng mạng LAN:** máy A (màn hình được phát) chạy `ScreenServer`; tìm IP của A bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS) hoặc `ip addr` (Linux). Máy B chạy `java -cp out Buoi07.ScreenClient <IP của A> 5555`. Tường lửa của A phải cho phép TCP cổng 5555 chiều vào (Windows: "Allow access" cho mạng Private). Client gốc nuốt lỗi kết nối: sai IP thì cửa sổ trắng, không báo gì.

**Chương trình đo** (không cần màn hình, dùng ảnh tổng hợp 1280 x 720, khoảng 20 giây):
```bash
java -Djava.awt.headless=true -cp out Buoi07.DoPhatManHinh
```

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server | 5555 | đối số 1 của `ScreenServer` |
| Máy / cổng (client) | `localhost` / 5555 | đối số 1, 2 của `ScreenClient` |
| Nghỉ giữa hai khung | 10 ms | `Thread.sleep(10)` trong `ScreenServer.java` |
| Lề quanh ảnh, cỡ cửa sổ | 50 px, 500 x 400 | biến `off`, `setSize` trong `ScreenClient.java` |

## Kết quả mong đợi
Cửa sổ "Share Screen" hiện màn hình của máy server, thu nhỏ; cửa sổ dòng lệnh của client in liên tục `Client:<số byte của khung>`. Cửa sổ client khó kéo và chậm phản hồi vì mạng được đọc trên luồng giao diện. Đầu ra thật của `DoPhatManHinh` (rút gọn; thời gian và fps đo được thay đổi theo máy):
```
do dai 2559999 -> (99,99,255) doc lai 2559999 dung; 4 byte 00 27 0F FF
do dai 2560000 -> (0,0,0) doc lai 0 SAI; 4 byte 00 27 10 00
kiem tieu de 3 byte dung khi < 2560000, sai tu 2560000: DAT
TH1: TB 111548 B, max 114973 B, ma hoa 12.2 ms, PSNR 35.6 dB, fps @2M 2.2, @8M 9.0
TH2 @2M: TB 21213 B, fps do 8.9, PSNR 21.3, muc cuoi 3
TH3 q0.6: TB 10355 B, khoa 180417, trung vi khac 3957, PSNR 34.0, fps @2M 24.1
kiem TH3 nho hon TH1 > 3 lan, PSNR > 30 dB, TH2 @2M nhanh gap doi TH1: DAT
```

## Điểm cần chú ý khi đọc code
- Độ dài khung ghi bằng 3 byte "cơ số 100": chỉ đúng khi khung dưới 2 560 000 byte (`KhungDoDai.java`, mục 5.7.1); cách chuẩn là `writeInt`.
- Client đọc mạng trong `paint()`, tức trên luồng giao diện (EDT), rồi tự gọi `repaint()`: giao diện bị khoá trong lúc chờ khung.
- Server ghi từng byte qua `BufferedOutputStream` và tạo `Robot` mới cho mỗi khung.
- Cả khung JPEG được gửi mỗi lần dù màn hình gần như đứng yên; Code 5.5 và 5.6 là hai hướng tối ưu.
