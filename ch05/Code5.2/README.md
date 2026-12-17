# Code 5.2: truyền tệp TCP tới nhiều client

Server đa luồng gửi một tệp cho mỗi client kết nối tới; client ghi mọi byte nhận được ra tệp cho tới khi server đóng kết nối. Tương ứng **Chương 5, mục 5.5 Truyền tệp tới nhiều client (Code 5.2)** của giáo trình (Mã nguồn 5.5, 5.6, 5.7).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `FileTCPServer.java` | Code mẫu dùng trên lớp: server, lớp `XulyFile` gửi tệp cho một client (Mã nguồn 5.5) |
| `FileTCPClient.java` | Code mẫu: client nhận tệp (Mã nguồn 5.6) |
| `FileTCPServerSua.java` | Bản sửa của server: bộ đệm dùng chung, không gửi thêm byte -1 (Mã nguồn 5.7) |
| `FileTCPClientSua.java` | Bản sửa của client: chép theo khối 8 KB, báo lỗi |
| `DoTruyenTep.java` | Chương trình đo do giáo trình viết thêm (không in trong sách) |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Một tệp bất kỳ để gửi (video, ảnh, zip...).

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
Tạo một tệp thử 1 MiB tên `video.mp4` nếu chưa có tệp thật:
```bash
head -c 1048576 /dev/urandom > video.mp4          # macOS, Linux
fsutil file createnew video.mp4 1048576           # Windows (có thể cần cmd quyền quản trị); hoặc chép một tệp thật và đặt tên video.mp4
```
Hai cửa sổ dòng lệnh, server trước:
```bash
# cửa sổ 1: server gốc (đối số: cổng, tệp gửi)
java -cp out Buoi04.FileTCPServer 5050 video.mp4
# cửa sổ 2: client gốc (đối số: máy, cổng, tệp ghi ra)
java -cp out Buoi04.FileTCPClient localhost 5050 out.mp4
```
Dừng server (Ctrl+C), rồi lặp lại với bản sửa:
```bash
java -cp out Buoi04.FileTCPServerSua 5050 video.mp4
java -cp out Buoi04.FileTCPClientSua localhost 5050 out-sua.mp4
```
So kích thước và mã băm: `shasum -a 256 video.mp4 out.mp4 out-sua.mp4` (macOS), `sha256sum ...` (Linux), `certutil -hashfile out.mp4 SHA256` (Windows).

Chương trình đo (tự tạo tệp tổng hợp 4 MiB trong thư mục tạm, tự mở hai server):
```bash
java -cp out Buoi04.DoTruyenTep
```
**Hai máy:** máy A chạy server, máy B chạy `java -cp out Buoi04.FileTCPClient <IP của A> 5050 out.mp4`; mở cổng TCP 5050 chiều vào trên tường lửa của A.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server | 5000 | đối số 1 của server |
| Tệp gửi | `video.mp4` (thư mục hiện tại) | đối số 2 của server |
| Máy / cổng / tệp ghi ra (client) | `localhost` / 5000 / `out.mp4` | đối số 1, 2, 3 của client |

Trên macOS 12 trở lên, cổng TCP 5000 đã bị AirPlay Receiver chiếm và server gốc thoát im lặng, nên các lệnh trên dùng cổng 5050.

## Kết quả mong đợi
Đầu ra thật với tệp 1 MiB:
```
1048576 video.mp4
1048577 out.mp4        <- bản gốc: dư đúng 1 byte, byte cuối 0xFF, SHA-256 khác
1048576 out-sua.mp4    <- bản sửa: khớp kích thước và SHA-256
```
`DoTruyenTep` (rút gọn; thời gian thay đổi theo máy):
```
tep gui      4194304 byte, sha 7d667c01...
nhan (goc)   4194305 byte, byte cuoi 0xFF, sha bfeafd84...
nhan (sua)   4194304 byte, sha 7d667c01...
kiem ban goc du dung 1 byte 0xFF, N byte dau khop: DAT
kiem ban sua khop kich thuoc va SHA-256: DAT
8 MiB: goc 176.8 ms, sua 3.4 ms
kiem ban sua nhanh hon ro ret (> 2 lan, 8 MiB): DAT
```
Dòng `Gui tep loi: NoSuchFileException` ở đầu là của kết nối thử cổng trước khi tệp được tạo, không ảnh hưởng kết quả.

## Điểm cần chú ý khi đọc code
- `tmp.add(-1)` rồi `bos.write(c)` ghi thêm byte `0xFF`: tệp nhận dư đúng một byte (mục 5.5.2).
- Biến `data` là biến thể hiện nên mỗi luồng đọc lại cả tệp; từng byte đi qua `Vector<Integer>` nên rất chậm (mục 5.5.3). Bản sửa: `static byte[] data` nạp một lần (`FileTCPServerSua.java`).
- Thiếu tệp gửi thì luồng của server gốc nuốt lỗi và không đóng socket: client gốc **treo** với tệp nhận 0 byte, không ai báo lỗi (đã chạy thử).
- Hết tệp được báo bằng việc đóng kết nối; mục 5.5.5 so sánh với tiền tố độ dài và ký hiệu kết thúc.
