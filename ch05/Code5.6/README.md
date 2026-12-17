# Code 5.6: phát màn hình qua TCP, trường hợp 3 (tối ưu bằng nén)

Server chia mỗi khung thành ô 80 x 80 điểm ảnh, chỉ gửi các ô đổi so với khung trước (mỗi ô là một JPEG nhỏ, chất lượng chọn được), mỗi 50 khung gửi một khung khoá đủ mọi ô; client giữ một tấm ảnh và vẽ đè các ô nhận được. Tương ứng **Chương 5, mục 5.7.3 Trường hợp 3: tối ưu bằng nén (Code 5.6)** của giáo trình (Mã nguồn 5.15, 5.16).

## Các tệp
| Tệp | Vai trò |
|---|---|
| `ScreenServerNen.java` | Server: nhận kết nối, mỗi client một luồng `XulyNen` |
| `XulyNen.java` | Mã hoá một khung thành các ô thay đổi (Mã nguồn 5.15) và vòng gửi |
| `ScreenClientNen.java` | Client Swing: ghép các ô lên tấm ảnh (Mã nguồn 5.16) |

Cả ba tệp do giáo trình viết. **Phụ thuộc Code 5.5:** dùng `ScreenServerBangThong.chup`, `ScreenServerBangThong.maHoa` và `ScreenClientBangThong.nhanKhung` trong thư mục `../Code5.5`, nên phải biên dịch kèm thư mục đó.

## Yêu cầu
JDK 14 trở lên (biên dịch `--release 14`). Server cần màn hình thật; trên macOS cấp quyền **Screen Recording** cho Terminal hoặc IDE (System Settings, Privacy & Security), nếu không ảnh chỉ có hình nền. Client cần màn hình (Swing). Cần thư mục `Code5.5` nằm cạnh thư mục này.

## Biên dịch
```bash
javac --release 14 -encoding UTF-8 -d out *.java ../Code5.5/*.java
```
Trên Windows: `javac --release 14 -encoding UTF-8 -d out *.java ..\Code5.5\*.java`.

## Chạy
Client phải biết **kích thước màn hình của máy server** (đối số 3, 4) để tấm ảnh khớp các ô. Lấy kích thước đó trên máy server bằng `jshell`:
```bash
jshell
jshell> java.awt.Toolkit.getDefaultToolkit().getScreenSize()
$1 ==> java.awt.Dimension[width=1512,height=982]
```
(Đây là kích thước theo hệ toạ độ của Java, có thể khác độ phân giải vật lý khi màn hình có tỉ lệ phóng 125 %, 150 % hoặc Retina.)

**Trên một máy** (hai cửa sổ dòng lệnh, server trước):
```bash
java -cp out Buoi07.ScreenServerNen 5557 0.6 10            # cổng, chất lượng JPEG, fps
java -cp out Buoi07.ScreenClientNen localhost 5557 1512 982 # máy, cổng, rộng, cao
```
**Hai máy trong cùng mạng LAN:** máy A chạy server; tìm IP của A bằng `ipconfig` (Windows), `ipconfig getifaddr en0` (macOS), `ip addr` (Linux). Máy B chạy `java -cp out Buoi07.ScreenClientNen <IP của A> 5557 <rộng> <cao>`. Mở TCP cổng 5557 chiều vào trên tường lửa của A.

## Cấu hình
| Tham số | Mặc định | Đổi ở đâu |
|---|---|---|
| Cổng server | 5557 | đối số 1 của `ScreenServerNen` |
| Chất lượng JPEG (0 tới 1) | 0.6 | đối số 2 của `ScreenServerNen` |
| Tốc độ khung tối đa | 10 khung/giây | đối số 3 của `ScreenServerNen` |
| Máy / cổng (client) | `localhost` / 5557 | đối số 1, 2 của `ScreenClientNen` |
| Kích thước tấm ảnh | 1920 x 1080 | đối số 3, 4 của `ScreenClientNen` |
| Cạnh ô, chu kỳ khung khoá | 80 px, 50 khung | `O`, `CHU_KY_KHOA` trong `XulyNen.java` |

## Kết quả mong đợi
Cửa sổ "Share Screen (truong hop 3)" hiện màn hình máy A. Khi màn hình đứng yên, mỗi khung chỉ vài ô (vài KB); khi cuộn trang hay chạy video, gần như mọi ô đổi và số byte còn lớn hơn Code 5.4 vì phần đầu JPEG của từng ô. Nếu đối số 3, 4 nhỏ hơn màn hình nguồn, phần ảnh bên phải và bên dưới bị cắt; lớn hơn thì có viền đen. Số đo đối chiếu (từ `DoPhatManHinh` trong `Code5.4`, ảnh tổng hợp 1280 x 720): `TH3 q0.6: TB 10355 B, khoa 180417, trung vi khac 3957, PSNR 34.0`, so với khoảng 111 548 B mỗi khung của trường hợp 1.

## Điểm cần chú ý khi đọc code
- Gói một khung: `[int độ dài][short số ô]{[short ox][short oy][int n][n byte JPEG]}*`; số ô được điền vào 2 byte đầu sau khi mã hoá xong.
- `khac` so từng điểm ảnh của ô với khung trước; khung khoá định kỳ giúp client mới vào có đủ ảnh.
- Tấm ảnh được khoá (`synchronized (tam)`) giữa luồng mạng ghép ô và luồng giao diện vẽ.
- Mỗi ô 80 x 80 mang phần đầu JPEG khoảng 700 byte: nội dung đổi toàn màn hình thì nén ô thua nén cả khung (mục 5.7.4).
