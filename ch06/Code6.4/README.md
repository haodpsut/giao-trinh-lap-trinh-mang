# Code 6.4: phát màn hình qua UDP, phiên bản 2 (có số gói, có thời hạn chờ)

Như Code 6.3, nhưng máy chủ có một luồng nền chụp và chia sẵn khung mới nhất thành 100 gói, mỗi gói thêm một byte cuối ghi số gói; máy khách đặt thời hạn chờ 200 ms nên mất gói thì bỏ khung thay vì treo, và in ra khi gói đến sai thứ tự. Tương ứng **Chương 6, mục 6.5.3 Code 6.4: có số gói, có thời hạn chờ** của giáo trình (Mã nguồn 6.10, 6.11).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServerUDP.java` | Code mẫu dùng trên lớp: luồng nền chia khung, lớp `Xuly` gửi 101 gói cho một yêu cầu (Mã nguồn 6.10) |
| `ScreenClientUDP.java` | Code mẫu: máy khách Swing có thời hạn chờ 200 ms (Mã nguồn 6.11) |

Hai lớp cùng tên với Code 6.3 nhưng ở gói `Buoi11`. Số đo của mục 6.5.6 do chương trình đo riêng của giáo trình sinh, không nằm trong thư mục này.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Cả hai phía cần màn hình: máy chủ dùng `Robot` (trên macOS cấp quyền **Screen Recording** cho Terminal hoặc IDE trong System Settings, Privacy & Security; trên Linux cần phiên đồ hoạ), máy khách là cửa sổ Swing.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Trên một máy** (hai cửa sổ dòng lệnh, máy chủ trước; đợi khoảng 1 giây để luồng nền chụp xong khung đầu):
```bash
java -cp out Buoi11.ScreenServerUDP 5555
java -cp out Buoi11.ScreenClientUDP localhost 5555
```
**Hai máy trong cùng mạng LAN:** máy B (màn hình được phát) chạy `ScreenServerUDP`; tìm IP của B bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Máy A chạy `java -cp out Buoi11.ScreenClientUDP <IP của B> 5555`. Tường lửa của B phải cho phép **UDP** cổng 5555 chiều vào.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng UDP máy chủ | 5555 | đối số 1 của `ScreenServerUDP` |
| Máy / cổng (máy khách) | `localhost` / 5555 | đối số 1, 2 của `ScreenClientUDP` |
| Số gói mỗi khung | 100 | `static byte sg = 100` trong `ScreenServerUDP.java` |
| Nghỉ giữa hai lần chụp | 5 ms | `Thread.sleep(5)` trong luồng nền của `ScreenServerUDP.java` |
| Thời hạn chờ của máy khách | 200 ms | `setSoTimeout(200)` trong `ScreenClientUDP.java` |

## Kết quả mong đợi
Theo sách (không chạy được tự động vì cần màn hình): cửa sổ "Share Screen" hiện màn hình máy chủ. Khi có gói đến sai thứ tự, máy khách in `loi:<số gói>` nhưng vẫn ráp theo thứ tự đến (ảnh có thể vỡ một đoạn). Khi tắt Wi-Fi của máy khách hai giây rồi bật lại, ảnh đứng một lúc rồi **tự hồi phục sau vài khung**, khác Code 6.3 treo hẳn.

## Điểm cần chú ý khi đọc code
- Thời hạn chờ 200 ms: `SocketTimeoutException` thì gọi `repaint()` và xin khung mới, nên không treo vĩnh viễn (mục 6.5.3).
- Có số gói nhưng chỉ dùng để in `loi:`, không dùng để đặt gói đúng chỗ.
- Mất gói độ dài 4 byte thì gói dữ liệu tiếp theo bị đọc nhầm thành gói độ dài: máy khách lệch nhịp.
- Độ dài vẫn ghi theo 3 byte cơ số 100 với `byte` có dấu: tràn từ 1 280 000 byte như Code 6.3.
- Luồng nền gán `smallpacket` và `length` thành hai câu riêng: `Xuly` có thể đọc độ dài của khung này với gói của khung khác.
