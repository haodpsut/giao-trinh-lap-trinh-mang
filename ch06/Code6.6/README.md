# Code 6.6: so sánh UDP với TCP trên cùng một máy

Một chương trình duy nhất tự dựng cả bên gửi lẫn bên nhận trên localhost và đo: (1) thời gian một lần hỏi đáp 64 byte bằng UDP, TCP giữ kết nối, TCP mở kết nối mới mỗi lần; (2) thông lượng và tỉ lệ byte đến nơi khi gửi 32 MiB chia thành thông điệp 512 tới 65 000 byte. Tương ứng **Chương 6, mục 6.6 So sánh UDP với TCP** (6.6.2 Code 6.6: đo trên cùng một máy) của giáo trình (Mã nguồn 6.16).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `SoSanhUdpTcp.java` | Chương trình đo do giáo trình viết (không phải code mẫu của học phần); lớp nằm ở gói mặc định |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần màn hình, không cần máy thứ hai; chạy khoảng 10 giây, dùng các cổng trống ngẫu nhiên trên `127.0.0.1`.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
```bash
java -cp out SoSanhUdpTcp
```
Đối số `--tex` (chỉ dùng khi dựng sách) ghi thêm ba tệp `so-sosanh.tex`, `bang-sosanh.tex`, `thongluong.dat` vào thư mục hiện tại.

## Cấu hình
Chương trình không nhận tham số ngoài `--tex`. Các hằng đổi trong mã nguồn:

| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Số lần hỏi đáp được đo | 2000 | `LAN` trong `SoSanhUdpTcp.java` |
| Số lần chạy làm nóng | 300 | `NONG` |
| Tổng dữ liệu đo thông lượng | 32 MiB | `TONG` |
| Địa chỉ | loopback `127.0.0.1` | `LH` |

## Kết quả mong đợi
Đầu ra thật (macOS, JDK 17, Apple Silicon; mỗi lần chạy và mỗi máy cho số khác nhau, nhất là cột thông lượng):
```
hoi dap 64 B, 2000 lan (micro giay, trung vi / p99):
  UDP 27.0 / 66.9
  TCP giu ket noi 14.6 / 43.8
  TCP ket noi moi 87.8 / 589.6
s=  512: UDP 0.61 Gbit/s, den 100.0%; TCP 3.33 Gbit/s
s= 1472: UDP 1.89 Gbit/s, den 91.2%; TCP 9.81 Gbit/s
s= 8192: UDP 10.19 Gbit/s, den 100.0%; TCP 3.52 Gbit/s
s=32768: UDP 24.09 Gbit/s, den 100.0%; TCP 38.81 Gbit/s
s=65000: UDP 32.11 Gbit/s, den 98.8%; TCP 52.62 Gbit/s
kiem TCP ket noi moi cham hon TCP giu ket noi: DAT
```
Điều ổn định giữa các lần chạy là thứ tự: TCP mở kết nối mới chậm hơn rõ rệt so với TCP giữ kết nối (dòng `kiem ...: DAT`); tỉ lệ UDP đến nơi có lúc dưới 100 %.

## Điểm cần chú ý khi đọc code
- Localhost không có đường truyền thật: gói UDP "mất" ở đây là do **bộ đệm nhận tràn** khi bên gửi nhanh hơn bên nhận, không phải mất trên dây (chú thích đầu tệp).
- Phía gửi UDP gửi liên tục, không chờ, không điều tốc (Mã nguồn 6.16); TCP tự điều tốc nên luôn đến đủ.
- Chi phí bắt tay ba bước hiện rõ ở dòng "TCP ket noi moi": đó là cái giá nếu mỗi lần hỏi tỷ giá lại mở một `Socket`.
- Trung vị và phân vị 99 được in cạnh nhau: đuôi p99 cho thấy độ dao động mà trung bình che mất.
