package URLConnection;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;

// Lời giải bài tập nâng cao của Code 4.4: tải một tệp bằng
// n luồng. Mỗi luồng xin một đoạn byte bằng tiêu đề Range và ghi đúng
// vào vị trí của đoạn trong tệp bằng RandomAccessFile.
// Chạy: java URLConnection.MultiThreadDownload <URL> <tệp ra> [n]
public class MultiThreadDownload {

	//@daiA
	// Hỏi kích thước tệp bằng yêu cầu HEAD (không tải thân)
	static long kichThuoc(URL url) throws IOException {
		HttpURLConnection c = (HttpURLConnection) url.openConnection();
		c.setRequestMethod("HEAD");
		long n = c.getContentLengthLong();
		boolean chiaDuoc = "bytes".equals(c.getHeaderField("Accept-Ranges"));
		c.disconnect();
		return chiaDuoc ? n : -n; // âm: server không nhận Range
	}

	// Một luồng: tải byte [dau, cuoi] và ghi vào đúng vị trí đó
	static void taiDoan(URL url, String tep, long dau, long cuoi)
			throws IOException {
		HttpURLConnection c = (HttpURLConnection) url.openConnection();
		c.setRequestProperty("Range", "bytes=" + dau + "-" + cuoi);
		if (c.getResponseCode() != 206) {
			throw new IOException("server không trả 206 cho đoạn " + dau);
		}
		try (InputStream in = c.getInputStream();
				RandomAccessFile raf = new RandomAccessFile(tep, "rw")) {
			raf.seek(dau); // nhảy tới vị trí của đoạn
			byte[] buf = new byte[8192];
			int n;
			while ((n = in.read(buf)) != -1) {
				raf.write(buf, 0, n);
			}
		}
	}
	//@daiB

	//@chiaA
	public static void tai(String dc, String tep, int n) throws Exception {
		URL url = new URL(dc);
		long L = kichThuoc(url);
		if (L < 0) {
			throw new IOException("server không hỗ trợ Range");
		}
		try (RandomAccessFile raf = new RandomAccessFile(tep, "rw")) {
			raf.setLength(L); // cấp sẵn chỗ cho cả tệp
		}
		long k = (L + n - 1) / n; // độ dài mỗi đoạn, làm tròn lên
		Thread[] luong = new Thread[n];
		Exception[] loi = new Exception[1];
		for (int i = 0; i < n; i++) {
			long dau = i * k, cuoi = Math.min(L, dau + k) - 1;
			luong[i] = new Thread(() -> {
				try {
					if (dau <= cuoi) taiDoan(url, tep, dau, cuoi);
				} catch (IOException e) {
					loi[0] = e;
				}
			});
			luong[i].start();
		}
		for (Thread t : luong) {
			t.join(); // chờ mọi luồng xong
		}
		if (loi[0] != null) throw loi[0];
	}
	//@chiaB

	public static void main(String[] args) throws Exception {
		int n = args.length > 2 ? Integer.parseInt(args[2]) : 4;
		tai(args[0], args[1], n);
		System.out.println("Đã tải xong bằng " + n + " luồng: " + args[1]);
	}
}
