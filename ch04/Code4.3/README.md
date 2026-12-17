# Code 4.3: Lấy HTML của một trang web bằng socket và bằng URLConnection

Hai chương trình lấy HTML của một trang web: một bản tự viết yêu cầu HTTP/1.1 qua `Socket`, một bản dùng `URLConnection`; kèm bản sửa của bản socket và một web server thử chạy trên máy mình để thử client mà không cần Internet. Tương ứng **Chương 4, mục 4.6 Lấy HTML của một trang web chỉ bằng socket** (4.6.2 đến 4.6.4) và **mục 4.7.2 URLConnection: Java viết hộ yêu cầu HTTP** của giáo trình (Mã nguồn 4.6, 4.7, 4.8, 4.9, 4.10).

## Các tệp
Mọi lớp nằm trong gói `Buoi02`.

| Tệp | Vai trò |
|---|---|
| `GetHTMLUsingTCP.java` | Code mẫu dùng trên lớp, bản socket (Mã nguồn 4.6). Bản trên lớp ghi cứng `vnexpress.net`, cổng 80, `/`; ở đây là ba đối số, mặc định như bản trên lớp. Giữ nguyên lỗi để phân tích. |
| `GetHTMLUsingURLConnection.java` | Code mẫu dùng trên lớp, bản `URLConnection` (Mã nguồn 4.10). URL là đối số, mặc định `https://vnexpress.net`. |
| `GetHTMLUsingTCP2.java` | Bản sửa của bản socket do giáo trình viết (Mã nguồn 4.8, 4.9). |
| `MiniWebServer.java` | Web server thử do giáo trình viết (Mã nguồn 4.7), chỉ dùng `ServerSocket`, mô phỏng các phản ứng của web server thật. Code 4.4 cũng dùng server này. |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Thử với `MiniWebServer` thì không cần Internet; thử với website thật (giá trị mặc định `vnexpress.net`) thì cần Internet.

## Biên dịch
Chạy từ trong thư mục này (giống nhau trên macOS, Linux và Windows):
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
**Bước 1.** Mở một cửa sổ lệnh, chạy web server thử (để nguyên, Ctrl+C để dừng):
```bash
java -cp out Buoi02.MiniWebServer 8080
```
**Bước 2.** Mở cửa sổ lệnh thứ hai, cũng ở thư mục này, chạy các client:
```bash
# bản socket: host, cổng, tài nguyên
java -cp out Buoi02.GetHTMLUsingTCP 127.0.0.1 8080 /
java -cp out Buoi02.GetHTMLUsingTCP 127.0.0.1 8080 /chan-bot

# bản sửa
java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /
java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /chuyen
java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /cu

# bản URLConnection: một URL đầy đủ
java -cp out Buoi02.GetHTMLUsingURLConnection http://127.0.0.1:8080/
java -cp out Buoi02.GetHTMLUsingURLConnection http://127.0.0.1:8080/chan-bot
```
**Bước 3 (cần Internet).** Chạy không đối số để dùng giá trị mặc định của bộ code mẫu, hoặc thử `example.com 80 /`:
```bash
java -cp out Buoi02.GetHTMLUsingTCP
java -cp out Buoi02.GetHTMLUsingTCP example.com 80 /
java -cp out Buoi02.GetHTMLUsingURLConnection
```
Nếu server báo `java.net.BindException: Address already in use` thì cổng 8080 đã có chương trình khác (thường là Tomcat): chạy server ở cổng khác, vd `18080`, và đổi cổng trong mọi lệnh client tương ứng. Trên Windows, nếu chữ tiếng Việt hiện sai, chạy `chcp 65001` trước.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng của `MiniWebServer` | `8080` | đối số đầu tiên |
| Thời gian giữ kết nối keep-alive của server | 1500 ms | biến `KEEP_MS` trong `MiniWebServer.java` |
| Host, cổng, tài nguyên (`GetHTMLUsingTCP`, `GetHTMLUsingTCP2`) | `vnexpress.net`, `80`, `/` | đối số 1, 2, 3 |
| URL (`GetHTMLUsingURLConnection`) | `https://vnexpress.net` | đối số đầu tiên |
| Thời gian chờ của bản sửa | nối 5000 ms, đọc 10000 ms, tối đa 5 lần chuyển hướng | trong `layHTML` của `GetHTMLUsingTCP2.java` |

Các đường dẫn của `MiniWebServer`:

| Đường dẫn | Phản hồi |
|---|---|
| `/` | 200, trang HTML nhiều dòng tiếng Việt (UTF-8) |
| `/cu` | 301 sang `https://` (như `vnexpress.net` ở cổng 80) |
| `/chuyen` | 301 sang `http://` cùng server |
| `/chan-bot` | 403 nếu thiếu `User-Agent` hoặc `User-Agent` chứa "Java" |
| `/nen` | gzip nếu client khai `Accept-Encoding: gzip` |
| `/khoi` | `Transfer-Encoding: chunked` |
| `/tep/N` | N byte nhị phân; hỗ trợ `HEAD` và `Range` (dùng cho Code 4.4) |
| yêu cầu HTTP/1.1 thiếu `Host` | 400 |

## Kết quả mong đợi
Đầu ra thật (server chạy trên máy này):
```
$ java -cp out Buoi02.MiniWebServer 8080
MiniWebServer chạy ở cổng 8080; Ctrl+C để dừng

$ java -cp out Buoi02.GetHTMLUsingTCP 127.0.0.1 8080 /
HTTP/1.1 200 OKServer: MiniWebServerContent-Type: text/html; charset=utf-8Content-Length: 234<!DOCTYPE html><html><head><meta charset="utf-8"><title>Trang thử</title></head><body><h1>Xin chào lớp Lập trình mạng</h1>...</body></html>

$ java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /
<< HTTP/1.1 200 OK
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Trang thử</title>
...

$ java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /chuyen
<< HTTP/1.1 301 Moved Permanently
   chuyển hướng tới http://127.0.0.1:8080/
<< HTTP/1.1 200 OK
<!DOCTYPE html>
...

$ java -cp out Buoi02.GetHTMLUsingTCP2 127.0.0.1 8080 /cu
<< HTTP/1.1 301 Moved Permanently
   chuyển hướng tới https://127.0.0.1:8080/
Không lấy được HTML: server đòi HTTPS: cần TLS (SSLSocket) hoặc URLConnection

$ java -cp out Buoi02.GetHTMLUsingURLConnection http://127.0.0.1:8080/chan-bot
java.io.IOException: Server returned HTTP response code: 403 for URL: http://127.0.0.1:8080/chan-bot
	at java.base/sun.net.www.protocol.http.HttpURLConnection.getInputStream0(...)
	...
```
Bản socket với `/chan-bot` nhận `HTTP/1.1 403 Forbidden` (nó không gửi `User-Agent`). Với website thật ở cổng 80, bản socket thường không nhận được HTML: hoặc trang báo chuyển hướng 301 sang `https://`, hoặc một mã lỗi (lần thử `vnexpress.net 80 /` ngày 17/12/2026 nhận `HTTP/1.1 406 Not Acceptable`); `example.com 80 /` thì nhận `200 OK`. Bản `URLConnection` với giá trị mặc định `https://vnexpress.net` lấy được HTML (mục 4.6.5, 4.7.2).

## Điểm cần chú ý khi đọc code
- `ans += line` bỏ mất ký tự xuống dòng (mọi thẻ dính liền như đầu ra trên) và tốn thời gian tỉ lệ bình phương độ dài trang; bản sửa giữ nguyên các dòng.
- Bản socket in lẫn dòng trạng thái, tiêu đề và thân, không biết mã là 200 hay 301; bản sửa tách riêng, đi theo chuyển hướng `http://` tối đa 5 lần, giải mã chunked, đọc đúng `Content-Length`.
- Bản socket giả định UTF-8; bảng mã thật nằm trong tiêu đề `Content-Type` (`bangMa` trong bản sửa).
- Bản socket không có `setSoTimeout`: server không đóng kết nối là `readLine()` chờ mãi.
- `URLConnection` tự đi theo chuyển hướng cùng giao thức (`/chuyen`) nhưng **không** đi từ HTTP sang HTTPS (`/cu`); mã từ 400 trở lên làm `getInputStream()` ném `IOException`, phải đọc thân lỗi bằng `getErrorStream()`.
