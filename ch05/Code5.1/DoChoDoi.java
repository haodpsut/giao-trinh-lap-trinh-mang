package Buoi03;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

// LOP DO cho Muc 5.1-5.3, KHONG in trong sach. Chay tren localhost:
//  1. Code 5.1 goc: server + TCPClient goc (3 lan) nhan dung 3 dong;
//  2. so byte cua mot thong diep writeUTF;
//  3. ro ri socket: 50 client ket noi roi dong; dem so mo ta tep (fd) cua JVM
//     tang them bao nhieu voi server goc (khong close) va voi ban sua;
//  4. cho doi: 4 client ket noi CUNG LUC toi server phuc vu mat 300 ms/client:
//     server mot luong, moi client mot luong, be 2 luong.
// java Buoi03.DoChoDoi [--tex]  (--tex: ghi so-datetime.tex va chodoi.dat)
public class DoChoDoi {
	static int congTrong() throws IOException {
		try (ServerSocket s = new ServerSocket(0)) { return s.getLocalPort(); }
	}

	static void chayNen(Runnable r) {
		Thread t = new Thread(r);
		t.setDaemon(true);
		t.start();
	}

	static long soFd() {
		Object os = ManagementFactory.getOperatingSystemMXBean();
		if (os instanceof com.sun.management.UnixOperatingSystemMXBean)
			return ((com.sun.management.UnixOperatingSystemMXBean) os)
					.getOpenFileDescriptorCount();
		return -1;
	}

	// cho toi khi server da mo cong: thu ket noi roi dong ngay, toi da 20 s.
	// Goi TRUOC moi phep do, nen ket noi thu khong lam lech so do.
	static void choCong(int port) {
		for (int lan = 0; lan < 400; lan++) {
			try (java.net.Socket thu = new java.net.Socket("localhost", port)) {
				thu.getLocalPort();
				return;
			} catch (IOException e) {
				try { Thread.sleep(50); } catch (InterruptedException e2) { return; }
			}
		}
	}

	static void cho(int ms) {
		try { Thread.sleep(ms); } catch (InterruptedException e) { }
	}

	// 50 client: ket noi, doc mot thong diep, DONG socket phia client
	static long roRi(int port, int n) throws Exception {
		cho(300);
		System.gc(); cho(200);
		long truoc = soFd();
		for (int i = 0; i < n; i++) {
			try (Socket s = new Socket("localhost", port)) {
				new DataInputStream(s.getInputStream()).readUTF();
			}
		}
		cho(300);
		return soFd() - truoc;
	}

	// 4 client cung xuat phat; tra ve [i][0] = ms toi khi connect xong,
	// [i][1] = ms toi khi nhan duoc thong diep
	static long[][] choDoi(int port, int n) throws Exception {
		long[][] kq = new long[n][2];
		CountDownLatch batDau = new CountDownLatch(1);
		CountDownLatch xong = new CountDownLatch(n);
		for (int i = 0; i < n; i++) {
			final int k = i;
			chayNen(() -> {
				try {
					batDau.await();
					long t0 = System.nanoTime();
					try (Socket s = new Socket("localhost", port)) {
						kq[k][0] = (System.nanoTime() - t0) / 1_000_000;
						new DataInputStream(s.getInputStream()).readUTF();
						kq[k][1] = (System.nanoTime() - t0) / 1_000_000;
					}
				} catch (Exception e) {
					kq[k][1] = -1;
				}
				xong.countDown();
			});
		}
		cho(100);
		batDau.countDown();
		xong.await();
		java.util.Arrays.sort(kq, (a, b) -> Long.compare(a[1], b[1]));
		return kq;
	}

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		int loi = 0;
		// 1. code goc chay that
		int p1 = congTrong();
		PrintStream goc = System.out;
		chayNen(() -> DateTimeTCPServer.main(new String[] {"" + p1}));
		choCong(p1);
		cho(1500);
		ByteArrayOutputStream bat = new ByteArrayOutputStream();
		System.setOut(new PrintStream(bat, true, StandardCharsets.UTF_8));
		long t0 = System.nanoTime();
		TCPClient.main(new String[] {"localhost", "" + p1, "3"});
		long msClient = (System.nanoTime() - t0) / 1_000_000;
		System.setOut(goc);
		String ra = bat.toString(StandardCharsets.UTF_8);
		long dong = ra.lines().filter(l -> l.startsWith("Pham Minh Tuan:")).count();
		System.out.println("TCPClient goc nhan:\n" + ra.trim());
		boolean d1 = dong == 3;
		System.out.println("kiem 5.1 goc nhan du 3 dong: " + (d1 ? "DAT" : "HONG"));
		if (!d1) loi++;
		// 2. so byte mot thong diep
		String tn = "Pham Minh Tuan:" + new Date().toString();
		ByteArrayOutputStream b2 = new ByteArrayOutputStream();
		new DataOutputStream(b2).writeUTF(tn);
		int soByte = b2.size();
		int doDai = tn.getBytes(StandardCharsets.UTF_8).length;
		boolean d2 = soByte == doDai + 2;
		System.out.println("writeUTF: chuoi " + doDai + " byte, tren day "
				+ soByte + " byte");
		System.out.println("kiem writeUTF = 2 + do dai: " + (d2 ? "DAT" : "HONG"));
		if (!d2) loi++;
		// 3. ro ri socket
		int n = 50;
		long riGoc = roRi(p1, n);
		int p2 = congTrong();
		chayNen(() -> DateTimeTCPServerSua.main(new String[] {"" + p2, "0"}));
		choCong(p2);
		long riSua = roRi(p2, n);
		System.out.println("ro ri fd sau " + n + " client: goc +" + riGoc
				+ ", ban sua +" + riSua);
		boolean d3 = riGoc >= n - 2 && riSua <= 2;
		System.out.println("kiem server goc ro ri, ban sua khong: "
				+ (d3 ? "DAT" : "HONG"));
		if (!d3) loi++;
		// 4. cho doi
		int tre = 300, k = 4;
		int p3 = congTrong(), p4 = congTrong(), p5 = congTrong();
		chayNen(() -> DateTimeTCPServerSua.main(new String[] {"" + p3, "" + tre}));
		chayNen(() -> DateTimeDaLuongServer.main(
				new String[] {"" + p4, "" + tre, "0"}));
		chayNen(() -> DateTimeDaLuongServer.main(
				new String[] {"" + p5, "" + tre, "2"}));
		choCong(p3); choCong(p4); choCong(p5);
		cho(500);
		long[][] mot = choDoi(p3, k), da = choDoi(p4, k), be = choDoi(p5, k);
		System.out.println("client  ketnoi(ms)  nhan: 1luong  daluong  be2");
		StringBuilder dat = new StringBuilder("stt motluong daluong be\n");
		for (int i = 0; i < k; i++) {
			System.out.printf("%d  %d/%d/%d  %d  %d  %d%n", i + 1, mot[i][0],
					da[i][0], be[i][0], mot[i][1], da[i][1], be[i][1]);
			dat.append(String.format(Locale.ROOT, "%d %d %d %d%n", i + 1,
					mot[i][1], da[i][1], be[i][1]));
		}
		long ketNoiMax = 0;
		for (int i = 0; i < k; i++)
			ketNoiMax = Math.max(ketNoiMax,
					Math.max(mot[i][0], Math.max(da[i][0], be[i][0])));
		// mot luong: client thu i cho khoang i*tre; da luong: ca 4 ~ tre
		boolean d4 = mot[k - 1][1] >= (k - 0.5) * tre && da[k - 1][1] < 2 * tre
				&& be[k - 1][1] >= 1.5 * tre && ketNoiMax < tre / 2;
		System.out.println("kiem cho doi (1 luong tuan tu, da luong song song,"
				+ " connect khong cho accept): " + (d4 ? "DAT" : "HONG"));
		if (!d4) loi++;
		if (tex) {
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("so-datetime.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi code/ch05/Code5.1/DoChoDoi.java --tex,"
						+ " KHONG sua tay");
				w.printf("\\newcommand{\\chnamUtfChuoi}{\\num{%d}}%%%n", doDai);
				w.printf("\\newcommand{\\chnamUtfDay}{\\num{%d}}%%%n", soByte);
				w.printf("\\newcommand{\\chnamClientMs}{\\num{%d}}%%%n", msClient);
				w.printf("\\newcommand{\\chnamSoClientRi}{\\num{%d}}%%%n", n);
				w.printf("\\newcommand{\\chnamRiGoc}{\\num{%d}}%%%n", riGoc);
				w.printf("\\newcommand{\\chnamRiSua}{\\num{%d}}%%%n", riSua);
				w.printf("\\newcommand{\\chnamTre}{\\num{%d}}%%%n", tre);
				// thoi gian do bang ms nguyen (cat phan le), nen gia tri that < ketNoiMax + 1
				w.printf("\\newcommand{\\chnamKetNoiMax}{\\num{%d}}%%%n", ketNoiMax + 1);
				String[] ten = {"Mot", "Hai", "Ba", "Bon"};
				for (int i = 0; i < k; i++) {
					w.printf("\\newcommand{\\chnamMotLuong%s}{\\num{%d}}%%%n",
							ten[i], mot[i][1]);
					w.printf("\\newcommand{\\chnamDaLuong%s}{\\num{%d}}%%%n",
							ten[i], da[i][1]);
					w.printf("\\newcommand{\\chnamBeLuong%s}{\\num{%d}}%%%n",
							ten[i], be[i][1]);
				}
			}
			Files.writeString(Path.of("chodoi.dat"), dat.toString());
		}
		if (loi > 0) System.exit(1);
		System.exit(0);
	}
}
