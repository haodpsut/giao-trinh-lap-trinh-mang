package Buoi02;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

// Code 4.3, server thử cho thực nghiệm: một web server HTTP/1.1
// rất nhỏ viết bằng ServerSocket, chạy trên máy mình, mô phỏng các phản
// ứng của web server thật để thử client mà KHÔNG cần Internet.
//   /          200, trang HTML nhiều dòng (tiếng Việt, UTF-8)
//   /cu        301 sang https:// (như vnexpress.net ở cổng 80)
//   /chuyen    301 sang http:// cùng server (client đi tiếp được)
//   /chan-bot  403 nếu thiếu User-Agent hoặc User-Agent chứa "Java"
//   /nen       gửi gzip nếu client khai Accept-Encoding: gzip
//   /khoi      Transfer-Encoding: chunked
//   /tep/N     N byte nhị phân; hỗ trợ HEAD và Range (tải đa luồng)
// HTTP/1.1 thiếu Host -> 400. Không có "Connection: close" thì giữ kết
// nối thêm KEEP_MS mili giây chờ yêu cầu kế tiếp (keep-alive).
// Chạy: java Buoi02.MiniWebServer [cổng]   (mặc định 8080)
public class MiniWebServer {

	public static int KEEP_MS = 1500;

	public static final String HTML = "<!DOCTYPE html>\n<html>\n<head>\n"
			+ "<meta charset=\"utf-8\">\n<title>Trang thử</title>\n"
			+ "</head>\n<body>\n<h1>Xin chào lớp Lập trình mạng</h1>\n"
			+ "<p>Trang này do MiniWebServer trả về.</p>\n"
			+ "<p>Đà Nẵng, Việt Nam</p>\n</body>\n</html>\n";

	// nội dung tệp N byte: dãy giả ngẫu nhiên cố định, kiểm được
	public static byte[] tep(int n) {
		byte[] b = new byte[n];
		long x = 12345;
		for (int i = 0; i < n; i++) {
			x = x * 6364136223846793005L + 1442695040888963407L;
			b[i] = (byte) (x >>> 56);
		}
		return b;
	}

	public static ServerSocket batDau(int port) throws IOException {
		ServerSocket ss = new ServerSocket(port);
		Thread t = new Thread(() -> {
			while (!ss.isClosed()) {
				try {
					Socket s = ss.accept();
					new Thread(() -> phucVu(s)).start();
				} catch (IOException e) {
					return; // server đã đóng
				}
			}
		});
		t.setDaemon(true);
		t.start();
		return ss;
	}

	static String docDong(InputStream in) throws IOException {
		StringBuilder sb = new StringBuilder();
		int c;
		while ((c = in.read()) != -1 && c != '\n') {
			if (c != '\r') sb.append((char) c);
		}
		return (c == -1 && sb.length() == 0) ? null : sb.toString();
	}

	static void phucVu(Socket s) {
		try (s) {
			InputStream in = new BufferedInputStream(s.getInputStream());
			OutputStream out = s.getOutputStream();
			while (true) {
				String dau = docDong(in);
				if (dau == null) return;
				Map<String, String> h = new HashMap<>();
				for (String d = docDong(in); d != null && !d.isEmpty();
						d = docDong(in)) {
					int k = d.indexOf(':');
					if (k > 0) h.put(d.substring(0, k).trim().toLowerCase(),
							d.substring(k + 1).trim());
				}
				String[] p = dau.split(" ");
				boolean giu = p.length == 3 && p[2].equals("HTTP/1.1")
						&& !"close".equalsIgnoreCase(h.get("connection"));
				traLoi(p, h, out);
				out.flush();
				if (!giu) return;
				s.setSoTimeout(KEEP_MS); // keep-alive: chờ yêu cầu kế
			}
		} catch (SocketTimeoutException e) {
			// hết thời gian keep-alive: đóng kết nối
		} catch (IOException e) {
			// client đóng ngang
		}
	}

	static void gui(OutputStream out, String trangThai, String loai,
			byte[] than, String them, boolean coThan) throws IOException {
		String t = "HTTP/1.1 " + trangThai + "\r\n"
				+ "Server: MiniWebServer\r\n"
				+ "Content-Type: " + loai + "\r\n"
				+ "Content-Length: " + than.length + "\r\n" + them + "\r\n";
		out.write(t.getBytes(StandardCharsets.US_ASCII));
		if (coThan) out.write(than);
	}

	static byte[] html(String s) {
		return s.getBytes(StandardCharsets.UTF_8);
	}

	static void traLoi(String[] p, Map<String, String> h, OutputStream out)
			throws IOException {
		String kieuHtml = "text/html; charset=utf-8";
		if (p.length != 3 || !p[2].startsWith("HTTP/")) {
			gui(out, "400 Bad Request", kieuHtml,
					html("<h1>400: sai dòng yêu cầu</h1>\n"), "", true);
			return;
		}
		//@hostA
		if (p[2].equals("HTTP/1.1") && !h.containsKey("host")) {
			// RFC 9112: yêu cầu HTTP/1.1 thiếu Host phải bị từ chối 400
			gui(out, "400 Bad Request", kieuHtml,
					html("<h1>400: thiếu tiêu đề Host</h1>\n"), "", true);
			return;
		}
		//@hostB
		boolean coThan = !p[0].equals("HEAD");
		String path = p[1];
		String host = h.getOrDefault("host", "localhost");
		String ua = h.getOrDefault("user-agent", "");
		if (path.equals("/")) {
			gui(out, "200 OK", kieuHtml, html(HTML), "", coThan);
		} else if (path.equals("/cu") || path.equals("/chuyen")) {
			String moi = (path.equals("/cu") ? "https://" : "http://")
					+ host + "/";
			gui(out, "301 Moved Permanently", kieuHtml,
					html("<a href=\"" + moi + "\">Moved</a>\n"),
					"Location: " + moi + "\r\n", coThan);
		} else if (path.equals("/chan-bot")) {
			if (ua.isEmpty() || ua.contains("Java")) {
				gui(out, "403 Forbidden", kieuHtml,
						html("<h1>403: không phục vụ robot</h1>\n"), "", coThan);
			} else {
				gui(out, "200 OK", kieuHtml, html(HTML), "", coThan);
			}
		} else if (path.equals("/nen")) {
			if (h.getOrDefault("accept-encoding", "").contains("gzip")) {
				ByteArrayOutputStream b = new ByteArrayOutputStream();
				try (GZIPOutputStream gz = new GZIPOutputStream(b)) {
					gz.write(html(HTML));
				}
				gui(out, "200 OK", kieuHtml, b.toByteArray(),
						"Content-Encoding: gzip\r\n", coThan);
			} else {
				gui(out, "200 OK", kieuHtml, html(HTML), "", coThan);
			}
		} else if (path.equals("/khoi")) {
			String t = "HTTP/1.1 200 OK\r\nServer: MiniWebServer\r\n"
					+ "Content-Type: " + kieuHtml + "\r\n"
					+ "Transfer-Encoding: chunked\r\n\r\n";
			out.write(t.getBytes(StandardCharsets.US_ASCII));
			byte[] b = html(HTML);
			int nua = b.length / 2;
			for (int[] k : new int[][] { { 0, nua }, { nua, b.length } }) {
				int n = k[1] - k[0];
				out.write((Integer.toHexString(n) + "\r\n")
						.getBytes(StandardCharsets.US_ASCII));
				out.write(b, k[0], n);
				out.write("\r\n".getBytes(StandardCharsets.US_ASCII));
			}
			out.write("0\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
		} else if (path.startsWith("/tep/")) {
			byte[] b = tep(Integer.parseInt(path.substring(5)));
			String r = h.get("range"); // dạng "bytes=a-b"
			if (r != null && r.startsWith("bytes=")) {
				String[] ab = r.substring(6).split("-");
				int a = Integer.parseInt(ab[0]);
				int z = ab.length > 1 && !ab[1].isEmpty()
						? Math.min(Integer.parseInt(ab[1]), b.length - 1)
						: b.length - 1;
				byte[] doan = java.util.Arrays.copyOfRange(b, a, z + 1);
				gui(out, "206 Partial Content", "application/octet-stream",
						doan, "Content-Range: bytes " + a + "-" + z + "/"
								+ b.length + "\r\n", coThan);
			} else {
				gui(out, "200 OK", "application/octet-stream", b,
						"Accept-Ranges: bytes\r\n", coThan);
			}
		} else {
			gui(out, "404 Not Found", kieuHtml,
					html("<h1>404: không có " + path + "</h1>\n"), "", coThan);
		}
	}

	public static void main(String[] args) throws Exception {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
		ServerSocket ss = batDau(port);
		System.out.println("MiniWebServer chạy ở cổng " + ss.getLocalPort()
				+ "; Ctrl+C để dừng");
		Thread.currentThread().join(); // chạy tới khi bị dừng
	}
}
