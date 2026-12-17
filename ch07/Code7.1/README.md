# Code 7.1: Servlet đầu tiên, biểu mẫu và bảng cửu chương

Ứng dụng web nhỏ nhất: servlet in "Hello", biểu mẫu `NhapSo.html` gửi số `x` tới servlet in bảng cửu chương, bản sửa lỗi bảng mã, bộ lọc UTF-8 và hàm thoát ký tự HTML. Tương ứng **Chương 7, mục 7.4.3 tới 7.4.5** (cấu trúc ứng dụng web, Code 7.1, phân tích lỗi bảng mã) và **mục 7.8.1 Thoát ký tự** của giáo trình (Mã nguồn 7.2 tới 7.6 và 7.19).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `HelloServlet.java` | code mẫu trên lớp, URL `/Hello` (và `/xin-chao` qua `web.xml`) |
| `CuuChuongServlet.java` | code mẫu trên lớp, URL `/CuuChuongServlet?x=...`; giữ nguyên lỗi để phân tích |
| `NhapSo.html` | code mẫu trên lớp: biểu mẫu gửi `x` tới `CuuChuongServlet`, cũng là trang chào |
| `CuuChuongServletSua.java` | bản sửa do giáo trình viết, URL `/CuuChuongSua?x=...` |
| `MaHoaFilter.java` | giáo trình viết thêm: bộ lọc `/*` đặt UTF-8 cho mọi yêu cầu và trả lời |
| `HtmlThoat.java` | giáo trình viết thêm: hàm `thoat(String)` chống XSS (lớp tiện ích, không có URL) |
| `WEB-INF/web.xml` | tệp mô tả triển khai Servlet 4.0: bảng mã mặc định UTF-8, ánh xạ `/xin-chao`, hạn phiên 30 phút, trang chào |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (bản zip/tar.gz, `javax.servlet`; Tomcat 10 trở lên dùng `jakarta.servlet` nên KHÔNG chạy được), `curl` hoặc trình duyệt. Biến `JAVA_HOME` phải trỏ tới JDK để script của Tomcat chạy.

## Biên dịch
Chạy từ trong thư mục này. `CATALINA_HOME` là thư mục đã giải nén Tomcat; jar servlet lấy từ `lib/` của Tomcat (hoặc dùng `../../lib/javax.servlet-api-4.0.1.jar` của kho).
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code71/WEB-INF/classes
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d build/code71/WEB-INF/classes *.java
cp NhapSo.html build/code71/
cp WEB-INF/web.xml build/code71/WEB-INF/
```
Windows (cmd):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code71\WEB-INF\classes
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code71\WEB-INF\classes *.java
copy NhapSo.html build\code71\
copy WEB-INF\web.xml build\code71\WEB-INF\
```

## Chạy
**Cách (a), dòng lệnh.** Triển khai bằng thư mục hoặc bằng tệp `.war` (chọn một), rồi khởi động Tomcat:
```bash
cp -R build/code71 "$CATALINA_HOME/webapps/"            # cách 1: thư mục
jar -cvf code71.war -C build/code71 . && cp code71.war "$CATALINA_HOME/webapps/"   # cách 2: war
"$CATALINA_HOME/bin/startup.sh"
curl -i "http://localhost:8080/code71/CuuChuongServlet?x=7"
"$CATALINA_HOME/bin/shutdown.sh"                         # tắt khi xong
```
Windows: `xcopy /E /I build\code71 "%CATALINA_HOME%\webapps\code71"`, rồi `"%CATALINA_HOME%\bin\startup.bat"` và `shutdown.bat`. Mở trình duyệt tại `http://localhost:8080/code71/` (trang chào `NhapSo.html`), nhập 7, bấm Gửi.

**Cách (b), Eclipse** (bản Enterprise Java and Web Developers): File > New > Dynamic Web Project, Target runtime "Apache Tomcat v9.0" (trỏ tới thư mục Tomcat đã giải nén), Dynamic web module 4.0. Chép các tệp `.java` vào `src/main/java` (gói mặc định), `NhapSo.html` vào `src/main/webapp`, `web.xml` vào `src/main/webapp/WEB-INF` (dự án kiểu cũ thì là `src` và `WebContent`). Chuột phải dự án > Run As > Run on Server. URL khi đó có tên dự án thay cho `code71`.

**Xem lỗi bảng mã của code mẫu.** `MaHoaFilter` và hai dòng `*-character-encoding` trong `web.xml` đã chữa lỗi cho mọi servlet, nên trong ứng dụng trên `CuuChuongServlet` cũng trả UTF-8. Muốn thấy đúng lỗi sách phân tích, dựng thêm một ứng dụng không có bộ lọc và không có `web.xml`:
```bash
mkdir -p build/code71goc/WEB-INF/classes
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d build/code71goc/WEB-INF/classes \
      HelloServlet.java CuuChuongServlet.java CuuChuongServletSua.java
cp NhapSo.html build/code71goc/ && cp -R build/code71goc "$CATALINA_HOME/webapps/"
curl -i "http://localhost:8080/code71goc/CuuChuongServlet?x=7"
```

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng HTTP | 8080 | `conf/server.xml` của Tomcat, phần tử `<Connector port="8080" ...>` |
| Đường dẫn ngữ cảnh | `/code71` | tên thư mục hoặc tệp `.war` trong `webapps/` (sách dùng `/web`) |
| Bảng mã mặc định | UTF-8 | `WEB-INF/web.xml` và `MaHoaFilter` |
| Hạn phiên | 30 phút | `<session-timeout>` trong `web.xml` |
| Ngưỡng ghi nhật ký yêu cầu chậm | 1000 ms | hằng trong `MaHoaFilter.java` |

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), rút gọn, bỏ tiêu đề `Date`:
```
$ curl -i "http://localhost:8080/code71/CuuChuongServlet?x=7"
HTTP/1.1 200
Content-Type: text/html;charset=UTF-8
Content-Length: 205

<html><head></head><body><h1>Cuu chuong cua so 7 la </h1><p> 7*1=7 </p><p> 7*2=14 </p>...<p> 7*9=63 </p></body></html>

$ curl -i "http://localhost:8080/code71/CuuChuongServlet?x=abc"
HTTP/1.1 200                      <- lỗi mà vẫn 200, không có Content-Type
Content-Length: 54

<html><head></head><body><h1>Co loi</h1></body></html>

$ curl -i "http://localhost:8080/code71/CuuChuongSua?x=7"
HTTP/1.1 200
Content-Type: text/html;charset=UTF-8
Content-Length: 302

<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Cửu chương</title></head><body><h1>Cửu chương của số 7</h1><p>7 × 1 = 7</p>...

$ curl -i "http://localhost:8080/code71/CuuChuongSua"
HTTP/1.1 400
Content-Type: text/html;charset=UTF-8

<!DOCTYPE html>...<h1>Tham số x phải là số nguyên</h1>...

$ curl -i http://localhost:8080/code71/Hello       (cũng vậy với /xin-chao)
HTTP/1.1 200
Content-Type: text/html;charset=UTF-8
Content-Length: 53

<html><head></head><body><h1>Hello</h1></body></html>

$ curl -i http://localhost:8080/code71/WEB-INF/web.xml
HTTP/1.1 404

$ curl -i "http://localhost:8080/code71goc/CuuChuongServlet?x=7"
HTTP/1.1 200
Content-Type: text/html;charset=ISO-8859-1      <- lỗi bảng mã của code mẫu
Content-Length: 205
```
Các số 205 và 302 byte trùng với số đo của bộ giả lập trong sách.

## Điểm cần chú ý khi đọc code
- `CuuChuongServlet` gọi `setContentType("text/html")` không kèm `charset`, nên Tomcat khai `ISO-8859-1`; in tiếng Việt có dấu sẽ thành dấu `?` (mục 7.4.5). Bản sửa: `CuuChuongServletSua.java`.
- Khối `catch (Exception e)` nuốt mọi lỗi và vẫn trả 200; bản sửa kiểm tham số ở biên và trả 400.
- Bảng mã phải đặt TRƯỚC `getWriter()`; đặt sau thì không còn tác dụng.
- `MaHoaFilter` và `web.xml` chữa bảng mã cho cả ứng dụng một lần thay vì sửa từng servlet.
- `HtmlThoat.thoat` phải được gọi trước khi in mọi dữ liệu người dùng gửi lên vào trang (mục 7.8.1); code mẫu in thẳng `x` là số nên chưa lộ lỗi XSS.
