# Code 4.4: Tải tệp bằng URLConnection (một luồng và nhiều luồng)

Chương trình tải một tệp bất kỳ về đĩa bằng `URLConnection`, kèm lời giải bài tập nâng cao: tải một tệp bằng nhiều luồng, mỗi luồng xin một đoạn byte bằng tiêu đề `Range` và ghi đúng vị trí bằng `RandomAccessFile`. Tương ứng **Chương 4, mục 4.7.3 Tải tệp bằng URLConnection** và **mục 4.7.4 Bài tập nâng cao có lời giải: tải một tệp bằng nhiều luồng** của giáo trình (Mã nguồn 4.11, 4.12, 4.13).

## Các tệp
Mọi lớp nằm trong gói `URLConnection`.

| Tệp | Vai trò |
|---|---|
| `FileDownLoad.java` | Code mẫu dùng trên lớp (Mã nguồn 4.11). Bản trên lớp để URL là `"....."` và ghi cứng tệp ra `abc.pdf`; ở đây là hai đối số. Giữ nguyên các điểm cần sửa để phân tích. |
| `MultiThreadDownload.java` | Lời giải bài tập nâng cao do giáo trình viết (Mã nguồn 4.12, 4.13). |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Để thử không cần Internet, dùng web server thử `MiniWebServer` ở thư mục **`../Code4.3`** (nó phục vụ tệp `/tep/N` dài N byte, hỗ trợ `HEAD` và `Range`). Tải từ website thật thì cần Internet.

## Biên dịch
Chạy từ trong thư mục này (giống nhau trên macOS, Linux và Windows):
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Bước 1.** Mở một cửa sổ lệnh, biên dịch và chạy web server thử của Code 4.3 (để nguyên, Ctrl+C để dừng):
```bash
cd ../Code4.3
javac --release 14 -encoding UTF-8 -d out *.java
java -cp out Buoi02.MiniWebServer 8080
```
**Bước 2.** Mở cửa sổ lệnh thứ hai ở thư mục `Code4.4`:
```bash
# một luồng: java -cp out URLConnection.FileDownLoad <URL> [tệp ra, mặc định abc.pdf]
java -cp out URLConnection.FileDownLoad http://127.0.0.1:8080/tep/100000 mot.bin

# nhiều luồng: java -cp out URLConnection.MultiThreadDownload <URL> <tệp ra> [số luồng, mặc định 4]
java -cp out URLConnection.MultiThreadDownload http://127.0.0.1:8080/tep/100000 bon.bin 4

# so hai tệp: phải cùng kích thước và cùng mã băm
shasum -a 256 mot.bin bon.bin
```
Windows: so mã băm bằng `certutil -hashfile mot.bin SHA256` và `certutil -hashfile bon.bin SHA256`.

Nếu server báo `java.net.BindException: Address already in use` thì cổng 8080 đã có chương trình khác (thường là Tomcat): chạy server ở cổng khác, vd `18080`, và đổi cổng trong URL tương ứng.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| URL (`FileDownLoad`) | `"....."` (không hợp lệ, chỉ in `URI is not absolute`) | đối số 1 |
| Tệp ra (`FileDownLoad`) | `abc.pdf` trong thư mục hiện tại | đối số 2 |
| URL, tệp ra (`MultiThreadDownload`) | không có, **bắt buộc** | đối số 1, 2 |
| Số luồng (`MultiThreadDownload`) | 4 | đối số 3 |
| Bộ đệm đọc của `MultiThreadDownload` | 8192 byte | `new byte[8192]` trong `taiDoan` |
| Cổng của `MiniWebServer` | 8080 | đối số của server (thư mục `../Code4.3`) |

## Kết quả mong đợi
Đầu ra thật (server thử chạy trên máy này):
```
$ java -cp out URLConnection.FileDownLoad http://127.0.0.1:8080/tep/100000 mot.bin
(không in dòng nào khi thành công)

$ java -cp out URLConnection.MultiThreadDownload http://127.0.0.1:8080/tep/100000 bon.bin 4
Đã tải xong bằng 4 luồng: bon.bin

$ shasum -a 256 mot.bin bon.bin
c41812d9f94b9e7405da4cd7a52327a230461ac791f74271b286d6fdacf269cc  mot.bin
c41812d9f94b9e7405da4cd7a52327a230461ac791f74271b286d6fdacf269cc  bon.bin
```
Cả hai tệp dài đúng 100000 byte. Các trường hợp lỗi (đầu ra thật):
```
$ java -cp out URLConnection.FileDownLoad http://127.0.0.1:8080/khongco.pdf x.pdf
http://127.0.0.1:8080/khongco.pdf

$ java -cp out URLConnection.FileDownLoad
URI is not absolute

$ java -cp out URLConnection.MultiThreadDownload http://127.0.0.1:8080/ trang.html
Exception in thread "main" java.io.IOException: server không hỗ trợ Range
```

## Điểm cần chú ý khi đọc code
- `FileDownLoad` chỉ in `e.getMessage()`: tệp không có (mã 404) thì chỉ in lại URL, không có chữ "404" nào. Nên ép sang `HttpURLConnection` và gọi `getResponseCode()` trước khi đọc.
- Hai lời gọi `close()` nằm trong `try`: lỗi giữa chừng thì luồng bị bỏ ngỏ và tệp dở dang nằm lại trên đĩa; dùng `try` có tài nguyên.
- Không so số byte đã ghi với `getContentLengthLong()`, nên không biết tệp có bị cắt cụt.
- Đọc từng byte (`read()` một lần mỗi byte) chậm hơn đọc theo khối 8 KB như `MultiThreadDownload`.
- `MultiThreadDownload` chia tệp thành n đoạn dài k = ceil(L/n), hỏi kích thước bằng `HEAD`, đòi server khai `Accept-Ranges: bytes` và trả `206 Partial Content`; các đoạn không chồng lấn nên các luồng ghi chung một tệp mà không cần khóa (mục 4.7.4).
- Server và client cùng máy thì thời gian đo chủ yếu phản ánh cách đọc theo khối, không phải lợi ích của nhiều luồng.
