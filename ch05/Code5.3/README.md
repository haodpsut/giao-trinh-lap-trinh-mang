# Code 5.3: cờ ca-rô trực tuyến qua TCP

Server giữ bàn cờ 15 x 15 và lượt đi; mỗi client là một cửa sổ Swing, nhấp chuột gửi toạ độ `"x,y"` bằng `writeUTF`, server kiểm lượt rồi phát nước đi cho mọi client. Tương ứng **Chương 5, mục 5.6 Bài mẫu: cờ ca-rô trực tuyến (Code 5.3)** của giáo trình (Mã nguồn 5.8, 5.9, 5.10).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `GameCaro.java` | Code mẫu: trò chơi trên một máy, chưa có mạng (mục 5.6.1) |
| `GameCaroServer.java` | Code mẫu dùng trên lớp: server, lớp `XulyCaro` xử lý một client (Mã nguồn 5.8) |
| `GameCaroClient.java` | Code mẫu: client Swing |
| `LuatCaro.java` | Bản sửa: luật thắng, đếm 5 quân liền theo 4 hướng (Mã nguồn 5.9) |
| `GameCaroServerSua.java` | Bản sửa của server: xét thắng, khoá đồng bộ, thoát khi client rời (Mã nguồn 5.10) |
| `KiemCaRo.java` | Chương trình kiểm luật không giao diện do giáo trình viết thêm (không in trong sách) |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Client cần máy có màn hình (Swing); server và `KiemCaRo` chạy được không cần màn hình.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Trên một máy:** một cửa sổ dòng lệnh cho server, rồi mở ba cửa sổ dòng lệnh nữa cho ba client (người đầu cầm X, người thứ hai cầm O, người thứ ba chỉ xem).
```bash
java -cp out Buoi04.GameCaroServer 4567          # hoặc Buoi04.GameCaroServerSua 4567
java -cp out Buoi04.GameCaroClient localhost 4567
java -cp out Buoi04.GameCaroClient localhost 4567
java -cp out Buoi04.GameCaroClient localhost 4567
```
Trò chơi một máy (không cần server): `java -cp out Buoi04.GameCaro`.

**Hai máy trong cùng mạng LAN:** máy A chạy server; xem IP của A bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS) hoặc `ip addr` (Linux). Máy B chạy `java -cp out Buoi04.GameCaroClient <IP của A> 4567`. Tường lửa của A phải cho phép TCP cổng 4567 chiều vào (Windows: chọn "Allow access" cho mạng Private khi được hỏi). Client gốc nuốt mọi lỗi kết nối: sai IP hoặc bị tường lửa chặn thì cửa sổ vẫn mở nhưng nhấp không có gì xảy ra.

**Kiểm luật không cần giao diện** (tự mở server gốc và bản sửa ở cổng ngẫu nhiên, ba client giả A, B, C):
```bash
java -Djava.awt.headless=true -cp out Buoi04.KiemCaRo
```

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server | 4567 | đối số 1 của `GameCaroServer` / `GameCaroServerSua` |
| Máy / cổng (client) | `localhost` / 4567 | đối số 1, 2 của `GameCaroClient` |
| Cỡ bàn cờ | 15 | hằng `n` trong server và client (phải khớp nhau) |

## Kết quả mong đợi
Cửa sổ "Co Ca ro" có lưới 15 x 15; X màu xanh, O màu đỏ, nước đi hiện ở mọi cửa sổ. Đầu ra thật của `KiemCaRo` (rút gọn):
```
A đánh (7,7) khi chưa có B         | goc:                        | sua: 
có B; A đánh (7,7), B nhận được    | goc: 7,7                    | sua: 7,7
A đánh tiếp (8,8): sai lượt        | goc:                        | sua: 
C (người xem) đánh (0,0)           | goc:                        | sua: 
A xếp đủ 5 quân hàng ngang         | goc: 11,7                   | sua: 11,7 END,0
B đánh (0,5) sau khi A thắng       | goc: 0,5                    | sua: 
A ngắt kết nối: CPU 500 ms         | goc: 450                    | sua: 0
kiem luat ca-ro (goc dung luot/o, khong xet thang; sua xet thang): DAT
kiem goc quay vong khi client roi, sua thi khong: DAT
```

## Điểm cần chú ý khi đọc code
- Server gốc không xét thắng: đủ 5 quân ván cờ vẫn tiếp tục (mục 5.6.5); bản sửa gửi `END,<người thắng>`.
- Client rời thì `readUTF` ném ngoại lệ, bị `catch` rỗng nuốt, vòng `while (true)` quay mãi và đốt một lõi CPU (dòng "CPU 500 ms" ở trên).
- `clients.get(1)` khi mới có một người ném ngoại lệ thay cho phép kiểm "đủ hai người".
- Client gốc không hiểu `END,0` của bản sửa (ngoại lệ bị nuốt nên không hiện gì); đó là bài tập "Ca-rô hoàn chỉnh".
- Thông điệp nhỏ và thuật toán Nagle: mục 5.6.3.
