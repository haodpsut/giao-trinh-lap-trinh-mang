# Code 6.5: phát màn hình qua UDP, phiên bản 3 (tiêu đề 16 byte, ráp theo vị trí)

Máy chủ chia mỗi khung JPEG thành các gói 5000 byte dữ liệu, mỗi gói có tiêu đề 16 byte: mã khung (8 byte, là thời điểm chụp), độ dài khung (4 byte), số gói (4 byte). Máy khách có một luồng gửi yêu cầu mỗi 10 ms và một luồng nhận ráp gói vào đúng vị trí, đủ byte thì hiện khung. `BoRapKhung` là bản sửa phía nhận. Tương ứng **Chương 6, mục 6.5.4 Code 6.5: tiêu đề 16 byte, ráp theo vị trí** và **6.5.5 Một bản sửa cho phía nhận** của giáo trình (Mã nguồn 6.12, 6.13, 6.14).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServerUDP.java` | Code mẫu dùng trên lớp: máy chủ, luồng nền chia khung có tiêu đề 16 byte (Mã nguồn 6.12) |
| `ScreenClientUDP.java` | Code mẫu: máy khách Swing, luồng nhận ráp theo vị trí (Mã nguồn 6.13) |
| `BoRapKhung.java` | Bản sửa phía nhận: chống gói trùng, bỏ khung cũ, giới hạn 4 khung đang ráp (Mã nguồn 6.14). **Chưa được nối vào máy khách**, xem mục Chạy |

Hai lớp đầu cùng tên với Code 6.3, 6.4 nhưng ở gói `Buoi12`. Số đo của mục 6.5.6 do chương trình đo riêng của giáo trình sinh, không nằm trong thư mục này.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Cả hai phía cần màn hình: máy chủ dùng `Robot` (trên macOS cấp quyền **Screen Recording** cho Terminal hoặc IDE trong System Settings, Privacy & Security; trên Linux cần phiên đồ hoạ), máy khách là cửa sổ Swing.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Trên một máy** (hai cửa sổ dòng lệnh, máy chủ trước):
```bash
java -cp out Buoi12.ScreenServerUDP 5555
java -cp out Buoi12.ScreenClientUDP localhost 5555
```
**Hai máy trong cùng mạng LAN:** máy B (màn hình được phát) chạy `ScreenServerUDP`; tìm IP của B bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Máy A chạy `java -cp out Buoi12.ScreenClientUDP <IP của B> 5555`. Tường lửa của B phải cho phép **UDP** cổng 5555 chiều vào.

**Dùng bản sửa `BoRapKhung`** (tự sửa trên bản chép của mình): trong `ScreenClientUDP.java` thêm trường `BoRapKhung boRap = new BoRapKhung();` cạnh `new_frame`, rồi trong luồng nhận giữ bốn dòng đầu sau `//@cl3A` (từ `int lenofpacket = 5000;` tới `tt.receive(ltdata);`), thay toàn bộ phần còn lại tới `//@cl3B` (từ `long fid = 0;`) bằng:
```java
	byte[] k = boRap.nhan(t, ltdata.getLength());
	if (k != null) new_frame = k;
```
rồi biên dịch lại bằng lệnh ở trên (đã thử: biên dịch sạch).

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng UDP máy chủ | 5555 | đối số 1 của `ScreenServerUDP` |
| Máy / cổng (máy khách) | `localhost` / 5555 | đối số 1, 2 của `ScreenClientUDP` |
| Byte dữ liệu mỗi gói | 5000 (gói 5016 byte) | `lenofpacket` trong cả `ScreenServerUDP.java`, `ScreenClientUDP.java`, `BoRapKhung.java` (phải khớp) |
| Chu kỳ gửi yêu cầu | 10 ms | `Thread.sleep(10)` trong luồng gửi của `ScreenClientUDP.java` |
| Số khung đang ráp tối đa (bản sửa) | 4 | `GIU_TOI_DA` trong `BoRapKhung.java` |

## Kết quả mong đợi
Theo sách (không chạy được tự động vì cần màn hình): cửa sổ "Share Screen" hiện màn hình máy chủ; cửa sổ dòng lệnh của máy khách in mỗi gói một dòng `<mã khung>,<độ dài khung>,<số gói>`. Tắt Wi-Fi của máy khách hai giây rồi bật lại thì ảnh **hồi phục ngay**. Qua Wi-Fi trong vài phút, bộ nhớ heap của máy khách (xem bằng `jconsole` hoặc Activity Monitor, Task Manager) tăng dần vì khung thiếu gói nằm mãi trong `frames`; với `BoRapKhung` thì không.

## Điểm cần chú ý khi đọc code
- Ráp theo vị trí `pid * lenofpacket` nên đảo thứ tự gói không làm hỏng ảnh (mục 6.5.4).
- Đếm byte đã nhận chứ không nhớ gói nào đã nhận: gói trùng bị cộng hai lần, khung có thể bị coi là đủ khi còn thiếu gói.
- Khung thiếu gói không bao giờ bị xoá khỏi `frames`: rò bộ nhớ khi mạng mất gói. `BoRapKhung` sửa cả hai lỗi (mục 6.5.5).
- `frames`, `receiveByte` là `HashMap` dùng khoá chuỗi `fid + ""`; luồng nhận và luồng giao diện dùng chung `new_frame` không đồng bộ.
