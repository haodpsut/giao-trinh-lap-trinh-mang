# Code 5.1: server ngày giờ TCP (một luồng, bản sửa, đa luồng)

Server TCP trả về một dòng "tên:ngày giờ" cho mỗi kết nối; client kết nối nhiều lần và in từng dòng nhận được. Tương ứng **Chương 5, mục 5.3 Cấu trúc cơ bản: server không đa luồng** và **mục 5.4 Cấu trúc TCP đa luồng** của giáo trình (Mã nguồn 5.1, 5.2, 5.3, 5.4).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `DateTimeTCPServer.java` | Code mẫu dùng trên lớp: server một luồng (Mã nguồn 5.1) |
| `TCPClient.java` | Code mẫu: client kết nối nhiều lần, mỗi lần một socket (Mã nguồn 5.2) |
| `DateTimeTCPServerSua.java` | Bản sửa: đóng socket, tách lỗi từng client, báo lỗi mở cổng (Mã nguồn 5.3) |
| `DateTimeDaLuongServer.java` | Server đa luồng: mỗi client một luồng hoặc bể luồng (Mã nguồn 5.4) |
| `DoChoDoi.java` | Chương trình đo do giáo trình viết thêm (không in trong sách), chạy cả bốn lớp trên trên localhost |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần thư viện ngoài, không cần màn hình.

## Biên dịch
Chạy trong thư mục này (lệnh giống nhau trên Windows, macOS, Linux):
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
Mở hai cửa sổ dòng lệnh, đều ở thư mục này. Server chạy trước.
```bash
# cửa sổ 1: server (đối số: cổng)
java -cp out Buoi03.DateTimeTCPServer 5050
# cửa sổ 2: client (đối số: máy, cổng, số lần)
java -cp out Buoi03.TCPClient localhost 5050 3
```
Dừng server bằng Ctrl+C. Thay `DateTimeTCPServer` bằng `DateTimeTCPServerSua` hoặc `DateTimeDaLuongServer` để thử bản sửa và bản đa luồng:
```bash
java -cp out Buoi03.DateTimeTCPServerSua 5050 300        # cổng, trễ 300 ms mỗi client
java -cp out Buoi03.DateTimeDaLuongServer 5050 300 2     # cổng, trễ, bể 2 luồng (0 = mỗi client một luồng)
```
Chương trình đo (tự mở server ở cổng ngẫu nhiên, không cần cửa sổ thứ hai):
```bash
java -cp out Buoi03.DoChoDoi
```

**Hai máy trong cùng mạng LAN.** Máy A chạy server; xem IP của A ở các dòng server in ra lúc khởi động (hoặc `ipconfig` trên Windows, `ipconfig getifaddr en0` trên macOS, `ip addr` trên Linux). Máy B chạy `java -cp out Buoi03.TCPClient <IP của A> 5050 20`. Nếu B báo lỗi hoặc không in gì, mở cổng TCP 5050 chiều vào trên tường lửa của A (Windows: chọn "Allow access" khi Windows Defender Firewall hỏi lần đầu, cho mạng Private).

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server (cả ba server) | 5000 | đối số 1 của server |
| Trễ phục vụ mỗi client (ms) | 0 | đối số 2 của `DateTimeTCPServerSua`, `DateTimeDaLuongServer` |
| Số luồng của bể | 0 (mỗi client một luồng) | đối số 3 của `DateTimeDaLuongServer` |
| Máy server / cổng / số lần (client) | `localhost` / 5000 / 100 | đối số 1, 2, 3 của `TCPClient` |

**Cổng 5000 trên macOS:** từ macOS 12, AirPlay Receiver đã chiếm cổng TCP 5000. Server gốc nuốt ngoại lệ nên **thoát im lặng** sau khi in tên máy, còn bản sửa báo `BindException: Address already in use`. Vì vậy các lệnh trên dùng cổng 5050; muốn giữ 5000 thì tắt AirPlay Receiver (System Settings, General, AirDrop & Handoff).

## Kết quả mong đợi
Đầu ra thật trên localhost (cổng 5050):
```
$ java -cp out Buoi03.DateTimeTCPServer 5050
<tên máy>
<IP của máy>
$ java -cp out Buoi03.TCPClient localhost 5050 3
Pham Minh Tuan:Thu Dec 17 21:04:39 ICT 2026
Pham Minh Tuan:Thu Dec 17 21:04:39 ICT 2026
Pham Minh Tuan:Thu Dec 17 21:04:40 ICT 2026
```
`DoChoDoi` (rút gọn; số mili giây thay đổi theo máy):
```
kiem 5.1 goc nhan du 3 dong: DAT
writeUTF: chuoi 43 byte, tren day 45 byte
ro ri fd sau 50 client: goc +50, ban sua +0
client  ketnoi(ms)  nhan: 1luong  daluong  be2
1  2/0/0  308  303  315
2  1/0/0  611  303  315
3  2/0/0  919  304  616
4  2/0/1  1223  305  616
kiem cho doi (1 luong tuan tu, da luong song song, connect khong cho accept): DAT
```

## Điểm cần chú ý khi đọc code
- Server gốc không đóng `soc` sau mỗi client: socket rò rỉ (đo được +50 mô tả tệp sau 50 client); bản sửa dùng try-with-resources (mục 5.3.2).
- Cả server và client gốc có `catch (Exception e) {}` rỗng: mọi lỗi, kể cả cổng đã bị chiếm, đều im lặng.
- Server một luồng phục vụ tuần tự: client thứ k chờ khoảng k lần thời gian phục vụ (mục 5.3.3, cột `1luong` ở trên).
- `writeUTF` ghi 2 byte độ dài trước chuỗi, nên 43 byte chữ thành 45 byte trên đường truyền (mục 5.2.4).
- Bản đa luồng giao việc cho luồng con hoặc bể luồng, luồng chính chỉ `accept()` (mục 5.4.1, 5.4.2).
