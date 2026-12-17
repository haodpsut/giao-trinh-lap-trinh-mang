# Code 6.1: gửi một chuỗi qua UDP, nhận lại chuỗi viết hoa

Bên gửi gửi một datagram chứa chuỗi và chờ trả lời; bên nhận lặp mãi: nhận, viết hoa, gửi lại đúng địa chỉ và cổng của người gửi. Tương ứng **Chương 6, mục 6.3 Cấu trúc cơ bản: hai bên ngang hàng** (6.3.2 Code 6.1, 6.3.3 Lỗi độ dài gói với chuỗi tiếng Việt) của giáo trình (Mã nguồn 6.1, 6.2, 6.3).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `GuiUDP.java` | Code mẫu dùng trên lớp: bên gửi (Mã nguồn 6.1) |
| `NhanUDP.java` | Code mẫu: bên nhận (Mã nguồn 6.2) |
| `GuiUDPSua.java` | Bản sửa bên gửi: độ dài tính bằng byte, UTF-8, chờ có thời hạn 2 s (Mã nguồn 6.3) |
| `NhanUDPSua.java` | Bản sửa bên nhận: giải mã đúng số byte nhận được, UTF-8 |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần màn hình.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
Hai cửa sổ dòng lệnh. Bên nhận chạy trước.
```bash
# cửa sổ 1: bên nhận (đối số: cổng nhận)
java -cp out Buoi09.NhanUDP 4444
# cửa sổ 2: bên gửi (đối số: chuỗi, máy nhận, cổng nhận, cổng gửi)
java -cp out Buoi09.GuiUDP "xin chao" localhost 4444 5555
java -Dfile.encoding=UTF-8 -cp out Buoi09.GuiUDP "Đà Nẵng" localhost 4444 5555
java -Dfile.encoding=UTF-8 -cp out Buoi09.GuiUDPSua "Xin chào Việt Nam" localhost 4444 5555
```
Thay `NhanUDP` bằng `NhanUDPSua` để thử cặp đã sửa. Trên Windows, gõ `chcp 65001` trước để cửa sổ dòng lệnh hiện được tiếng Việt, và luôn thêm `-Dfile.encoding=UTF-8` (bảng mã mặc định của Java 14 trên Windows không phải UTF-8).

**Hai máy trong cùng mạng LAN:** máy B chạy `java -cp out Buoi09.NhanUDP 4444`; máy A chạy `java -cp out Buoi09.GuiUDP "xin chao" <IP của B> 4444 5555`. Tìm IP của B bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Nếu A chờ mãi, tường lửa của B đang chặn **UDP** cổng 4444 chiều vào (UDP không có thông báo "từ chối kết nối"); `GuiUDPSua` sẽ báo `SocketTimeoutException` sau 2 s thay vì treo.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Chuỗi gửi | `fdd` | đối số 1 của `GuiUDP` / `GuiUDPSua` |
| Máy nhận | `localhost` | đối số 2 của bên gửi |
| Cổng nhận | 4444 | đối số 3 của bên gửi; đối số 1 của `NhanUDP` / `NhanUDPSua` |
| Cổng gửi (cổng của chính bên gửi) | 5555 | đối số 4 của bên gửi |
| Thời hạn chờ trả lời | 2000 ms (chỉ bản sửa) | `setSoTimeout(2000)` trong `GuiUDPSua.java` |

## Kết quả mong đợi
Đầu ra thật trên localhost, bên nhận là `NhanUDP` gốc:
```
$ java -cp out Buoi09.GuiUDP
FDD
$ java -cp out Buoi09.GuiUDP "xin chao" localhost 4444 5555
XIN CHAO
$ java -Dfile.encoding=UTF-8 -cp out Buoi09.GuiUDP "Xin chào Việt Nam" localhost 4444 5555
XIN CHÀO VIỆT        <- bị cắt, đuôi là ký tự NUL
$ java -Dfile.encoding=UTF-8 -cp out Buoi09.GuiUDPSua "Xin chào Việt Nam" localhost 4444 5555
XIN CHÀO VIỆT NAM
```
Không có bên nhận nào chạy:
```
$ java -cp out Buoi09.GuiUDPSua abc
Loi: java.net.SocketTimeoutException: Receive timed out
```
(`GuiUDP` gốc trong trường hợp này chờ mãi, phải Ctrl+C.)

## Điểm cần chú ý khi đọc code
- `new DatagramPacket(str.getBytes(), str.length(), ...)`: độ dài là số **ký tự**, còn mảng là số **byte**; chữ có dấu dài 2 tới 3 byte trong UTF-8 nên phần đuôi bị cắt (mục 6.3.3, hình "Đà Nẵng").
- `new String(lt.getData())` giải mã cả bộ đệm 1000 byte rồi mới `substring`: ra ký tự NUL và ký tự thay thế U+FFFD.
- `receive` không có thời hạn: mất gói là treo mãi; bản sửa đặt `setSoTimeout`.
- Cổng gửi cố định 5555: chạy hai bên gửi cùng lúc trên một máy thì bên thứ hai lỗi `BindException` (bản gốc nuốt lỗi, không in gì).
