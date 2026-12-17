# Mã nguồn Giáo trình Lập trình Mạng

Kho: https://github.com/haodpsut/giao-trinh-lap-trinh-mang

Mã nguồn đi kèm *Giáo trình Lập trình Mạng* (Trường Đại học Bách khoa, Đại học Đà Nẵng). Mỗi bộ chương trình được đánh số theo chương như trong sách: **Code 5.3** là bộ thứ ba của Chương 5, nằm trong thư mục `ch05/Code5.3`. Mỗi thư mục có `README.md` riêng ghi cách biên dịch, cách chạy, cấu hình và kết quả mong đợi.

## Yêu cầu chung

- JDK 14 trở lên. Mọi chương trình biên dịch với `javac --release 14` (đúng bộ thư viện Java 14).
- Apache Tomcat **9** cho Chương 7 (gói `javax.servlet`; Tomcat 10 trở lên dùng `jakarta.servlet`, không chạy được).
- MySQL 8 và Connector/J 8 cho các bài JDBC (Code 3.2, bản JDBC của Code 7.5).
- Các bài chụp và phát màn hình (Chương 5, 6) cần máy có màn hình.

Hướng dẫn cài đặt chi tiết: Phụ lục A của giáo trình.

## Thư viện servlet

Để biên dịch servlet ngoài Tomcat cần `javax.servlet-api-4.0.1.jar` (khi chạy trên Tomcat thì đã có sẵn). Tệp này không có trong kho; tải về thư mục `lib/`:

```bash
curl -L -o lib/javax.servlet-api-4.0.1.jar \
  https://repo1.maven.org/maven2/javax/servlet/javax.servlet-api/4.0.1/javax.servlet-api-4.0.1.jar
```

## Danh sách các bộ Code

| Chương | Bộ | Nội dung |
|---|---|---|
| 1 | [Code 1.1](ch01/Code1.1/) | Bài toán chia sẻ video (băng thông) |
| 2 | [Code 2.1](ch02/Code2.1/) | Kiểm tra lỗi bằng bit chẵn lẻ và khối chẵn lẻ |
| 3 | [Code 3.1](ch03/Code3.1/) | Giao tiếp qua Pipe (hai luồng, rồi hai tiến trình) |
| 3 | [Code 3.2](ch03/Code3.2/) | Truy xuất MySQL bằng JDBC |
| 4 | [Code 4.1](ch04/Code4.1/) | Mọi địa chỉ IP của một tên miền |
| 4 | [Code 4.2](ch04/Code4.2/) | Tên máy, IP của localhost và mọi IP của máy |
| 4 | [Code 4.3](ch04/Code4.3/) | Lấy HTML của một trang web bằng socket và bằng URLConnection |
| 4 | [Code 4.4](ch04/Code4.4/) | Tải tệp bằng URLConnection (một luồng và nhiều luồng) |
| 5 | [Code 5.1](ch05/Code5.1/) | Server ngày giờ TCP (một luồng, bản sửa, đa luồng) |
| 5 | [Code 5.2](ch05/Code5.2/) | Truyền tệp TCP tới nhiều client |
| 5 | [Code 5.3](ch05/Code5.3/) | Cờ ca-rô trực tuyến qua TCP |
| 5 | [Code 5.4](ch05/Code5.4/) | Phát trực tiếp màn hình qua TCP, trường hợp 1 (không tối ưu) |
| 5 | [Code 5.5](ch05/Code5.5/) | Phát màn hình qua TCP, trường hợp 2 (tối ưu theo băng thông) |
| 5 | [Code 5.6](ch05/Code5.6/) | Phát màn hình qua TCP, trường hợp 3 (tối ưu bằng nén) |
| 6 | [Code 6.1](ch06/Code6.1/) | Gửi một chuỗi qua UDP, nhận lại chuỗi viết hoa |
| 6 | [Code 6.2](ch06/Code6.2/) | Bảng tỷ giá ngoại tệ qua UDP |
| 6 | [Code 6.3](ch06/Code6.3/) | Phát màn hình qua UDP, phiên bản 1 (chia khung, không đánh số) |
| 6 | [Code 6.4](ch06/Code6.4/) | Phát màn hình qua UDP, phiên bản 2 (có số gói, có thời hạn chờ) |
| 6 | [Code 6.5](ch06/Code6.5/) | Phát màn hình qua UDP, phiên bản 3 (tiêu đề 16 byte, ráp theo vị trí) |
| 6 | [Code 6.6](ch06/Code6.6/) | So sánh UDP với TCP trên cùng một máy |
| 7 | [Code 7.1](ch07/Code7.1/) | Servlet đầu tiên, biểu mẫu và bảng cửu chương |
| 7 | [Code 7.2](ch07/Code7.2/) | Đọc tiêu đề yêu cầu và nén trang bằng gzip |
| 7 | [Code 7.3](ch07/Code7.3/) | Servlet trả về một ảnh |
| 7 | [Code 7.4](ch07/Code7.4/) | Cookie và phiên |
| 7 | [Code 7.5](ch07/Code7.5/) | Ứng dụng tra cứu theo MVC (dự án WebLTM21.16) |
| 7 | [Code 7.6](ch07/Code7.6/) | Bể worker an toàn đa luồng (bản sửa của Code 7.5) |
| 7 | [Code 7.7](ch07/Code7.7/) | Chuyển việc nặng sang máy xử lý qua TCP |

Bốn bộ dùng lại mã của bộ bên cạnh nên cần tải **cả kho** và giữ nguyên cấu trúc thư mục: Code 5.4 và 5.6 (dùng Code 5.5), Code 7.6 và 7.7 (dùng Code 7.5). README của từng bộ ghi lệnh biên dịch kèm.


## Dùng với Eclipse

Nhập mỗi bộ Code như một dự án Java (Chương 7: Dynamic Web Project) và đặt *Compiler compliance level* là 14. README của từng bộ ghi các bước cụ thể.

## Giấy phép

Mã nguồn phát hành theo giấy phép MIT, xem tệp [LICENSE](LICENSE).
