# Code 7.5: Ứng dụng tra cứu theo MVC (dự án WebLTM21.16)

Ứng dụng tìm người theo tên, thiết kế theo MVC: `Search.jsp` gửi từ khóa tới `SearchServlet`, servlet giao việc cho luồng nền và trả ngay một mã việc; người dùng mở `DetailWithId.jsp?id=...` để xem kết quả. DAO giả lập ngủ 30 giây rồi lọc ba bản ghi viết sẵn; kèm bản DAO đọc MySQL bằng JDBC. Tương ứng **Chương 7, mục 7.9 Thiết kế theo mô hình MVC** (7.9.2 Code 7.5) và **mục 7.11.1** (trả mã việc ngay, xử lý ở nền) của giáo trình (Mã nguồn 7.20 tới 7.26).

## Các tệp
Bố cục giữ nguyên dự án Eclipse Dynamic Web Project kiểu cũ (`src/` và `WebContent/`).

| Tệp | Vai trò |
|---|---|
| `src/controller/SearchServlet.java` | code mẫu trên lớp (điều khiển), URL `/SearchServlet?Key=...`; nhánh đồng bộ để trong chú thích |
| `src/model/BO/ProccessingBO.java` | code mẫu: cấp mã `idN`, mỗi việc một luồng `Xuly`, kết quả cất trong `HashMap` |
| `src/model/BO/SearchBO.java` | code mẫu: chuyển lời gọi xuống DAO |
| `src/model/DAO/SearchDAO.java` | code mẫu: DAO giả lập (ngủ rồi lọc 3 bản ghi viết sẵn) |
| `src/model/Beans/Info.java` | code mẫu: bean 4 trường `name`, `sex`, `yearsold`, `other` |
| `src/model/DAO/SearchDAOJdbc.java` | giáo trình viết thêm: DAO đọc MySQL bằng JDBC, cùng chữ ký; mặc định CHƯA được gọi |
| `WebContent/Search.jsp` | code mẫu: biểu mẫu tìm kiếm, trang chào |
| `WebContent/DetailWithId.jsp` | code mẫu: xem kết quả theo `id` |
| `WebContent/Detail.jsp` | code mẫu: khung nhìn của nhánh đồng bộ (đang tắt) |
| `WebContent/WEB-INF/web.xml` | Servlet 4.0, trang chào `Search.jsp` |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`), Apache Tomcat 9 (`javax.servlet`; Tomcat 10+ không chạy được), `curl` hoặc trình duyệt. `JAVA_HOME` trỏ tới JDK. Bản JDBC cần thêm MySQL 8 và MySQL Connector/J 8.

## Biên dịch
Chạy từ trong thư mục này:
```bash
export CATALINA_HOME=/duong/dan/apache-tomcat-9.0.xx
mkdir -p build/code75/WEB-INF/classes
cp -R WebContent/. build/code75/
javac --release 14 -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d build/code75/WEB-INF/classes \
      src/controller/*.java src/model/BO/*.java src/model/Beans/*.java src/model/DAO/*.java
```
Windows (cmd):
```bat
set CATALINA_HOME=C:\apache-tomcat-9.0.xx
mkdir build\code75\WEB-INF\classes
xcopy /E /I WebContent build\code75
javac --release 14 -encoding UTF-8 -cp "%CATALINA_HOME%\lib\servlet-api.jar" -d build\code75\WEB-INF\classes src\controller\*.java src\model\BO\*.java src\model\Beans\*.java src\model\DAO\*.java
```

## Chạy
**Cách (a), dòng lệnh.** Độ trễ của DAO giả lập đặt bằng `dao.delay.ms` (mặc định 30000 như code gốc; đặt 3000 để thử nhanh):
```bash
cp -R build/code75 "$CATALINA_HOME/webapps/"     # hoặc: jar -cvf code75.war -C build/code75 . rồi chép code75.war
export CATALINA_OPTS="-Ddao.delay.ms=3000"        # hoặc ghi vào bin/setenv.sh
"$CATALINA_HOME/bin/startup.sh"
curl -i "http://localhost:8080/code75/SearchServlet?Key=Tuan"     # nhận mã việc, vd id1
curl -s "http://localhost:8080/code75/DetailWithId.jsp?id=id1"    # ngay lập tức: trang trống
sleep 4
curl -s "http://localhost:8080/code75/DetailWithId.jsp?id=id1"    # sau độ trễ: có kết quả
"$CATALINA_HOME/bin/shutdown.sh"
```
Windows: `xcopy /E /I build\code75 "%CATALINA_HOME%\webapps\code75"`, `set "CATALINA_OPTS=-Ddao.delay.ms=3000"` (hoặc ghi vào `bin\setenv.bat`), `startup.bat`. Trình duyệt: mở `http://localhost:8080/code75/` (trang chào `Search.jsp`).

**Cách (b), Eclipse:** File > Import > General > Existing Projects không dùng được vì thư mục không có `.project`; hãy tạo Dynamic Web Project mới với runtime Apache Tomcat v9.0, ở trang Web Module đặt Content directory là `WebContent` (bản Eclipse mới mặc định `src/main/webapp`), rồi chép `src/*` vào thư mục nguồn và `WebContent/*` vào thư mục nội dung. Đặt `-Ddao.delay.ms=3000` ở Servers > Tomcat v9.0 > Open launch configuration > Arguments > VM arguments. Run As > Run on Server.

### Bật bản JDBC (MySQL)
Máy kiểm của giáo trình KHÔNG có MySQL nên phần này chưa chạy trọn với CSDL thật (xem "Kết quả mong đợi").
1. Tạo CSDL và bảng:
   ```sql
   CREATE DATABASE ltm CHARACTER SET utf8mb4;
   USE ltm;
   CREATE TABLE info (name VARCHAR(50), sex VARCHAR(10), yearsold VARCHAR(5), other VARCHAR(100));
   INSERT INTO info VALUES ('PMTuan','Nam','43','Dep trai hoc gioi'), ('NTKhoi','Nam','51','Dep trai hoc gioi'),
                           ('LTMHanh','Nu','48','Dep gai hoc gioi');
   ```
2. Trong `src/model/BO/SearchBO.java`, thay dòng `return SearchDAO.getInfoList(key);` bằng:
   ```java
   try {
       return model.DAO.SearchDAOJdbc.getInfoList(key);
   } catch (java.sql.SQLException e) {
       throw new RuntimeException(e);
   }
   ```
3. Chép `mysql-connector-j-8.x.y.jar` vào **`$CATALINA_HOME/lib`** (Windows `%CATALINA_HOME%\lib`). Đặt trong `WEB-INF/lib` thì `DriverManager` KHÔNG tự tìm thấy trình điều khiển trên Tomcat 9 (lỗi `No suitable driver found`), trừ khi thêm `Class.forName("com.mysql.cj.jdbc.Driver");` trước lời gọi ở bước 2.
4. Đặt tài khoản CSDL rồi biên dịch, triển khai, khởi động lại như trên:
   ```bash
   export CATALINA_OPTS="-Ddb.url=jdbc:mysql://localhost:3306/ltm -Ddb.user=root -Ddb.pass=MAT_KHAU"
   ```

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| `dao.delay.ms` | 30000 (30 giây, như code gốc) | `CATALINA_OPTS` / `bin/setenv.sh` / VM arguments |
| `db.url` | `jdbc:mysql://localhost:3306/ltm?useUnicode=true&characterEncoding=UTF-8` | như trên |
| `db.user` / `db.pass` | `root` / rỗng | như trên |
| Bảng CSDL | `info(name, sex, yearsold, other)` | hằng `SQL` trong `SearchDAOJdbc.java` |
| Trang chào | `Search.jsp` | `WebContent/WEB-INF/web.xml` |

## Kết quả mong đợi
Phản hồi thật trên Tomcat 9.0.125 + JDK 17 (macOS), `dao.delay.ms=3000`, rút gọn:
```
$ curl -i "http://localhost:8080/code75/SearchServlet?Key=Tuan"
HTTP/1.1 200
Content-Length: 19                    <- không có Content-Type

Hay nho key nay:id1

$ curl -s ".../DetailWithId.jsp?id=id1"        (ngay lập tức)
<body>  </body>                       <- trống: chưa xong hay không có? không phân biệt được

$ curl -s ".../DetailWithId.jsp?id=id1"        (sau 4 giây)
Name: PMTuan<br>
Sex: Nam<br>
Years old: 43<br>
Other: Dep trai hoc gioi<br>
---------------------------<br>
```
`catalina.out` in `Bat dau` / `KetThuc` cho mỗi việc. Gọi `SearchServlet` không có `Key` vẫn nhận mã việc, nhưng luồng nền chết: `catalina.out` có `NullPointerException ... at model.DAO.SearchDAO.getInfoList(SearchDAO.java:27)` và trang kết quả trống mãi.

Bản JDBC (đã kiểm khi KHÔNG có MySQL, Connector/J 8.4.0): jar ở `WEB-INF/lib` cho `No suitable driver found for jdbc:mysql://...`; jar ở `$CATALINA_HOME/lib`, hoặc ở `WEB-INF/lib` kèm `Class.forName`, thì trình điều khiển nạp được và lỗi đổi thành `CommunicationsException: Communications link failure` (không có máy MySQL). Có MySQL với bảng trên, kết quả phải giống bản giả lập nhưng không có độ trễ.

## Điểm cần chú ý khi đọc code
- `SearchServlet` không kiểm `Key`: thiếu tham số thì `contains(null)` ném `NullPointerException` trong luồng nền, mã việc không bao giờ có kết quả (mục 7.9.2).
- `ProccessingBO`: `++count` và `HashMap` dùng chung giữa nhiều luồng mà không đồng bộ; mỗi yêu cầu một luồng mới, không giới hạn (mục 7.11). Bản sửa: Code 7.6.
- `DetailWithId.jsp` không phân biệt "đang xử lý" với "không tìm thấy"; `Detail.jsp` dùng phiên để chuyển dữ liệu một lần là thừa.
- JSP in thẳng dữ liệu bằng `<%= %>`, không thoát ký tự (mục 7.8.1).
- `SearchDAOJdbc` dùng `PreparedStatement` với tham số `?` và `try` với tài nguyên: chống tiêm SQL và không rò kết nối.
