# Code 4.2: Tên máy, IP của localhost và mọi IP của máy

Chương trình in tên máy, địa chỉ do `InetAddress.getLocalHost()` trả về, địa chỉ loopback, rồi duyệt từng giao diện mạng (`NetworkInterface`) để in **mọi** địa chỉ IP của máy kèm loại địa chỉ (loopback, link-local, riêng, toàn cục). Tương ứng **Chương 4, mục 4.4 Tên máy, IP của localhost và mọi IP của máy** (4.4.3 Chương trình in mọi địa chỉ IP của máy) của giáo trình (Mã nguồn 4.1, 4.2).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `GetLocalIPAddresses.java` | Code dùng trên lớp, gói `Buoi03`: gộp hai việc B (IP của localhost) và C (mọi IP của máy) của học phần vào một chương trình; hàm `loai` xếp loại một địa chỉ. |

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Không cần Internet, không cần màn hình đồ họa.

## Biên dịch
Chạy từ trong thư mục này (giống nhau trên macOS, Linux và Windows):
```bash
javac --release 14 -encoding UTF-8 -d out *.java
```

## Chạy
```bash
java -cp out Buoi03.GetLocalIPAddresses

# che địa chỉ bằng dấu * (dùng khi chụp màn hình nộp bài)
java -cp out Buoi03.GetLocalIPAddresses --an
```
Trên Windows, nếu chữ tiếng Việt hiện sai, chạy `chcp 65001` trong cửa sổ lệnh trước.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| `--an` | tắt (in địa chỉ thật) | đối số đầu tiên |

## Kết quả mong đợi
Đầu ra thật với `--an` trên máy macOS soạn giáo trình (rút gọn; tên máy đã thay). Số giao diện, tên giao diện (`lo0`, `en0` trên macOS; `lo`, `eth0`, `wlan0` trên Linux; tên dài trên Windows) và số địa chỉ khác nhau theo từng máy:
```
Tên máy: may-cua-ban
getLocalHost(): ***.**.***.*** [IPv4 toàn cục]
127.0.0.1 luôn là chính máy này: localhost/127.0.0.1
utun3 (utun3) đang bật
    ****:*:*:*:****:***:****:***%utun*  [IPv6 link-local]
...
en0 (en0) đang bật
    ****:*:*:*:**:****:****:****%*n*  [IPv6 link-local]
    ***.**.***.***  [IPv4 toàn cục]
lo0 (lo0) đang bật, loopback
    ****:*:*:*:*:*:*:*%lo*  [IPv6 link-local]
Tổng: 8 giao diện, 11 địa chỉ IP
```
Máy trong mạng LAN thường thấy địa chỉ loại `IPv4 riêng (LAN)` (dải 10.x, 172.16-31.x, 192.168.x).

## Điểm cần chú ý khi đọc code
- `getLocalHost()` chỉ trả về **một** địa chỉ do hệ điều hành chọn, có thể là loopback hoặc một địa chỉ bất kỳ; muốn biết mọi địa chỉ phải duyệt `NetworkInterface` (mục 4.4.2, bẫy "Tin rằng máy chỉ có một IP" ở mục 4.9).
- Một máy thường có nhiều giao diện và mỗi giao diện có thể có cả IPv4 lẫn IPv6; địa chỉ IPv6 link-local mang hậu tố `%tên-giao-diện`.
- `loai` dựa vào các phương thức `isLoopbackAddress`, `isLinkLocalAddress`, `isSiteLocalAddress` của `InetAddress`; còn lại xếp là toàn cục.
- `--an` thay mọi chữ số thập lục phân (0-9, a-f) bằng `*`, nên cả chữ a-f trong tên giao diện sau dấu `%` cũng bị che. Ngược lại, `--an` **không** che dòng `Tên máy`; tên máy do nhà mạng đặt có thể chứa chính địa chỉ IP, nên xem lại trước khi chụp màn hình.
