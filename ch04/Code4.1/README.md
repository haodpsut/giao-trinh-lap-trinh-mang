# Code 4.1: Mọi địa chỉ IP của một tên miền

Chương trình in mọi địa chỉ IP của một tên miền bằng `InetAddress.getAllByName`, kèm bản sửa tra nhiều tên một lần, ghi loại địa chỉ (IPv4, IPv6), đo thời gian tra và báo lỗi rõ ràng. Tương ứng **Chương 4, mục 4.5 Mọi địa chỉ IP của một tên miền** (4.5.1, 4.5.2) của giáo trình (Mã nguồn 4.3, 4.4).

## Các tệp
Mọi lớp nằm trong gói `Buoi03`.

| Tệp | Vai trò |
|---|---|
| `GetIPFromHostName.java` | Code mẫu dùng trên lớp (Mã nguồn 4.3). Bản trên lớp ghi cứng `yahoo.com`; ở đây tên miền là đối số, mặc định vẫn là `yahoo.com`. Giữ nguyên `catch` rỗng để phân tích. |
| `GetIPFromHostName2.java` | Bản sửa do giáo trình viết (Mã nguồn 4.4). |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Tra tên miền thật (vd `yahoo.com`) cần Internet và DNS; các ví dụ `localhost`, chuỗi IP và tên `.invalid` dưới đây chạy được khi không có mạng.

## Biên dịch
Chạy từ trong thư mục này (giống nhau trên macOS, Linux và Windows). Tệp khai báo `package Buoi03`; `-d out` tự tạo `out/Buoi03/`:
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
```bash
# bản trên lớp: một tên miền (mặc định yahoo.com, cần Internet)
java -cp out Buoi03.GetIPFromHostName
java -cp out Buoi03.GetIPFromHostName localhost
java -cp out Buoi03.GetIPFromHostName khongco.invalid

# bản sửa: nhiều tên một lần (mặc định yahoo.com)
java -cp out Buoi03.GetIPFromHostName2 localhost 127.0.0.1 ::1 khongco.invalid
java -cp out Buoi03.GetIPFromHostName2 yahoo.com google.com yahoo.com
```
Trên Windows, nếu chữ tiếng Việt của bản sửa hiện sai, chạy `chcp 65001` trong cửa sổ lệnh trước.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Tên miền (bản trên lớp) | `yahoo.com` | đối số đầu tiên |
| Danh sách tên miền (bản sửa) | `yahoo.com` | mọi đối số |
| Thời gian lưu đệm DNS của JVM | theo JDK | thuộc tính bảo mật `networkaddress.cache.ttl`, `networkaddress.cache.negative.ttl` (mục 4.3.2) |

## Kết quả mong đợi
Đầu ra thật, máy không cần Internet:
```
$ java -cp out Buoi03.GetIPFromHostName localhost
127.0.0.1
0:0:0:0:0:0:0:1

$ java -cp out Buoi03.GetIPFromHostName khongco.invalid
(không in dòng nào, kết thúc như thành công)

$ java -cp out Buoi03.GetIPFromHostName2 localhost 127.0.0.1 ::1 khongco.invalid
localhost: 2 địa chỉ, tra mất 6 ms
  IPv4  127.0.0.1
  IPv6  0:0:0:0:0:0:0:1
127.0.0.1: 1 địa chỉ, tra mất 0 ms
  IPv4  127.0.0.1
::1: 1 địa chỉ, tra mất 0 ms
  IPv6  0:0:0:0:0:0:0:1
khongco.invalid: không phân giải được (khongco.invalid: nodename nor servname provided, or not known)
```
Có Internet, lệnh `GetIPFromHostName2 yahoo.com google.com yahoo.com` trên máy soạn giáo trình in (bỏ các dòng địa chỉ): `yahoo.com: 12 địa chỉ, tra mất 143 ms`, `google.com: 10 địa chỉ, tra mất 38 ms`, rồi lần tra lại `yahoo.com: 12 địa chỉ, tra mất 0 ms` nhờ bộ đệm.

Thông báo lỗi sau dấu `(` do hệ điều hành trả về, khác nhau giữa macOS, Linux và Windows. Với tên miền thật, số địa chỉ và chính các địa chỉ khác nhau theo máy, mạng và thời điểm (mục 4.5.2).

## Điểm cần chú ý khi đọc code
- Một chuỗi IP (vd `127.0.0.1`) cho đúng một địa chỉ, Java không hỏi DNS; một tên có thể cho nhiều bản ghi `A` (IPv4) và `AAAA` (IPv6).
- `catch (Exception e) {}` của bản trên lớp nuốt mọi lỗi: tên không tồn tại thì in 0 dòng, người dùng không phân biệt được với máy mất mạng. Bản sửa in thông báo.
- Bắt `Exception` quá rộng che cả lỗi lập trình; `getAllByName` chỉ khai báo `UnknownHostException`, bản sửa bắt đúng lớp đó.
- Tra cùng một tên lần hai thường gần 0 ms nhờ bộ đệm DNS của JVM và hệ điều hành (bài tập "Đo bộ đệm DNS", mục 4.13).
