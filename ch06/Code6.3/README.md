# Code 6.3: phát màn hình qua UDP, phiên bản 1 (chia khung, không đánh số)

Máy khách gửi yêu cầu `GetScreen`; máy chủ chụp màn hình, nén JPEG, gửi một gói độ dài 4 byte rồi chia ảnh thành 100 gói thô gửi liên tiếp; máy khách nhận đúng 101 gói và ráp theo thứ tự đến ngay trong `paint()`. Tương ứng **Chương 6, mục 6.5 Bài mẫu: phát trực tiếp màn hình qua UDP** (6.5.2 Code 6.3: chia khung, không đánh số) của giáo trình (Mã nguồn 6.8, 6.9).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServerUDP.java` | Code mẫu dùng trên lớp: máy chủ, lớp `Xuly` trả lời một yêu cầu (Mã nguồn 6.8) |
| `ScreenClientUDP.java` | Code mẫu: máy khách Swing (Mã nguồn 6.9) |

Số đo của mục 6.5.6 (kênh mô phỏng mất, đảo, trùng gói) do chương trình đo riêng của giáo trình sinh, không nằm trong thư mục này.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Cả hai phía cần màn hình: máy chủ dùng `Robot` để chụp (trên macOS cấp quyền **Screen Recording** cho Terminal hoặc IDE trong System Settings, Privacy & Security, nếu không ảnh chỉ có hình nền; trên Linux cần phiên đồ hoạ), máy khách là cửa sổ Swing.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Trên một máy** (hai cửa sổ dòng lệnh, máy chủ trước):
```bash
java -cp out Buoi10.ScreenServerUDP 5555
java -cp out Buoi10.ScreenClientUDP localhost 5555
```
**Hai máy trong cùng mạng LAN:** máy B (màn hình được phát) chạy `ScreenServerUDP`; tìm IP của B bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Máy A chạy `java -cp out Buoi10.ScreenClientUDP <IP của B> 5555`. Tường lửa của B phải cho phép **UDP** cổng 5555 chiều vào; tường lửa của A thường cho gói trả lời đi qua, nếu không thì cho phép Java nhận UDP trên A. Nên thử qua dây mạng trước, rồi mới qua Wi-Fi.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng UDP máy chủ | 5555 | đối số 1 của `ScreenServerUDP` |
| Máy / cổng (máy khách) | `localhost` / 5555 | đối số 1, 2 của `ScreenClientUDP` |
| Số gói mỗi khung | 100 | `meta[3] = 100` trong `ScreenServerUDP.java` |
| Bộ đệm nhận của máy khách | 100 000 000 byte (hệ điều hành có thể cấp ít hơn) | `setReceiveBufferSize` trong `ScreenClientUDP.java` |

## Kết quả mong đợi
Theo sách (không chạy được tự động vì cần màn hình): cửa sổ "Share Screen" hiện màn hình máy chủ; cửa sổ dòng lệnh của máy khách in mỗi khung một dòng dạng `C:<độ dài>,100,0,1,2,...,99Send Done!!`. Trên localhost hoặc dây mạng ảnh chạy được; trên Wi-Fi, chỉ cần mất một gói là cửa sổ **đứng hình hẳn** (thường sau vài giây), phải tắt và mở lại máy khách.

## Điểm cần chú ý khi đọc code
- Máy khách gọi `receive` đúng 101 lần, không có thời hạn chờ, trên luồng giao diện: mất một gói là treo cả cửa sổ (mục 6.5.2).
- Gói không mang số thứ tự: hai gói đổi chỗ thì hai đoạn ảnh đổi chỗ.
- Độ dài ghi theo cơ số 100 vào 3 byte, `meta[2]` là `byte` có dấu: khung từ 1 280 000 byte trở lên làm độ dài âm (`NegativeArraySizeException`).
- Máy chủ chụp màn hình riêng cho mỗi yêu cầu và nuốt lỗi mở cổng (`catch` rỗng). Code 6.4 sửa một phần.
