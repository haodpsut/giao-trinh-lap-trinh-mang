# Code 7.3: Servlet trả về một ảnh

Servlet vẽ chữ "Hello" lên ảnh 400x400 bằng Java 2D rồi ghi ảnh PNG thẳng vào luồng trả lời; kèm bản sửa. Tương ứng **Chương 7, mục 7.6 Ghi tiêu đề trả lời và sinh ảnh động** (7.6.2 Code 7.3, 7.6.3 Phân tích) của giáo trình (Mã nguồn 7.14, 7.15).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `GetImageServlet.java` | code mẫu trên lớp, URL `/GetImageServlet`; giữ nguyên lỗi để phân tích |
| `GetImageServletSua.java` | bản sửa do giáo trình viết, URL `/GetImageSua` |

Không có `web.xml`: URL khai bằng `@WebServlet`.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl` hoặc trình duyệt. `JAVA_HOME` trỏ tới JDK. Không cần màn hình: chỉ vẽ lên `BufferedImage`, nhưng trên máy chủ không có màn hình (Linux không có X) nên chạy Tomcat với `-Djava.awt.headless=true`.

## Biên dịch
Chạy từ trong thư mục này:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code73/WEB-INF/classes
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d build/code73/WEB-INF/classes *.java
```
Windows (cmd):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code73\WEB-INF\classes
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code73\WEB-INF\classes *.java
```

## Chạy
**Cách (a), dòng lệnh:**
```bash
cp -R build/code73 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code73.war -C build/code73 . rồi chép code73.war
export CATALINA_OPTS="-Djava.awt.headless=true"
"$CATALINA_HOME/bin/startup.sh"
curl -s -D - -o goc.png http://localhost:8080/code73/GetImageServlet
curl -s -D - -o sua.png http://localhost:8080/code73/GetImageSua
"$CATALINA_HOME/bin/shutdown.sh"
```
Windows: `xcopy /E /I build\code73 "%CATALINA_HOME%\webapps\code73"`, `set "CATALINA_OPTS=-Djava.awt.headless=true"`, rồi `startup.bat`. Có thể ghi `CATALINA_OPTS` vào `bin/setenv.sh` (Windows: `bin\setenv.bat`). Mở hai URL trên bằng trình duyệt để xem ảnh.

**Cách (b), Eclipse:** Dynamic Web Project, runtime Apache Tomcat v9.0; chép hai tệp `.java` vào `src/main/java` (hoặc `src`), Run As > Run on Server, rồi mở `http://localhost:8080/<tên dự án>/GetImageServlet`.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Kích thước ảnh, màu, chữ, cỡ chữ | 400x400, nền xám nhạt, chữ xanh "Hello" | hằng trong code |
| Phông chữ (code mẫu) | `Edwardian Script ITC` (chỉ có trên Windows cài Office) | hằng trong `GetImageServlet.java` |
| Phông chữ (bản sửa) | thử `Edwardian Script ITC`, rồi `Brush Script MT`, cuối cùng `Font.SERIF` | đối số của `chonPhongChu` |
| `java.awt.headless` | không đặt | `CATALINA_OPTS` hoặc `bin/setenv.sh` |

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), bỏ tiêu đề `Date`:
```
$ curl -s -D - -o goc.png http://localhost:8080/code73/GetImageServlet
HTTP/1.1 200
Content-Type: image/apng
Transfer-Encoding: chunked
$ file goc.png
goc.png: PNG image data, 400 x 400, 8-bit/color RGBA, non-interlaced      (6603 byte)

$ curl -s -D - -o sua.png http://localhost:8080/code73/GetImageSua
HTTP/1.1 200
Cache-Control: max-age=3600
Content-Type: image/png
Transfer-Encoding: chunked
$ file sua.png
sua.png: PNG image data, 400 x 400, 8-bit/color RGB, non-interlaced       (10531 byte)
```
Ảnh là chữ "Hello" màu xanh trên nền xám. Trên macOS bản sửa chọn được `Brush Script MT` (chữ viết tay); bản gốc không có `Edwardian Script ITC` nên Java lặng lẽ thay bằng phông chữ đứng (không chân) cỡ 200, rộng hơn nên ảnh chỉ còn "Hell", chữ "o" bị cắt ra ngoài mép phải; khác hẳn ảnh trên Windows. Số byte của ảnh phụ thuộc phông có trên máy.

## Điểm cần chú ý khi đọc code
- Khai sai kiểu MIME: `image/apng` trong khi ghi PNG tĩnh; bản sửa khai `image/png` (mục 7.6.3).
- Phông chỉ có trên Windows: Java không báo lỗi mà thay phông, "đúng trên máy phát triển, sai lặng lẽ trên máy triển khai". Bản sửa chọn theo danh sách ưu tiên và lùi về `Font.SERIF`.
- `TYPE_4BYTE_ABGR` mang kênh alpha thừa; bản sửa dùng `TYPE_INT_RGB`.
- `Graphics` không được `dispose()`; bản sửa giải phóng trong `finally`.
- Ảnh giống hệt nhau mỗi lần nên bản sửa cho trình duyệt giữ một giờ (`Cache-Control: max-age=3600`). Ảnh bản sửa lớn hơn vì khử răng cưa ở mép chữ.
