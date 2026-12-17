# Code 6.2: bảng tỷ giá ngoại tệ qua UDP

Máy chủ UDP giữ tỷ giá USD, EUR, JPY so với VND (một luồng nền đổi giá mỗi 100 ms) và cố ý chỉ trả lời khoảng 10 % số yêu cầu để mô phỏng mất gói; máy khách Swing gửi ba yêu cầu mỗi giây và vẽ lại bảng khi có trả lời; `TyGiaThuLai` là máy khách dòng lệnh có thời hạn chờ và gửi lại. Tương ứng **Chương 6, mục 6.4 Cấu trúc đa luồng: vai trò server rõ ràng** (6.4.2 tới 6.4.4) của giáo trình (Mã nguồn 6.4, 6.5, 6.6).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ExchangeRateServer.java` | Code mẫu dùng trên lớp: máy chủ tỷ giá (Mã nguồn 6.4) |
| `ExchangeRateTable.java` | Code mẫu: máy khách Swing, lớp `PacketRecieve` là luồng nhận (Mã nguồn 6.5) |
| `TyGiaThuLai.java` | Phần giáo trình viết thêm: hỏi có thời hạn chờ và gửi lại (Mã nguồn 6.6) |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). `ExchangeRateTable` cần màn hình (Swing); máy chủ và `TyGiaThuLai` chạy được không cần màn hình.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
Hai cửa sổ dòng lệnh, máy chủ chạy trước:
```bash
# cửa sổ 1: máy chủ (đối số: cổng UDP)
java -cp out ExchangeRate.ExchangeRateServer 5000
# cửa sổ 2: máy khách dòng lệnh (đối số: máy, cổng, thời hạn chờ ms, số lần gửi tối đa)
java -cp out ExchangeRate.TyGiaThuLai localhost 5000 200 50
# hoặc máy khách có giao diện (đối số: máy, cổng)
java -cp out ExchangeRate.ExchangeRateTable localhost 5000
```
Dừng máy chủ bằng Ctrl+C.

**Hai máy trong cùng mạng LAN:** máy B chạy `ExchangeRateServer`; máy A chạy `java -cp out ExchangeRate.ExchangeRateTable <IP của B> 5000` hoặc `java -cp out ExchangeRate.TyGiaThuLai <IP của B> 5000 200 50`. Tìm IP của B bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Tường lửa của B phải cho phép **UDP** cổng 5000 chiều vào. Vì máy chủ cố ý bỏ 90 % yêu cầu, bảng trống vài giây đầu là bình thường; bảng trống mãi mới là dấu hiệu bị chặn.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng UDP máy chủ | 5000 | đối số 1 của `ExchangeRateServer` |
| Máy / cổng (bảng Swing) | `InetAddress.getLocalHost()` / 5000 | đối số 1, 2 của `ExchangeRateTable` |
| Máy / cổng / thời hạn chờ / số lần tối đa (`TyGiaThuLai`) | `localhost` / 5000 / 200 ms / 50 | đối số 1, 2, 3, 4 của `TyGiaThuLai` |
| Tỉ lệ trả lời của máy chủ | khoảng 10 % | `rand.nextDouble() > 0.9` trong `ExchangeRateServer.java` |
| Chu kỳ đổi giá | 100 ms, mỗi lần lệch tối đa 1 % | `Thread.sleep(100)`, `0.02 - 0.01` trong `ExchangeRateServer.java` |
| Giá ban đầu | USD 25000, EUR 24000, JPY 160, VND 1 | hàm dựng `ExchangeRateServer` |

## Kết quả mong đợi
Đầu ra thật của `TyGiaThuLai` trên localhost (số lần gửi ngẫu nhiên, trung bình khoảng 10):
```
USD sau 6 lan gui: ExchangeRateUSDtoVND:26512.71635696173:Thu Dec 17 21:08:56 ICT 2026
EUR sau 32 lan gui: ExchangeRateEURtoVND:24263.280118196904:Thu Dec 17 21:09:02 ICT 2026
JPY sau 12 lan gui: ExchangeRateJPYtoVND:178.2183692712877:Thu Dec 17 21:09:04 ICT 2026
```
Với số lần tối đa nhỏ (`... 200 3`) hoặc khi máy chủ không chạy, kết quả thường là `USD sau 3 lan gui: null`. Cửa sổ "Exchange Rate Table" hiện ba dòng `Ty gia cua ...doi voi VND:...`, mỗi dòng chỉ đổi giá trị sau nhiều giây (mục 6.4.3).

## Điểm cần chú ý khi đọc code
- Máy chủ chỉ gửi trả lời khi `rand.nextDouble() > 0.9`: cố ý giả lập mất 90 % gói; máy khách Swing không có thời hạn chờ hay gửi lại nên bảng cập nhật rất thưa (mục 6.4.3).
- `TyGiaThuLai` chờ có thời hạn rồi gửi lại, và bỏ qua trả lời muộn của loại tiền khác (mục 6.4.4).
- Luồng nền đổi `HashMap giatri` trong khi luồng chính đọc nó, không đồng bộ.
- Lỗi độ dài `s.getBytes()` / `s.length()` của Code 6.1 lặp lại ở cả hai phía (vô hại vì chuỗi chỉ có ASCII).
