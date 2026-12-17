# Code 7.4: Cookie và phiên

Hai servlet giữ trạng thái trên giao thức HTTP không trạng thái: một servlet đặt 3 cookie phiên và 3 cookie bền rồi liệt kê cookie trình duyệt gửi lên; một servlet đếm số lần ghé trang của từng người bằng `HttpSession`. Tương ứng **Chương 7, mục 7.7 Cookie và phiên** (7.7.1 Cookie, 7.7.2 Phiên với `HttpSession`) của giáo trình (Mã nguồn 7.16, 7.17).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `CookieServlet.java` | theo slide học phần, URL `/CookieServlet` |
| `DemLuotServlet.java` | giáo trình viết thêm, URL `/DemLuot` |

Không có `web.xml`: URL khai bằng `@WebServlet`.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl` và trình duyệt. `JAVA_HOME` trỏ tới JDK.

## Biên dịch
Chạy từ trong thư mục này:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code74/WEB-INF/classes
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d build/code74/WEB-INF/classes *.java
```
Windows (cmd):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code74\WEB-INF\classes
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code74\WEB-INF\classes *.java
```

## Chạy
**Cách (a), dòng lệnh.** `curl` chỉ giữ cookie khi có tệp hũ cookie (`-c` ghi, `-b` đọc):
```bash
cp -R build/code74 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code74.war -C build/code74 . rồi chép code74.war
"$CATALINA_HOME/bin/startup.sh"
curl -i -c hu.txt -b hu.txt http://localhost:8080/code74/CookieServlet   # lần 1
curl -s -c hu.txt -b hu.txt http://localhost:8080/code74/CookieServlet   # lần 2
curl -i -c hu2.txt -b hu2.txt http://localhost:8080/code74/DemLuot       # lần 1
curl -s -c hu2.txt -b hu2.txt http://localhost:8080/code74/DemLuot       # lần 2
"$CATALINA_HOME/bin/shutdown.sh"
```
Windows: `xcopy /E /I build\code74 "%CATALINA_HOME%\webapps\code74"`, rồi `startup.bat`; lệnh `curl` giống hệt (Windows 10 trở lên có sẵn `curl.exe`).

Trong trình duyệt: mở `CookieServlet` ba lần, lần ba sau khi đóng hẳn và mở lại trình duyệt: chỉ còn 3 cookie `Persistent-*`. Mở F12 > Network để xem `Set-Cookie` và cookie `JSESSIONID` khi gọi `DemLuot`.

**Cách (b), Eclipse:** Dynamic Web Project, runtime Apache Tomcat v9.0; chép hai tệp `.java` vào `src/main/java` (hoặc `src`), Run As > Run on Server.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Tuổi cookie bền | 3600 giây | `cookie.setMaxAge(3600)` trong `CookieServlet.java` |
| Hạn phiên im lặng | 30 phút | `session.setMaxInactiveInterval(30 * 60)` trong `DemLuotServlet.java` |
| Tên cookie phiên của Tomcat | `JSESSIONID` | do Tomcat đặt |

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), rút gọn, bỏ tiêu đề `Date`:
```
$ curl -i -c hu.txt -b hu.txt http://localhost:8080/code74/CookieServlet      (lần 1)
HTTP/1.1 200
Set-Cookie: Session-Cookie-0=Cookie-Value-S0
Set-Cookie: Persistent-Cookie-0=Cookie-Value-P0; Max-Age=3600; Expires=Thu, 17 Dec 2026 15:04:07 GMT
Set-Cookie: Session-Cookie-1=Cookie-Value-S1
... (đủ 6 dòng Set-Cookie)
Content-Type: text/html;charset=ISO-8859-1

<tr><th>Cookie Name</th><th>Cookie Value</th></tr>
<tr><th colspan="2">No cookies</th></tr>

$ curl -s -c hu.txt -b hu.txt http://localhost:8080/code74/CookieServlet      (lần 2)
<tr><td>Persistent-Cookie-0</td><td>Cookie-Value-P0</td></tr>
<tr><td>Persistent-Cookie-1</td><td>Cookie-Value-P1</td></tr>
<tr><td>Persistent-Cookie-2</td><td>Cookie-Value-P2</td></tr>
<tr><td>Session-Cookie-0</td><td>Cookie-Value-S0</td></tr>
<tr><td>Session-Cookie-1</td><td>Cookie-Value-S1</td></tr>
<tr><td>Session-Cookie-2</td><td>Cookie-Value-S2</td></tr>

$ curl -i -c hu2.txt -b hu2.txt http://localhost:8080/code74/DemLuot          (lần 1)
HTTP/1.1 200
Set-Cookie: JSESSIONID=26CA63204B73AB5D04C50B26FE54B1D6; Path=/code74; HttpOnly
Content-Type: text/html;charset=UTF-8

<p>Mã phiên: 26CA63204B73AB5D04C50B26FE54B1D6</p><p>Phiên mới: true</p><p>Bạn đã ghé trang này 1 lần.</p>

$ curl -s -c hu2.txt -b hu2.txt http://localhost:8080/code74/DemLuot          (lần 2)
<p>Mã phiên: 26CA63204B73AB5D04C50B26FE54B1D6</p><p>Phiên mới: false</p><p>Bạn đã ghé trang này 2 lần.</p>
```
Gọi `DemLuot` không kèm `-b` thì mỗi lần là một phiên mới, luôn "1 lần". Mã phiên và thời điểm `Expires` khác nhau mỗi lần chạy.

## Điểm cần chú ý khi đọc code
- Lần gọi đầu bảng trống: `request.getCookies()` chỉ chứa cookie trình duyệt GỬI LÊN trong yêu cầu này, không chứa cookie vừa đặt bằng `addCookie` (mục 7.7.1).
- Cookie không gọi `setMaxAge` là cookie phiên, mất khi đóng trình duyệt; cookie có `Max-Age` được ghi xuống đĩa.
- `CookieServlet` in thẳng tên và giá trị cookie vào HTML, không thoát ký tự; cookie do người dùng sửa được nên cần `HtmlThoat` (Code 7.1).
- `DemLuotServlet` không tự tạo cookie: `getSession()` khiến Tomcat đặt `JSESSIONID` (có `HttpOnly`), dữ liệu nằm ở máy chủ (mục 7.7.2).
- Đọc rồi ghi `soLan` không nguyên tử: hai thẻ của cùng người dùng gửi cùng lúc có thể mất một lượt đếm.
