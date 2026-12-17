import java.io.DataInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

// Code 6.6: do so sanh UDP voi TCP tren CUNG MOT MAY (localhost).
// (1) thoi gian mot lan hoi dap 64 byte: UDP; TCP giu ket noi; TCP mo ket
//     noi moi cho moi lan hoi (nhu moi lan tra ty gia mo mot Socket).
// (2) gui cung mot luong du lieu, chia thanh cac thong diep kich thuoc s:
//     thong luong ben nhan va ti le byte den noi.
// Localhost khong co duong truyen that: khong tre lan truyen, khong mat tren
// day. Mat goi UDP o day la do BO DEM NHAN tran khi ben gui nhanh hon ben
// nhan, khong phai mat tren mang.
//   java SoSanhUdpTcp [--tex]
public class SoSanhUdpTcp {
	static final InetAddress LH = InetAddress.getLoopbackAddress();
	static final int LAN = 2000, NONG = 300, TONG = 32 << 20;

	static double trungVi(long[] x) {
		long[] y = x.clone();
		Arrays.sort(y);
		return y[y.length / 2] / 1000.0;          // micro giay
	}

	static double p99(long[] x) {
		long[] y = x.clone();
		Arrays.sort(y);
		return y[(int) (y.length * 0.99)] / 1000.0;
	}

	// ---------- (1) hoi dap ----------
	static long[] hoiDapUdp() throws Exception {
		DatagramSocket sv = new DatagramSocket(0, LH);
		Thread t = new Thread(() -> {
			try {
				DatagramPacket p = new DatagramPacket(new byte[100], 100);
				while (true) {
					sv.receive(p);
					sv.send(new DatagramPacket(p.getData(), p.getLength(),
							p.getAddress(), p.getPort()));
				}
			} catch (Exception e) {
			}
		});
		t.setDaemon(true);
		t.start();
		long[] d = new long[LAN];
		try (DatagramSocket kh = new DatagramSocket()) {
			kh.setSoTimeout(1000);
			byte[] m = new byte[64];
			DatagramPacket tl = new DatagramPacket(new byte[100], 100);
			for (int i = -NONG; i < LAN; i++) {
				long t0 = System.nanoTime();
//@udpA
				kh.send(new DatagramPacket(m, m.length, LH, sv.getLocalPort()));
				kh.receive(tl);                       // cho goi tra loi
//@udpB
				if (i >= 0) d[i] = System.nanoTime() - t0;
			}
		}
		sv.close();
		return d;
	}

	static void phucVuTcp(ServerSocket ss) {
		Thread t = new Thread(() -> {
			while (true) {
				try {
					Socket s = ss.accept();
					s.setTcpNoDelay(true);
					Thread x = new Thread(() -> {
						try (Socket c = s) {
							InputStream in = c.getInputStream();
							OutputStream out = c.getOutputStream();
							byte[] b = new byte[64];
							while (true) {
								new DataInputStream(in).readFully(b);
								out.write(b);
							}
						} catch (Exception e) {
						}
					});
					x.setDaemon(true);
					x.start();
				} catch (Exception e) {
					return;
				}
			}
		});
		t.setDaemon(true);
		t.start();
	}

	static long[] hoiDapTcp(boolean moi) throws Exception {
		ServerSocket ss = new ServerSocket(0, 50, LH);
		phucVuTcp(ss);
		long[] d = new long[LAN];
		byte[] m = new byte[64], b = new byte[64];
		Socket giu = moi ? null : new Socket(LH, ss.getLocalPort());
		if (giu != null) giu.setTcpNoDelay(true);
		for (int i = -NONG; i < LAN; i++) {
			long t0 = System.nanoTime();
			Socket s = moi ? new Socket(LH, ss.getLocalPort()) : giu;  // bat tay
			s.setTcpNoDelay(true);
			s.getOutputStream().write(m);
			new DataInputStream(s.getInputStream()).readFully(b);
			if (moi) s.close();
			if (i >= 0) d[i] = System.nanoTime() - t0;
		}
		if (giu != null) giu.close();
		ss.close();
		return d;
	}

	// ---------- (2) thong luong ----------
	// tra ve {byte nhan duoc, nano giay tu luc bat dau gui toi goi cuoi}
	static long[] luongUdp(int s) throws Exception {
		DatagramSocket nh = new DatagramSocket(0, LH);
		long[] kq = new long[3];
		Thread t = new Thread(() -> {
			try {
				nh.setSoTimeout(300);
				DatagramPacket p = new DatagramPacket(new byte[65536], 65536);
				while (true) {
					nh.receive(p);
					kq[0] += p.getLength();
					kq[1] = System.nanoTime();
				}
			} catch (SocketTimeoutException e) {
			} catch (Exception e) {
			}
		});
		t.start();
		Thread.sleep(50);
		long t0 = System.nanoTime();
		try (DatagramSocket g = new DatagramSocket()) {
//@luongA
			byte[] m = new byte[s];
			DatagramPacket p = new DatagramPacket(m, s, LH, nh.getLocalPort());
			for (long da = 0; da < TONG; da += s)
				g.send(p);                    // khong cho, khong dieu toc
//@luongB
		}
		t.join();
		nh.close();
		return new long[] { kq[0], kq[1] - t0 };
	}

	static long[] luongTcp(int s) throws Exception {
		ServerSocket ss = new ServerSocket(0, 5, LH);
		long[] kq = new long[2];
		Thread t = new Thread(() -> {
			try (Socket c = ss.accept()) {
				InputStream in = c.getInputStream();
				byte[] b = new byte[65536];
				int n;
				while ((n = in.read(b)) > 0) kq[0] += n;
				kq[1] = System.nanoTime();
			} catch (Exception e) {
			}
		});
		t.start();
		long t0 = System.nanoTime();
		try (Socket g = new Socket(LH, ss.getLocalPort())) {
			OutputStream out = g.getOutputStream();
			byte[] m = new byte[s];
			for (long da = 0; da < TONG; da += s)
				out.write(m);
		}
		t.join();
		ss.close();
		return new long[] { kq[0], kq[1] - t0 };
	}

	static String n(double x, int le) {
		return String.format(Locale.ROOT, "\\num{%." + le + "f}", x);
	}

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		long[] u = hoiDapUdp(), tg = hoiDapTcp(false), tm = hoiDapTcp(true);
		System.out.printf(Locale.ROOT, "hoi dap 64 B, %d lan (micro giay, trung vi / p99):%n"
				+ "  UDP %.1f / %.1f%n  TCP giu ket noi %.1f / %.1f%n"
				+ "  TCP ket noi moi %.1f / %.1f%n", LAN, trungVi(u), p99(u),
				trungVi(tg), p99(tg), trungVi(tm), p99(tm));
		StringBuilder so = new StringBuilder("% sinh boi code/ch06/Code6.6/"
				+ "SoSanhUdpTcp.java --tex, KHONG sua tay (so DO tren may that)\n");
		String[][] m = { { "ssUdp", "u" }, { "ssTcpGiu", "g" }, { "ssTcpMoi", "m" } };
		long[][] dd = { u, tg, tm };
		for (int i = 0; i < 3; i++) {
			so.append("\\newcommand{\\" + m[i][0] + "}{" + n(trungVi(dd[i]), 1) + "}%\n");
			so.append("\\newcommand{\\" + m[i][0] + "P}{" + n(p99(dd[i]), 1) + "}%\n");
			so.append(String.format(Locale.ROOT, "\\newcommand{\\%sSo}{%.1f}%%%n", m[i][0], trungVi(dd[i])));
			so.append(String.format(Locale.ROOT, "\\newcommand{\\%sPSo}{%.1f}%%%n", m[i][0], p99(dd[i])));
		}
		so.append("\\newcommand{\\ssLan}{\\num{" + LAN + "}}%\n");
		so.append("\\newcommand{\\ssTongMB}{\\num{" + (TONG >> 20) + "}}%\n");
		so.append("\\newcommand{\\ssMay}{" + System.getProperty("os.name").replace("Mac OS X", "macOS") + " "
				+ System.getProperty("os.version") + ", " + System.getProperty("os.arch")
				+ ", JDK " + System.getProperty("java.version") + "}%\n");

		int[] cs = { 512, 1472, 8192, 32768, 65000 };
		StringBuilder dat = new StringBuilder("s udp tcp den\n");
		StringBuilder bang = new StringBuilder();
		for (int i = 0; i < cs.length; i++) {
			double[] mu = new double[3], mt = new double[3], md = new double[3];
			for (int r = 0; r < 3; r++) {               // ba lan, lay trung vi
				long[] a = luongUdp(cs[i]), b = luongTcp(cs[i]);
				mu[r] = a[0] * 8 / (a[1] / 1e9) / 1e9;   // Gbit/s, theo byte DEN
				md[r] = 100.0 * a[0] / (((TONG + cs[i] - 1) / cs[i]) * (long) cs[i]);
				mt[r] = b[0] * 8 / (b[1] / 1e9) / 1e9;
			}
			Arrays.sort(mu); Arrays.sort(mt); Arrays.sort(md);
			System.out.printf(Locale.ROOT, "s=%5d: UDP %.2f Gbit/s, den %.1f%%; TCP %.2f Gbit/s%n",
					cs[i], mu[1], md[1], mt[1]);
			dat.append(String.format(Locale.ROOT, "%d %.3f %.3f %.1f%n", cs[i], mu[1], mt[1], md[1]));
			bang.append(i > 0 ? "\\\\\n" : "").append("\\num{" + cs[i] + "} & ")
					.append(n(mu[1], 2)).append(" & ").append(n(md[1], 1)).append(" & ")
					.append(n(mt[1], 2)).append(" & \\num{100}");
			if (cs[i] == 1472) {
				so.append("\\newcommand{\\ssUdpMotBon}{" + n(mu[1], 2) + "}%\n");
				so.append("\\newcommand{\\ssDenMotBon}{" + n(md[1], 1) + "}%\n");
				so.append("\\newcommand{\\ssTcpMotBon}{" + n(mt[1], 2) + "}%\n");
			}
		}
		boolean kiem = trungVi(tm) > trungVi(tg);
		System.out.println("kiem TCP ket noi moi cham hon TCP giu ket noi: " + (kiem ? "DAT" : "HONG"));
		if (tex) {
			Files.writeString(Path.of("so-sosanh.tex"), so.toString(), StandardCharsets.UTF_8);
			Files.writeString(Path.of("bang-sosanh.tex"), bang.toString(), StandardCharsets.UTF_8);
			Files.writeString(Path.of("thongluong.dat"), dat.toString(), StandardCharsets.UTF_8);
			System.out.println("da ghi so-sosanh.tex, bang-sosanh.tex, thongluong.dat");
		}
	}
}
