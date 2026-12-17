package Buoi04;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

// LOP DO cho Muc 5.4, KHONG in trong sach. Tren localhost:
//  1. tao tep TONG HOP (byte gia ngau nhien, hat gieo co dinh, byte cuoi != 0xFF);
//  2. gui bang cap goc FileTCPServer/FileTCPClient: so kich thuoc, byte cuoi,
//     SHA-256 cua tep nhan va cua N byte dau;
//  3. gui bang cap sua: kich thuoc va SHA-256 phai khop;
//  4. do thoi gian (trung vi 3 lan) voi tep 1, 2, 4, 8 MiB.
// java Buoi04.DoTruyenTep [--tex]  (ghi so-tep.tex, bang-tep.tex, tep.dat)
public class DoTruyenTep {
	static int congTrong() throws IOException {
		try (ServerSocket s = new ServerSocket(0)) { return s.getLocalPort(); }
	}

	static String sha(byte[] b) throws Exception {
		byte[] h = MessageDigest.getInstance("SHA-256").digest(b);
		StringBuilder s = new StringBuilder();
		for (byte x : h) s.append(String.format("%02x", x));
		return s.toString();
	}

	static void chayNen(Runnable r) {
		Thread t = new Thread(r);
		t.setDaemon(true);
		t.start();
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

	static byte[] taoTep(int n) {
		byte[] b = new byte[n];
		new Random(2026).nextBytes(b);
		b[n - 1] = 0x2A;                                 // byte cuoi khac 0xFF
		return b;
	}

	// chay client (goc hoac sua) mot lan, tra ve so ms
	static double taiVe(boolean goc, int port, Path ra) {
		long t0 = System.nanoTime();
		String[] a = {"localhost", "" + port, ra.toString()};
		if (goc) FileTCPClient.main(a); else FileTCPClientSua.main(a);
		return (System.nanoTime() - t0) / 1e6;
	}

	static double nhanhNhat(boolean goc, int port, Path ra) {
		// nho nhat cua 5 lan: it bi anh huong khi may dang ban viec khac
		double[] t = new double[5];
		for (int i = 0; i < 5; i++) t[i] = taiVe(goc, port, ra);
		Arrays.sort(t);
		return t[0];
	}

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		int loi = 0;
		Path thu = Files.createTempDirectory("ch05tep");
		Path guiP = thu.resolve("gui.bin");
		int MiB = 1 << 20;
		int pGoc = congTrong(), pSua = congTrong();
		FileTCPServer.tepGui = guiP.toString();
		FileTCPServerSua.tepGui = guiP.toString();
		chayNen(() -> FileTCPServer.main(new String[] {"" + pGoc}));
		chayNen(() -> FileTCPServerSua.main(new String[] {"" + pSua}));
		choCong(pGoc);
		choCong(pSua);
		Thread.sleep(300);
		// 1-3: tep 4 MiB
		int n = 4 * MiB;
		byte[] goc = taoTep(n);
		Files.write(guiP, goc);
		Path raGoc = thu.resolve("nhan-goc.bin"), raSua = thu.resolve("nhan-sua.bin");
		taiVe(true, pGoc, raGoc);
		taiVe(false, pSua, raSua);
		byte[] nhanGoc = Files.readAllBytes(raGoc), nhanSua = Files.readAllBytes(raSua);
		String sGui = sha(goc), sNhanGoc = sha(nhanGoc), sNhanSua = sha(nhanSua);
		String sDau = sha(Arrays.copyOf(nhanGoc, Math.min(n, nhanGoc.length)));
		int cuoi = nhanGoc[nhanGoc.length - 1] & 0xFF;
		System.out.println("tep gui      " + n + " byte, sha " + sGui);
		System.out.println("nhan (goc)   " + nhanGoc.length + " byte, byte cuoi 0x"
				+ Integer.toHexString(cuoi).toUpperCase() + ", sha " + sNhanGoc);
		System.out.println("  N byte dau sha " + sDau);
		System.out.println("nhan (sua)   " + nhanSua.length + " byte, sha " + sNhanSua);
		boolean d1 = nhanGoc.length == n + 1 && cuoi == 0xFF
				&& !sNhanGoc.equals(sGui) && sDau.equals(sGui);
		System.out.println("kiem ban goc du dung 1 byte 0xFF, N byte dau khop: "
				+ (d1 ? "DAT" : "HONG"));
		boolean d2 = nhanSua.length == n && sNhanSua.equals(sGui);
		System.out.println("kiem ban sua khop kich thuoc va SHA-256: "
				+ (d2 ? "DAT" : "HONG"));
		if (!d1) loi++;
		if (!d2) loi++;
		// 4: thoi gian
		StringBuilder dat = new StringBuilder("mib goc sua\n");
		int[] co = {1, 2, 4, 8};
		double[][] tg = new double[co.length][2];
		taiVe(true, pGoc, raGoc);                          // lam nong JIT
		taiVe(false, pSua, raSua);
		for (int i = 0; i < co.length; i++) {
			Files.write(guiP, taoTep(co[i] * MiB));
			FileTCPServerSua.xoaBoDem();                    // nap lai tep moi
			tg[i][0] = nhanhNhat(true, pGoc, raGoc);
			tg[i][1] = nhanhNhat(false, pSua, raSua);
			System.out.printf(Locale.ROOT, "%d MiB: goc %.1f ms, sua %.1f ms%n", co[i], tg[i][0], tg[i][1]);
			dat.append(String.format(Locale.ROOT, "%d %.2f %.2f%n", co[i], tg[i][0],
					tg[i][1]));
		}
		boolean d3 = tg[3][0] > 2 * tg[3][1];
		System.out.println("kiem ban sua nhanh hon ro ret (> 2 lan, 8 MiB): "
				+ (d3 ? "DAT" : "HONG"));
		if (!d3) loi++;
		if (tex) {
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("so-tep.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi code/ch05/Code5.2/DoTruyenTep.java --tex,"
						+ " KHONG sua tay");
				w.printf("\\newcommand{\\chnamTepN}{\\num{%d}}%%%n", n);
				w.printf("\\newcommand{\\chnamTepNhanGoc}{\\num{%d}}%%%n", nhanGoc.length);
				w.printf("\\newcommand{\\chnamTepNhanSua}{\\num{%d}}%%%n", nhanSua.length);
				w.printf("\\newcommand{\\chnamTepByteCuoi}{0x%02X}%%%n", cuoi);
				w.printf("\\newcommand{\\chnamTepShaGui}{%s}%%%n", sGui.substring(0, 16));
				w.printf("\\newcommand{\\chnamTepShaGoc}{%s}%%%n", sNhanGoc.substring(0, 16));
				w.printf("\\newcommand{\\chnamTepShaSua}{%s}%%%n", sNhanSua.substring(0, 16));
				w.printf(Locale.ROOT, "\\newcommand{\\chnamTepMsGoc}{\\num{%.1f}}%%%n", tg[2][0]);
				w.printf(Locale.ROOT, "\\newcommand{\\chnamTepMsSua}{\\num{%.1f}}%%%n", tg[2][1]);
				w.printf(Locale.ROOT, "\\newcommand{\\chnamTepTamGoc}{\\num{%.1f}}%%%n", tg[3][0]);
				w.printf(Locale.ROOT, "\\newcommand{\\chnamTepTamSua}{\\num{%.1f}}%%%n", tg[3][1]);
				w.printf(Locale.ROOT, "\\newcommand{\\chnamTepLan}{\\num{%.0f}}%%%n",
						tg[3][0] / tg[3][1]);
			}
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("bang-tep.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi DoTruyenTep --tex, KHONG sua tay");
				w.printf("Tệp gửi (tổng hợp) & \\num{%d} & 0x%02X & \\code{%s\\ldots} & mốc so sánh\\\\%n",
						n, goc[n - 1] & 0xFF, sGui.substring(0, 16));
				w.printf("Nhận bằng bản gốc & \\num{%d} & 0x%02X & \\code{%s\\ldots} & khác: dư 1 byte\\\\%n",
						nhanGoc.length, cuoi, sNhanGoc.substring(0, 16));
				w.printf("Bản gốc, bỏ byte cuối & \\num{%d} & 0x%02X & \\code{%s\\ldots} & khớp\\\\%n",
						n, nhanGoc[n - 1] & 0xFF, sDau.substring(0, 16));
				w.printf("Nhận bằng bản sửa & \\num{%d} & 0x%02X & \\code{%s\\ldots} & khớp",
						nhanSua.length, nhanSua[n - 1] & 0xFF, sNhanSua.substring(0, 16));
				w.println();
			}
			Files.writeString(Path.of("tep.dat"), dat.toString());
		}
		for (Path p : new Path[] {guiP, raGoc, raSua}) Files.deleteIfExists(p);
		Files.deleteIfExists(thu);
		System.exit(loi > 0 ? 1 : 0);
	}
}
