package Buoi02;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Code 4.3, bản sửa của GetHTMLUsingTCP: giữ xuống dòng,
// tách dòng trạng thái và tiêu đề, theo chuyển hướng http://, đọc
// đúng Content-Length hoặc chunked, lấy bảng mã từ Content-Type.
// Chạy: java Buoi02.GetHTMLUsingTCP2 [host] [cổng] [tài nguyên]
public class GetHTMLUsingTCP2 {

	// Đọc một dòng tiêu đề (ASCII) kết thúc bằng CRLF, bỏ CRLF
	static String docDong(InputStream in) throws IOException {
		StringBuilder sb = new StringBuilder();
		int c;
		while ((c = in.read()) != -1 && c != '\n') {
			if (c != '\r') sb.append((char) c);
		}
		return sb.toString();
	}

	// Thân kiểu chunked: "độ dài hex CRLF dữ liệu CRLF", hết khi độ dài 0
	static byte[] docChunked(InputStream in) throws IOException {
		ByteArrayOutputStream ra = new ByteArrayOutputStream();
		while (true) {
			String dong = docDong(in).split(";")[0].trim();
			int n = Integer.parseInt(dong, 16);
			if (n == 0) break;
			ra.write(in.readNBytes(n));
			docDong(in); // CRLF sau mỗi khúc
		}
		return ra.toByteArray();
	}

	//@guiA
	public static String layHTML(String host, int port, String path)
			throws IOException {
		for (int lan = 0; lan < 5; lan++) { // tối đa 5 lần chuyển hướng
			try (Socket s = new Socket()) {
				s.connect(new InetSocketAddress(host, port), 5000);
				s.setSoTimeout(10000); // không chờ mãi nếu server im
				String req = "GET " + path + " HTTP/1.1\r\n"
						+ "Host: " + host + (port == 80 ? "" : ":" + port)
						+ "\r\n"
						+ "User-Agent: Mozilla/5.0 (GiaoTrinhLTM)\r\n"
						+ "Accept: text/html\r\n"
						+ "Accept-Encoding: identity\r\n" // không nén
						+ "Connection: close\r\n"
						+ "\r\n"; // dòng trống: hết phần tiêu đề
				OutputStream out = s.getOutputStream();
				out.write(req.getBytes(StandardCharsets.US_ASCII));
				out.flush();
				//@guiB
				//@docA
				InputStream in = new BufferedInputStream(s.getInputStream());
				String trangThai = docDong(in); // "HTTP/1.1 200 OK"
				int ma = Integer.parseInt(trangThai.split(" ")[1]);
				Map<String, String> h = new HashMap<>();
				for (String d = docDong(in); !d.isEmpty(); d = docDong(in)) {
					int k = d.indexOf(':');
					h.put(d.substring(0, k).trim().toLowerCase(),
							d.substring(k + 1).trim());
				}
				System.out.println("<< " + trangThai);
				if (ma >= 300 && ma < 400 && h.containsKey("location")) {
					String loc = h.get("location");
					System.out.println("   chuyển hướng tới " + loc);
					if (loc.startsWith("https:")) {
						throw new IOException("server đòi HTTPS: cần TLS"
								+ " (SSLSocket) hoặc URLConnection");
					}
					URL u = new URL(new URL("http", host, port, path), loc);
					host = u.getHost();
					port = u.getPort() < 0 ? 80 : u.getPort();
					path = u.getFile().isEmpty() ? "/" : u.getFile();
					continue;
				}
				byte[] than;
				if ("chunked".equalsIgnoreCase(h.get("transfer-encoding"))) {
					than = docChunked(in);
				} else if (h.containsKey("content-length")) {
					than = in.readNBytes(
							Integer.parseInt(h.get("content-length")));
				} else {
					than = in.readAllBytes(); // đọc tới khi server đóng
				}
				return new String(than, bangMa(h.get("content-type")));
				//@docB
			}
		}
		throw new IOException("chuyển hướng quá 5 lần");
	}

	// "text/html; charset=utf-8" -> UTF-8; không ghi thì mặc định UTF-8
	static Charset bangMa(String contentType) {
		if (contentType != null) {
			for (String p : contentType.split(";")) {
				p = p.trim();
				if (p.toLowerCase().startsWith("charset=")) {
					return Charset.forName(p.substring(8).replace("\"", ""));
				}
			}
		}
		return StandardCharsets.UTF_8;
	}

	public static void main(String[] args) {
		String host = args.length > 0 ? args[0] : "vnexpress.net";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 80;
		String resource = args.length > 2 ? args[2] : "/";
		try {
			String html = layHTML(host, port, resource);
			System.out.println(html); // còn nguyên các dòng
		} catch (IOException e) {
			System.out.println("Không lấy được HTML: " + e.getMessage());
		}
	}
}
