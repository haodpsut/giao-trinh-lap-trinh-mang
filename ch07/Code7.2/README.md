# Code 7.2: Đọc tiêu đề yêu cầu và nén trang bằng gzip

Bốn servlet: in mọi tiêu đề yêu cầu, gửi trang dài có nén gzip khi trình duyệt cho phép, gửi tệp PDF nén (bản gốc, bản không nén, bản sửa). Tương ứng **Chương 7, mục 7.5 Đọc tiêu đề yêu cầu và nén trang bằng gzip** (7.5.1 tới 7.5.4) của giáo trình (Mã nguồn 7.9 tới 7.13).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `HeaderServlet.java` | theo slide học phần, URL `/HeaderServlet`: in dòng yêu cầu và bảng tiêu đề |
| `GzipUtilities.java` | theo slide: ba hàm tiện ích `isGzipSupported`, `isGzipDisabled`, `getGzipWriter` (không có URL) |
| `LongServlet.java` | theo slide, URL `/LongServlet`: 10 000 dòng, nén khi có `Accept-Encoding: gzip`, tắt nén bằng `?disableGzip=true` |
| `ReadPdfServlet.java` | code mẫu trên lớp, URL `/ReadPdfServlet`: LUÔN nén gzip; giữ nguyên lỗi để phân tích |
| `ReadPdfServlet_notGzip.java` | code mẫu trên lớp, URL `/ReadPdfServlet_notGzip`: gửi nguyên tệp để so sánh |
| `ReadPdfServletSua.java` | bản sửa do giáo trình viết, URL `/ReadPdfSua` |

Không có `web.xml`: các servlet khai URL bằng `@WebServlet`, Tomcat 9 tự quét.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl`. `JAVA_HOME` trỏ tới JDK. Một tệp PDF bất kỳ cho ba servlet PDF.

## Biên dịch
Chạy từ trong thư mục này:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code72/WEB-INF/classes
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d build/code72/WEB-INF/classes *.java
```
Windows (cmd):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code72\WEB-INF\classes
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code72\WEB-INF\classes *.java
```

## Chạy
**Cách (a), dòng lệnh.** Đường dẫn tệp PDF đặt bằng thuộc tính hệ thống `pdf.path` của JVM chạy Tomcat:
```bash
cp -R build/code72 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code72.war -C build/code72 . rồi chép code72.war
export CATALINA_OPTS="-Dpdf.path=/duong/dan/tep.pdf"
"$CATALINA_HOME/bin/startup.sh"
curl -i http://localhost:8080/code72/HeaderServlet
curl -s -o /dev/null -w '%{size_download}\n' http://localhost:8080/code72/LongServlet
curl -s -o /dev/null -w '%{size_download}\n' -H 'Accept-Encoding: gzip' http://localhost:8080/code72/LongServlet
curl -s -o /dev/null -w '%{size_download}\n' http://localhost:8080/code72/ReadPdfServlet
curl -s -o /dev/null -w '%{size_download}\n' http://localhost:8080/code72/ReadPdfSua
curl -s -o /dev/null -w '%{size_download}\n' -H 'Accept-Encoding: gzip' http://localhost:8080/code72/ReadPdfSua
"$CATALINA_HOME/bin/shutdown.sh"
```
Thay cho `export CATALINA_OPTS`, có thể tạo tệp `$CATALINA_HOME/bin/setenv.sh` (Tomcat tự đọc khi khởi động):
```bash
CATALINA_OPTS="$CATALINA_OPTS -Dpdf.path=/duong/dan/tep.pdf"
```
Windows: `xcopy /E /I build\code72 "%CATALINA_HOME%\webapps\code72"`, đặt `set "CATALINA_OPTS=-Dpdf.path=C:\duong\dan\tep.pdf"` (hoặc ghi dòng `set "CATALINA_OPTS=%CATALINA_OPTS% -Dpdf.path=C:\duong\dan\tep.pdf"` vào `%CATALINA_HOME%\bin\setenv.bat`), rồi chạy `startup.bat`.

**Cách (b), Eclipse:** Dynamic Web Project, runtime Apache Tomcat v9.0; chép các tệp `.java` vào `src/main/java` (hoặc `src`). Đặt `pdf.path` ở: cửa sổ Servers, nháy đúp Tomcat v9.0 > Open launch configuration > thẻ Arguments > VM arguments, thêm `-Dpdf.path=...`. Rồi Run As > Run on Server.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| `pdf.path` (thuộc tính hệ thống) | `2019_Book.pdf` (đường dẫn tương đối, tính từ thư mục làm việc của Tomcat) | `CATALINA_OPTS`, `bin/setenv.sh` / `setenv.bat`, hoặc VM arguments trong Eclipse |
| Tắt nén của `LongServlet` | nén nếu trình duyệt cho phép | tham số `?disableGzip=true` |
| Cổng HTTP | 8080 | `conf/server.xml` của Tomcat |

Thiếu `pdf.path` (hoặc tệp không tồn tại) thì cả ba servlet PDF trả 500 (`FileNotFoundException`; với `ReadPdfSua` lỗi xảy ra trong `init()`).

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), tệp PDF thử 43 284 byte; máy kiểm dùng cổng 8089 nên tiêu đề `host` hiện 8089:
```
$ curl -i http://localhost:8080/code72/HeaderServlet
HTTP/1.1 200
Content-Type: text/html;charset=ISO-8859-1
...
<b>Request Method: </b>GET<br>
<b>Request URI: </b>/code72/HeaderServlet<br>
<b>Request Protocol: </b>HTTP/1.1<br>
<table border="1">
<tr><th>Header Name<th>Header Value
<tr><td>host
    <td>localhost:8089
<tr><td>user-agent
    <td>curl/8.7.1
<tr><td>accept
    <td>*/*
</table>
```
Số byte tải về (`%{size_download}`):

| URL | không xin nén | `Accept-Encoding: gzip` |
|---|---|---|
| `LongServlet` | 580103 | 1827 (`Content-Encoding: gzip`) |
| `LongServlet?disableGzip=true` | 580103 | 580103 |
| `ReadPdfServlet` (code mẫu) | 1087, vẫn là gzip | 1087 |
| `ReadPdfServlet_notGzip` | 43284 | 43284 |
| `ReadPdfSua` (bản sửa) | 43284, có `Content-Length: 43284` | 1087, có `Vary: Accept-Encoding` |

`curl --compressed .../ReadPdfServlet -o ra.pdf` cho tệp trùng từng byte với tệp gốc. Hai số 580103 và 1827 trùng số đo của bộ giả lập trong sách.

## Điểm cần chú ý khi đọc code
- `ReadPdfServlet` luôn ghi `Content-Encoding: gzip` dù yêu cầu không có `Accept-Encoding`; máy khách không hiểu gzip nhận PDF hỏng (mục 7.5.4). `LongServlet` của slide thì hỏi đúng.
- `ReadPdfServlet` mở `FileInputStream` ở mỗi yêu cầu và không bao giờ đóng: rò mô tả tệp.
- Bộ đệm `static byte[] data` không đồng bộ: hai luồng có thể cùng đọc tệp (đua vô hại); bản sửa đọc một lần trong `init()`.
- Bản sửa `ReadPdfServletSua.java` thêm `Vary: Accept-Encoding` và `Content-Length` khi gửi nguyên bản.
- `LongServlet` phải `out.close()` để luồng gzip ghi phần đuôi; thiếu dòng này trình duyệt nhận tệp nén cụt.
