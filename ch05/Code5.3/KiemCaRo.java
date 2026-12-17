package Buoi04;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

// LOP DO cho Muc 5.5, KHONG in trong sach. Kiem LOI LUAT CHOI cua
// server ca-ro KHONG can giao dien: ba "client gia" noi bang socket, gui dung
// giao thuc "x,y" cua Code 5.3, ghi lai moi thong diep server phat ve.
// Chay cung mot kich ban tren server goc (GameCaroServer) va ban sua.
// java Buoi04.KiemCaRo [--tex]   (ghi bang-caro.tex, so-caro.tex)
public class KiemCaRo {
	static class Gia {                       // client gia: socket + hang doi nhan
		Socket s;
		DataOutputStream dos;
		ConcurrentLinkedQueue<String> nhan = new ConcurrentLinkedQueue<>();

		Gia(int port) throws IOException {
			// may ban: server co the chua kip mo cong, thu lai toi 20 s
			// (ket noi bi tu choi khong them client nao vao danh sach)
			Socket k = null;
			for (int lan = 0; k == null; lan++) {
				try {
					k = new Socket("localhost", port);
				} catch (java.net.ConnectException e) {
					if (lan >= 200) throw e;
					cho(100);
				}
			}
			s = k;
			dos = new DataOutputStream(s.getOutputStream());
			DataInputStream dis = new DataInputStream(s.getInputStream());
			Thread t = new Thread(() -> {
				try {
					while (true) nhan.add(dis.readUTF());
				} catch (IOException e) {
					// het
				}
			});
			t.setDaemon(true);
			t.start();
		}

		void danh(int x, int y) throws IOException {
			dos.writeUTF(x + "," + y);
		}

		String lay() {                      // moi thong diep nhan tu lan truoc
			StringBuilder b = new StringBuilder();
			String m;
			while ((m = nhan.poll()) != null) b.append(b.length() > 0 ? " " : "").append(m);
			return b.toString();
		}
	}

	static void cho(int ms) {
		try { Thread.sleep(ms); } catch (InterruptedException e) { }
	}

	static int congTrong() throws IOException {
		try (ServerSocket s = new ServerSocket(0)) { return s.getLocalPort(); }
	}

	// thoi gian CPU (ms) cua cac luong xu ly client trong 500 ms
	static double cpu(String lop) {
		ThreadMXBean mx = ManagementFactory.getThreadMXBean();
		List<Long> id = new ArrayList<>();
		for (Thread t : Thread.getAllStackTraces().keySet())
			if (t.getClass().getSimpleName().equals(lop)) id.add(t.getId());
		long t0 = 0, t1 = 0;
		for (long i : id) t0 += Math.max(0, mx.getThreadCpuTime(i));
		cho(500);
		for (long i : id) t1 += Math.max(0, mx.getThreadCpuTime(i));
		return (t1 - t0) / 1e6;
	}

	// kich ban chung; tra ve cac dong ket qua [ca, nhan duoc]
	static List<String[]> kichBan(int port, String lop) throws IOException {
		List<String[]> kq = new ArrayList<>();
		Gia a = new Gia(port);
		cho(150);
		a.danh(7, 7); cho(150);
		kq.add(new String[] {"A đánh (7,7) khi chưa có B", a.lay()});
		Gia b = new Gia(port);
		cho(150);
		a.danh(7, 7); cho(150);
		kq.add(new String[] {"có B; A đánh (7,7), B nhận được", b.lay()});
		a.lay();
		a.danh(8, 8); cho(150);
		kq.add(new String[] {"A đánh tiếp (8,8): sai lượt", b.lay()});
		b.danh(7, 7); cho(150);
		kq.add(new String[] {"B đánh (7,7): ô đã đánh", a.lay()});
		b.danh(20, 3); cho(150);
		kq.add(new String[] {"B đánh (20,3): ngoài bàn", a.lay()});
		Gia c = new Gia(port);
		cho(150);
		kq.add(new String[] {"C vào sau: nhận lịch sử", c.lay()});
		c.danh(0, 0); cho(150);
		kq.add(new String[] {"C (người xem) đánh (0,0)", a.lay()});
		int[][] nuoc = {{0, 1}, {8, 7}, {0, 2}, {9, 7}, {0, 3}, {10, 7},
				{0, 4}, {11, 7}};
		for (int i = 0; i < nuoc.length; i++) {
			(i % 2 == 0 ? b : a).danh(nuoc[i][0], nuoc[i][1]);
			cho(60);
		}
		cho(150);
		b.lay();
		String sauThang = c.lay();
		kq.add(new String[] {"A xếp đủ 5 quân hàng ngang", sauThang.substring(
				Math.max(0, sauThang.lastIndexOf("11,7")))});
		b.danh(0, 5); cho(150);
		kq.add(new String[] {"B đánh (0,5) sau khi A thắng", c.lay()});
		a.s.close(); cho(200);
		double ms = cpu(lop);
		kq.add(new String[] {"A ngắt kết nối: CPU 500 ms", String.format(
				java.util.Locale.ROOT, "%.0f", ms)});
		return kq;
	}

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		int p1 = congTrong(), p2 = congTrong();
		Thread t1 = new Thread(() -> GameCaroServer.main(new String[] {"" + p1}));
		t1.setDaemon(true);
		t1.start();
		Thread t2 = new Thread(() -> GameCaroServerSua.main(new String[] {"" + p2}));
		t2.setDaemon(true);
		t2.start();
		cho(300);
		List<String[]> g = kichBan(p1, "XulyCaro");
		List<String[]> s = kichBan(p2, "XulyCaroSua");
		for (int i = 0; i < g.size(); i++)
			System.out.printf("%-34s | goc: %-22s | sua: %s%n", g.get(i)[0],
					g.get(i)[1], s.get(i)[1]);
		// ky vong: luat luot/o/ngoai ban/nguoi xem dung o CA HAI; goc khong xet
		// thang va quay vong khi client roi; ban sua bao END va dung luong
		String[] kvGoc = {"", "7,7", "", "", "", "7,7", "", "11,7",
				"0,5", null};
		String[] kvSua = {"", "7,7", "", "", "", "7,7", "", "11,7 END,0",
				"", null};
		int loi = 0;
		for (int i = 0; i < kvGoc.length; i++) {
			if (kvGoc[i] == null) continue;
			if (!g.get(i)[1].equals(kvGoc[i])) { loi++; System.out.println("lech goc " + i); }
			if (!s.get(i)[1].equals(kvSua[i])) { loi++; System.out.println("lech sua " + i); }
		}
		double cpuGoc = Double.parseDouble(g.get(g.size() - 1)[1]);
		double cpuSua = Double.parseDouble(s.get(s.size() - 1)[1]);
		boolean quay = cpuGoc > 50 && cpuGoc > 10 * Math.max(1, cpuSua);
		System.out.println("kiem luat ca-ro (goc dung luot/o, khong xet thang;"
				+ " sua xet thang): " + (loi == 0 ? "DAT" : "HONG"));
		System.out.println("kiem goc quay vong khi client roi, sua thi khong: "
				+ (quay ? "DAT" : "HONG"));
		if (tex) {
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("bang-caro.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi code/ch05/Code5.3/KiemCaRo.java --tex, KHONG sua tay");
				for (int i = 0; i < g.size(); i++) {
					String x = g.get(i)[1], y = s.get(i)[1];
					boolean cuoi = i == g.size() - 1;
					w.printf("%d & %s & %s & %s%s%n", i + 1, g.get(i)[0],
							cuoi ? x + " ms" : (x.isEmpty() ? "(không gì)" : "\\code{" + x + "}"),
							cuoi ? y + " ms" : (y.isEmpty() ? "(không gì)" : "\\code{" + y + "}"),
							cuoi ? "" : "\\\\");
				}
			}
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("so-caro.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi KiemCaRo --tex, KHONG sua tay");
				w.printf("\\newcommand{\\chnamCaroCpuGoc}{\\num{%.0f}}%%%n", cpuGoc);
				w.printf("\\newcommand{\\chnamCaroCpuSua}{\\num{%.0f}}%%%n", cpuSua);
				w.printf("\\newcommand{\\chnamCaroSoCa}{\\num{%d}}%%%n", g.size());
			}
		}
		System.exit(loi == 0 && quay ? 0 : 1);
	}
}
