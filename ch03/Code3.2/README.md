# Code 3.2: Truy xuất MySQL bằng JDBC

Chương trình dòng lệnh thêm, xóa, sửa, xem bảng `Students` của CSDL MySQL `studentmanagement` qua JDBC, viết lại bài tập 1 và 2 của slide bằng `PreparedStatement` và `try` có tài nguyên; kèm một chương trình kiểm (`KiemSQL`) không cần MySQL. Tương ứng **Chương 3, mục 3.5.2 Cơ sở dữ liệu: MySQL và JDBC** của giáo trình (Mã nguồn 3.6, 3.7, 3.8).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `csdl.sql` | Tạo CSDL `studentmanagement`, bảng `Students` với 2 hàng mẫu, và tài khoản `ltm` chỉ có quyền trên CSDL này. |
| `Ketnoi.java` | Bản viết lại chương trình `Ketnoi` của slide (giữ menu 1. Them, 2. Xoa, 3. Sua, 4. Ketthuc), gọi qua `StudentDAO`. Cần MySQL. |
| `model/DAO/KetNoiCSDL.java` | Nơi duy nhất giữ URL, tài khoản, mật khẩu (Mã nguồn 3.6). |
| `model/DAO/StudentDAO.java` | Các câu lệnh SQL bằng `PreparedStatement` (Mã nguồn 3.7, 3.8). |
| `model/Beans/Student.java` | Một hàng của bảng: getter, setter, `tinhAver()`. |
| `KiemSQL.java` | Chương trình kiểm do giáo trình viết, **không cần MySQL**: dựng lại cách ghép chuỗi SQL của slide để thấy lỗ hổng chèn mã SQL, so với `PreparedStatement`, kiểm phép chia nguyên, và lỗi khi thiếu driver. |

## Yêu cầu
- JDK 14 trở lên (biên dịch `--release 14`).
- Để chạy `Ketnoi`: MySQL Server 8 đang chạy ở `localhost:3306`, và driver **MySQL Connector/J 8** (tệp `mysql-connector-j-8.0.33.jar` hoặc bản 8.x khác).
- `KiemSQL` chỉ cần JDK.

## Biên dịch
Chạy từ trong thư mục này. Biên dịch **không** cần tệp jar của driver (code chỉ dùng `java.sql`).
```bash
javac --release 14 -encoding UTF-8 -d out Ketnoi.java KiemSQL.java model/DAO/*.java model/Beans/*.java
```
Windows (cmd):
```bat
javac --release 14 -encoding UTF-8 -d out Ketnoi.java KiemSQL.java model\DAO\*.java model\Beans\*.java
```

## Chạy
### Phần không cần MySQL
```bash
java -cp out KiemSQL
```
Chạy **không** kèm jar driver trong classpath: một phép kiểm của nó cố ý gọi `DriverManager` khi thiếu driver và chờ lỗi `No suitable driver found`. Có driver trong classpath thì phép đó báo `HONG`.

### Chạy `Ketnoi` với MySQL
1. Tạo CSDL, bảng và tài khoản `ltm` (đăng nhập bằng `root` hoặc một tài khoản quản trị):
   ```bash
   mysql -u root -p --default-character-set=utf8mb4 < csdl.sql
   ```
   Windows PowerShell không có toán tử `<`; dùng `cmd` với lệnh trên, hoặc
   `mysql -u root -p --default-character-set=utf8mb4 -e "source csdl.sql"`, hoặc mở `csdl.sql` trong MySQL Workbench rồi chạy.
2. Tải Connector/J 8: trang https://dev.mysql.com/downloads/connector/j/ (chọn "Platform Independent", giải nén lấy tệp `.jar`), hoặc tải thẳng từ Maven Central:
   https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
   Đặt tệp jar vào thư mục này.
3. Chạy, truyền **đủ ba đối số** URL, tài khoản, mật khẩu (thiếu một đối số là chương trình bỏ qua cả ba và dùng `root` mật khẩu rỗng):
   ```bash
   java -cp "out:mysql-connector-j-8.0.33.jar" Ketnoi "jdbc:mysql://localhost:3306/studentmanagement?characterEncoding=UTF-8" ltm ltm2026
   ```
   Windows (dấu `;` thay `:` trong classpath):
   ```bat
   java -cp "out;mysql-connector-j-8.0.33.jar" Ketnoi "jdbc:mysql://localhost:3306/studentmanagement?characterEncoding=UTF-8" ltm ltm2026
   ```
4. Chọn `1` để thêm (nhập ID, tên, ba điểm), `2` xóa theo ID, `3` sửa, `4` thoát. Tên nhập bằng `sc.next()` nên chỉ đọc **một từ**, không có dấu cách.

## Cấu hình
Lấy từ `model/DAO/KetNoiCSDL.java` và `csdl.sql`:

| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| URL JDBC | `jdbc:mysql://localhost:3306/studentmanagement?characterEncoding=UTF-8` | đối số 1 của `Ketnoi` (hoặc biến `url` trong `KetNoiCSDL.java`) |
| Tài khoản | `root` | đối số 2 |
| Mật khẩu | rỗng | đối số 3 |
| Lớp driver | `com.mysql.cj.jdbc.Driver` (Connector/J 8; JDBC 4 tự nạp khi jar có trong classpath) | hằng `DRIVER` |
| Host, cổng MySQL | `localhost`, `3306` | trong URL |
| Tên CSDL | `studentmanagement` | `csdl.sql` và URL |
| Tài khoản ứng dụng | `ltm` / `ltm2026`, quyền SELECT, INSERT, UPDATE, DELETE trên `studentmanagement.*` | `csdl.sql` (nên đổi mật khẩu nếu MySQL dùng chung) |

Giá trị mặc định `root` mật khẩu rỗng chỉ để giống slide; hãy dùng tài khoản `ltm` như ở bước 3. Nếu MySQL báo `Public Key Retrieval is not allowed`, thêm `&allowPublicKeyRetrieval=true` vào cuối URL.

## Kết quả mong đợi
Đầu ra thật của `java -cp out KiemSQL`:
```
Insert into students values(1,"An",9,8,8,8)
Insert into students values(2,"B",0,0,0,0),(99,"X",7,7,7,7)
Update students set Name = "An",Math = 9,Phys=8,Chem=8,Aver=8 where ID=1
Update students set Name = "X",Aver=10#",Math = 9,Phys=8,Chem=8,Aver=8 where ID=1
kiem ten co chu y lam INSERT them mot hang: DAT
kiem dau # bien menh de where thanh chu thich: DAT
kiem PreparedStatement: 6 + 6 dau ? va khong chua du lieu: DAT
Aver slide = 8, tinhAver = 8.33
kiem chia nguyen 25/3 = 8, chia thuc 8.33: DAT
khong co driver: No suitable driver found for jdbc:mysql://localhost:3306/studentmanagement?characterEncoding=UTF-8 (SQLState 08001)
kiem thieu driver thi DriverManager bao No suitable driver: DAT
KiemSQL: tat ca phep tu kiem DAT
```
`Ketnoi` khi MySQL chạy đúng (theo code và dữ liệu của `csdl.sql`): dòng `Cot: [ID, Name, Math, Phys, Chem, Aver]`, hai hàng `1 An 9 8 8 8.33` và `2 Bình 7 6 8 7.0`, rồi menu.

Thông báo lỗi thường gặp (đầu ra thật):
- Quên jar driver trong classpath: `Loi CSDL (SQLState 08001): No suitable driver found for jdbc:mysql://...`
- Có driver nhưng MySQL chưa chạy: `Loi CSDL (SQLState 08S01): Communications link failure`

## Điểm cần chú ý khi đọc code
- Code của slide ghép chuỗi để tạo câu SQL: một "tên" như `B",0,0,0,0),(99,"X` chèn thêm một hàng, `X",Aver=10#` biến `where` thành chú thích và sửa mọi hàng. `StudentDAO` dùng `PreparedStatement`, tên chỉ là giá trị của dấu `?` (bảng câu SQL trong mục 3.5.2).
- Slide tính điểm trung bình bằng chia nguyên: (9 + 8 + 8)/3 = 8; `Student.tinhAver()` chia cho 3.0 ra 8.33.
- Slide dùng `catch (Exception e) {}` ở ngoài cùng; `Ketnoi` in `SQLState` và thông báo lỗi.
- Mọi `Connection`, `PreparedStatement`, `ResultSet` được đóng bằng `try` có tài nguyên.
- Slide dùng driver Connector/J 5.1 (`com.mysql.jdbc.Driver`); bản 8 đổi tên lớp thành `com.mysql.cj.jdbc.Driver` và không cần `Class.forName`.
