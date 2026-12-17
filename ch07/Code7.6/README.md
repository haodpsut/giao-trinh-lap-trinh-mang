# Code 7.6: Bể worker an toàn đa luồng (bản sửa của Code 7.5)

Bản sửa phần xử lý nền của Code 7.5: mã việc nguyên tử (`AtomicLong`), bảng kết quả đồng thời (`ConcurrentHashMap`), bể worker có số luồng cố định và hàng đợi có giới hạn (đầy thì trả 503), trạng thái việc tường minh, mẫu POST/Redirect/GET, trang kết quả tự tải lại, và tắt bể khi gỡ ứng dụng. Tương ứng **Chương 7, mục 7.11.3 Code 7.6: bể worker an toàn đa luồng** của giáo trình (Mã nguồn 7.27 tới 7.31).

## Các tệp
Mọi tệp ở đây do giáo trình viết thêm (không thuộc code mẫu trên lớp).

| Tệp | Vai trò |
|---|---|
| `src/model/BO/ProccessingBOSua.java` | bể worker, bảng việc, trạng thái `DANG_XU_LY` / `XONG` / `LOI`, dọn việc cũ |
| `src/controller/SearchServletSua.java` | điều khiển, URL `/SearchSua?Key=...`: kiểm `Key`, giao việc, chuyển hướng 302; hàng đợi đầy thì 503 + `Retry-After` |
| `src/controller/VongDoiWorker.java` | `@WebListener`: dọn việc đã xong quá 10 phút, tắt bể khi Tomcat gỡ ứng dụng |
| `WebContent/DetailWithIdSua.jsp` | trang kết quả, phân biệt 4 trường hợp, tự tải lại mỗi 2 giây khi đang xử lý |

**Phụ thuộc ra ngoài thư mục (bắt buộc):** code dùng `model.Beans.Info`, `model.BO.SearchBO`, `model.DAO.SearchDAO` của `../Code7.5` và `model.BO.TcpSearchBO` của `../Code7.7` (lớp này chỉ được gọi khi đặt `-Dxuly.tcp`, nhưng phải có để biên dịch). Vì vậy giữ nguyên ba thư mục `Code7.5`, `Code7.6`, `Code7.7` cạnh nhau như trong kho; ứng dụng dựng dưới đây gồm cả Code 7.5 để so sánh hai bản.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl` hoặc trình duyệt. `JAVA_HOME` trỏ tới JDK.

## Biên dịch
Chạy từ trong thư mục này:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code76/WEB-INF/classes
cp -R ../Code7.5/WebContent/. build/code76/
cp -R WebContent/. build/code76/
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d build/code76/WEB-INF/classes \
      ../Code7.5/src/controller/*.java ../Code7.5/src/model/BO/*.java ../Code7.5/src/model/Beans/*.java \
      ../Code7.5/src/model/DAO/*.java ../Code7.7/src/model/BO/TcpSearchBO.java \
      src/controller/*.java src/model/BO/*.java
```
Windows (cmd, một dòng `javac`):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code76\WEB-INF\classes
xcopy /E /I ..\Code7.5\WebContent build\code76
xcopy /E /I /Y WebContent build\code76
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code76\WEB-INF\classes ..\Code7.5\src\controller\*.java ..\Code7.5\src\model\BO\*.java ..\Code7.5\src\model\Beans\*.java ..\Code7.5\src\model\DAO\*.java ..\Code7.7\src\model\BO\TcpSearchBO.java src\controller\*.java src\model\BO\*.java
```

## Chạy
**Cách (a), dòng lệnh:**
```bash
cp -R build/code76 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code76.war -C build/code76 . rồi chép code76.war
export CATALINA_OPTS="-Ddao.delay.ms=3000"        # thử 503: thêm -Dworker.count=1 -Dworker.queue=2
"$CATALINA_HOME/bin/startup.sh"
curl -i "http://localhost:8080/code76/SearchSua?Key=Tuan"            # 302 sang trang kết quả
curl -i "http://localhost:8080/code76/DetailWithIdSua.jsp?id=id1"    # Đang xử lý, Refresh: 2
sleep 4
curl -s "http://localhost:8080/code76/DetailWithIdSua.jsp?id=id1"    # có kết quả
curl -i "http://localhost:8080/code76/SearchSua"                     # 400
curl -i "http://localhost:8080/code76/DetailWithIdSua.jsp?id=id999"  # 404
"$CATALINA_HOME/bin/shutdown.sh"
```
Bắn nhiều yêu cầu cùng lúc để thấy 503 (khi đặt `-Dworker.count=1 -Dworker.queue=2`):
```bash
for n in 1 2 3 4 5 6; do curl -s -o /dev/null -w "%{http_code}\n" "http://localhost:8080/code76/SearchSua?Key=a&n=$n" & done; wait
```
Windows: `xcopy /E /I build\code76 "%CATALINA_HOME%\webapps\code76"`, `set "CATALINA_OPTS=-Ddao.delay.ms=3000"` (hoặc ghi vào `bin\setenv.bat`), `startup.bat`. Trình duyệt: mở `http://localhost:8080/code76/SearchSua?Key=Tuan`, trang tự chuyển sang kết quả và tự tải lại tới khi xong.

**Cách (b), Eclipse:** tạo một Dynamic Web Project (runtime Apache Tomcat v9.0, Content directory `WebContent`), chép vào thư mục nguồn: `Code7.5/src/*`, `Code7.6/src/*` và `Code7.7/src/model/BO/TcpSearchBO.java` (vào gói `model.BO`); chép vào thư mục nội dung: `Code7.5/WebContent/*` và `Code7.6/WebContent/DetailWithIdSua.jsp`. Thuộc tính `-D...` đặt ở Servers > Tomcat v9.0 > Open launch configuration > Arguments > VM arguments. Run As > Run on Server.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| `worker.count` | 4 luồng worker | `CATALINA_OPTS` / `bin/setenv.sh` / VM arguments |
| `worker.queue` | 100 việc chờ | như trên |
| `dao.delay.ms` | 30000 | như trên (của `SearchDAO`, Code 7.5) |
| `xuly.tcp` | không đặt: tìm tại chỗ | `host:port` của máy xử lý TCP, xem Code 7.7 |
| Độ dài `Key` | 1 tới 50 ký tự | `SearchServletSua.java` |
| `Retry-After` khi 503 | 10 giây | `SearchServletSua.java` |
| Dọn việc đã xong | quá 10 phút, kiểm mỗi phút | `VongDoiWorker.java` |
| Chu kỳ tự tải lại trang | 2 giây | `DetailWithIdSua.jsp` |

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), `dao.delay.ms=3000`, rút gọn, bỏ `Date`:
```
$ curl -i "http://localhost:8080/code76/SearchSua?Key=Tuan"
HTTP/1.1 302
Location: DetailWithIdSua.jsp?id=id1
Content-Length: 0

$ curl -i "http://localhost:8080/code76/DetailWithIdSua.jsp?id=id1"     (ngay lập tức)
HTTP/1.1 200
Refresh: 2
Content-Type: text/html;charset=UTF-8
...<p>Đang xử lý, trang tự tải lại sau 2 giây...</p>

$ curl -s ".../DetailWithIdSua.jsp?id=id1"                              (sau 4 giây)
	Name: PMTuan<br>
	Sex: Nam<br>
	Years old: 43<br>
	Other: Dep trai hoc gioi<br>

$ curl -i ".../SearchSua"                    ->  HTTP/1.1 400   (trang lỗi của Tomcat)
$ curl -i ".../DetailWithIdSua.jsp?id=id999" ->  HTTP/1.1 404   <p>Không có việc nào mang mã này (sai mã hoặc đã quá hạn).</p>
$ SearchSua?Key=xyz, chờ xong              ->  <p>Không tìm thấy ai.</p>
```
Với `-Dworker.count=1 -Dworker.queue=2`, sáu yêu cầu cùng lúc cho `302 302 302 503 503 503` (một việc đang chạy, hai việc trong hàng đợi), và trả lời 503 có `Retry-After: 10`. Khi `shutdown.sh`, `catalina.out` không có cảnh báo luồng mồ côi của ứng dụng. Ứng dụng này cũng chứa Code 7.5 (`/code76/SearchServlet`) để so sánh hai bản.

## Điểm cần chú ý khi đọc code
- `Viec` được đặt vào bảng TRƯỚC khi giao cho bể, nên trang kết quả không bao giờ gặp mã có thật mà chưa có việc.
- Các trường của `Viec` là `volatile`: luồng worker ghi, luồng của Tomcat đọc (mục 7.11.3).
- Hàng đợi có giới hạn biến quá tải thành 503 có hẹn giờ thay vì tạo thêm luồng tới khi hết bộ nhớ; bể không làm việc nhanh hơn: việc thứ 50 với 4 worker và 30 giây mỗi việc vẫn chờ khoảng 390 giây (mục 7.12).
- POST/Redirect/GET: tải lại trang kết quả không giao thêm việc như `SearchServlet` của Code 7.5.
- `VongDoiWorker.contextDestroyed` tắt bể khi gỡ ứng dụng; thiếu nó thì mỗi lần triển khai lại để lại luồng cũ.
