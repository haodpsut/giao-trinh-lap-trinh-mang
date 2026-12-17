# Code 7.7: Chuyển việc nặng sang máy xử lý qua TCP

Đưa việc tìm kiếm chậm ra khỏi Tomcat: một **máy xử lý** riêng (`XuLyServer`, máy chủ TCP mỗi kết nối một luồng) nhận lệnh `TIM <từ khóa>`, gọi `SearchBO` rồi trả các dòng `KQ ...` và `HET <số dòng>`; worker của Code 7.6 trong Tomcat là máy khách TCP (`TcpSearchBO`). Tương ứng **Chương 7, mục 7.11.4 Code 7.7: chuyển việc nặng sang máy xử lý qua TCP** của giáo trình (Mã nguồn 7.32, 7.33).

## Các tệp
Cả hai tệp do giáo trình viết thêm.

| Tệp | Vai trò |
|---|---|
| `src/tcp/XuLyServer.java` | máy xử lý, chạy NGOÀI Tomcat bằng `java`; cổng mặc định 9090 |
| `src/model/BO/TcpSearchBO.java` | phía máy khách TCP, chạy trong worker của Tomcat; được `ProccessingBOSua` (Code 7.6) gọi khi có `-Dxuly.tcp` |

Giao thức dòng văn bản UTF-8, mỗi kết nối một lệnh:
```
C: TIM Tuan
S: KQ PMTuan;Nam;43;Dep trai hoc gioi      (0 hoặc nhiều dòng KQ)
S: HET 1                                    (số dòng KQ, để máy khách tự kiểm)
```

**Phụ thuộc ra ngoài thư mục (bắt buộc):** `XuLyServer` dùng `Info`, `SearchBO`, `SearchDAO` của `../Code7.5`; phía Tomcat là ứng dụng của Code 7.6 (`../Code7.6`) cộng Code 7.5. Giữ ba thư mục `Code7.5`, `Code7.6`, `Code7.7` cạnh nhau như trong kho.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl`; `nc` (netcat) nếu muốn gõ tay giao thức. `JAVA_HOME` trỏ tới JDK.

## Biên dịch
Chạy từ trong thư mục này. Máy xử lý không cần jar servlet:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/xuly
javac --release 14 -encoding UTF-8 -d build/xuly ../Code7.5/src/model/Beans/Info.java \
      ../Code7.5/src/model/BO/SearchBO.java ../Code7.5/src/model/DAO/SearchDAO.java src/tcp/XuLyServer.java
# ung dung web (Code 7.5 + 7.6 + TcpSearchBO)
mkdir -p build/code77/WEB-INF/classes
cp -R ../Code7.5/WebContent/. build/code77/
cp -R ../Code7.6/WebContent/. build/code77/
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d build/code77/WEB-INF/classes \
      ../Code7.5/src/controller/*.java ../Code7.5/src/model/BO/*.java ../Code7.5/src/model/Beans/*.java \
      ../Code7.5/src/model/DAO/*.java ../Code7.6/src/controller/*.java ../Code7.6/src/model/BO/*.java \
      src/model/BO/*.java
```
Windows (cmd, mỗi lệnh `javac` một dòng):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\xuly
javac --release 14 -encoding UTF-8 -d build\xuly ..\Code7.5\src\model\Beans\Info.java ..\Code7.5\src\model\BO\SearchBO.java ..\Code7.5\src\model\DAO\SearchDAO.java src\tcp\XuLyServer.java
mkdir build\code77\WEB-INF\classes
xcopy /E /I ..\Code7.5\WebContent build\code77
xcopy /E /I /Y ..\Code7.6\WebContent build\code77
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code77\WEB-INF\classes ..\Code7.5\src\controller\*.java ..\Code7.5\src\model\BO\*.java ..\Code7.5\src\model\Beans\*.java ..\Code7.5\src\model\DAO\*.java ..\Code7.6\src\controller\*.java ..\Code7.6\src\model\BO\*.java src\model\BO\*.java
```

## Chạy
**Bước 1, máy xử lý** (cửa sổ dòng lệnh riêng; độ trễ `dao.delay.ms` giờ thuộc về tiến trình NÀY, không thuộc Tomcat):
```bash
java -Ddao.delay.ms=3000 -cp build/xuly tcp.XuLyServer 9090
printf 'TIM Tuan\n' | nc localhost 9090      # thử giao thức, ở cửa sổ khác
```
Windows: `java -Ddao.delay.ms=3000 -cp build\xuly tcp.XuLyServer 9090`.

**Bước 2, Tomcat trỏ tới máy xử lý** bằng `-Dxuly.tcp=host:port`. Tạo tệp `$CATALINA_HOME/bin/setenv.sh`:
```bash
CATALINA_OPTS="$CATALINA_OPTS -Dxuly.tcp=localhost:9090"
```
Windows: tệp `%CATALINA_HOME%\bin\setenv.bat` với dòng `set "CATALINA_OPTS=%CATALINA_OPTS% -Dxuly.tcp=localhost:9090"`. (Hoặc `export CATALINA_OPTS=...` / `set "CATALINA_OPTS=..."` ngay trước khi khởi động.) Rồi triển khai và gọi:
```bash
cp -R build/code77 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code77.war -C build/code77 . rồi chép code77.war
"$CATALINA_HOME/bin/startup.sh"
curl -i "http://localhost:8080/code77/SearchSua?Key=Tuan"
sleep 4
curl -s "http://localhost:8080/code77/DetailWithIdSua.jsp?id=id1"
"$CATALINA_HOME/bin/shutdown.sh"                 # rồi Ctrl+C ở cửa sổ máy xử lý
```
Nhớ xóa dòng `xuly.tcp` trong `setenv.sh` khi quay lại chạy Code 7.6 tại chỗ.

**Cách (b), Eclipse:** dùng dự án của Code 7.6 (đã gồm `TcpSearchBO`), thêm `-Dxuly.tcp=localhost:9090` vào VM arguments của Tomcat v9.0 (Servers > Open launch configuration > Arguments). Chạy `XuLyServer` bằng chuột phải tệp > Run As > Java Application, đối số chương trình `9090`, VM arguments `-Ddao.delay.ms=3000`; sau đó Run on Server.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng máy xử lý | 9090 | đối số đầu tiên của `XuLyServer` (0: hệ điều hành chọn cổng trống) |
| `dao.delay.ms` (ở máy xử lý) | 30000 | `-D` khi chạy `XuLyServer` |
| `xuly.tcp` (ở Tomcat) | không đặt: Code 7.6 tìm tại chỗ | `bin/setenv.sh` / `setenv.bat` / `CATALINA_OPTS` / VM arguments |
| `xuly.timeout.ms` (ở Tomcat) | 60000 (hạn chờ đọc) | như `xuly.tcp` |
| Hạn kết nối TCP | 3000 ms | hằng trong `TcpSearchBO.java` |
| `worker.count`, `worker.queue` | 4, 100 | xem Code 7.6 |

## Kết quả mong đợi
Chạy thật trên Tomcat 9.0.125 + JDK 17 (macOS), máy xử lý `dao.delay.ms=3000`, Tomcat KHÔNG đặt `dao.delay.ms` (tức 30 giây nếu tìm tại chỗ):
```
$ java -Ddao.delay.ms=3000 -cp build/xuly tcp.XuLyServer 9090
XuLyServer nghe o cong 9090

$ printf 'TIM Tuan\n' | nc localhost 9090          (trả sau khoảng 3 giây)
KQ PMTuan;Nam;43;Dep trai hoc gioi
HET 1
$ printf 'TIM an\n' | nc localhost 9090
KQ PMTuan;Nam;43;Dep trai hoc gioi
KQ LTMHanh;Nu;48;Dep gai hoc gioi
HET 2
$ printf 'XIN chao\n' | nc localhost 9090
LOI lenh khong hop le

$ curl -i "http://localhost:8080/code77/SearchSua?Key=Tuan"
HTTP/1.1 302
Location: DetailWithIdSua.jsp?id=id1
$ curl -s ".../DetailWithIdSua.jsp?id=id1"        (sau 4 giây)
	Name: PMTuan<br>
	Sex: Nam<br>
	Years old: 43<br>
	Other: Dep trai hoc gioi<br>
```
Kết quả có sau khoảng 3 giây (độ trễ của máy xử lý) chứ không phải 30 giây, chứng tỏ việc chạy qua TCP. Tắt máy xử lý rồi tìm lại thì trang kết quả hiện `Xử lý gặp lỗi, hãy tìm lại.` (worker bắt `IOException` khi không kết nối được).

## Điểm cần chú ý khi đọc code
- Dòng `HET <số dòng>` cho máy khách phát hiện trả lời cụt; thiếu hoặc sai số thì `TcpSearchBO` ném `IOException` và việc chuyển sang `LOI` (mục 7.11.4).
- Máy khách đặt hạn kết nối (3 giây) và hạn đọc (`xuly.timeout.ms`): không có hạn thì một máy xử lý treo giữ worker mãi mãi.
- Cả hai phía khai UTF-8 tường minh cho luồng ký tự, không dựa vào bảng mã mặc định của máy.
- `XuLyServer` là máy chủ mỗi kết nối một luồng như Chương 5, không giới hạn số luồng; số luồng thật bị chặn bởi số worker của Tomcat gọi tới.
- Muốn tăng sức xử lý thì thêm máy xử lý, không phải thêm Tomcat; chỉ máy xử lý mới chạm CSDL.
