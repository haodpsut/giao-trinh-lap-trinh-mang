package Buoi02;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Code 4.3: bản trên lớp ghi cứng host "vnexpress.net",
// cổng 80, tài nguyên "/"; ở đây là ba đối số, mặc định như bản trên lớp.
public class GetHTMLUsingTCP {

	public static void main(String[] args) {
        // Tách biệt host và tài nguyên cần lấy
        String host = args.length > 0 ? args[0] : "vnexpress.net";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 80;
        String resource = args.length > 2 ? args[2] : "/";

        try (
            // 1. Tạo kết nối TCP Socket đến server
            Socket socket = new Socket(host, port);
            // 2. Tạo luồng gửi dữ liệu (Request)
            PrintWriter out = new PrintWriter(socket.getOutputStream(),
                    true);
            // 3. Tạo luồng nhận dữ liệu (Response)
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), "UTF-8"))
        ) {
            // 4. Gửi HTTP GET Request theo chuẩn HTTP/1.1
            out.print("GET " + resource + " HTTP/1.1\r\n");
            out.print("Host: " + host + "\r\n");
            // Yêu cầu server đóng kết nối sau khi gửi xong
            out.print("Connection: close\r\n");
            out.print("\r\n"); // Dòng trống kết thúc Request Header
            out.flush();

            // 5. Đọc và hiển thị phản hồi (cả Header và HTML)
            String ans = "";
            String line;
            while ((line = in.readLine()) != null) {
                ans+=line;
            }
            System.out.println(ans);

        } catch (Exception e) {
            e.printStackTrace();
        }
	}

}
