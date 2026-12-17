package Buoi07;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

import javax.imageio.ImageIO;

// LOP DO cho Muc 5.6-5.8, KHONG in trong sach. Dung ANH TONG HOP
// (AnhTongHop) thay chup man hinh. Do so byte moi khung cua ba truong hop:
//  TH1: JPEG mac dinh, ca khung (dung nhu Code 5.4) + tieu de 3 byte;
//  TH2: Code 5.5 chay THAT qua socket localhost, bang thong GIA LAP 8 va
//       2 Mbit/s bang LuongHam; do toc do khung dat duoc;
//  TH3: Code 5.6, chi gui o thay doi, JPEG chat luong 0,6 va 0,4.
// Kiem tieu de 3 byte co so 100 va 4 byte nhi phan. Tinh PSNR so voi anh goc.
// java Buoi07.DoPhatManHinh [--tex]
public class DoPhatManHinh {
	static final int W = 1280, H = 720, N = 60;
	static final AnhTongHop ANH = new AnhTongHop(W, H);

	static double psnr(BufferedImage a, BufferedImage b) {
		if (b.getWidth() != a.getWidth()) {          // phong to anh nho ve co goc
			BufferedImage t = new BufferedImage(a.getWidth(), a.getHeight(),
					BufferedImage.TYPE_INT_RGB);
			Graphics2D g = t.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(b, 0, 0, a.getWidth(), a.getHeight(), null);
			g.dispose();
			b = t;
		}
		double se = 0;
		for (int y = 0; y < a.getHeight(); y++)
			for (int x = 0; x < a.getWidth(); x++) {
				int p = a.getRGB(x, y), q = b.getRGB(x, y);
				for (int s = 0; s < 24; s += 8) {
					int d = ((p >> s) & 255) - ((q >> s) & 255);
					se += d * d;
				}
			}
		double mse = se / (3.0 * a.getWidth() * a.getHeight());
		return mse == 0 ? 99 : 10 * Math.log10(255.0 * 255.0 / mse);
	}

	static double tb(double[] x) {
		return Arrays.stream(x).average().orElse(0);
	}

	static double lonNhat(double[] x) {
		return Arrays.stream(x).max().orElse(0);
	}

	// TH2: mot lan chay that qua socket voi bang thong gia lap bps
	static double[][] chayTH2(double bps, double[] kq) throws Exception {
		try (ServerSocket ss = new ServerSocket(0)) {
			Socket c = new Socket("localhost", ss.getLocalPort());
			Socket s = ss.accept();
			int[] dem = {0};
			XulyBangThong x = new XulyBangThong(s, () -> ANH.khung(dem[0]++), 10, N,
					os -> new LuongHam(os, bps));
			x.start();
			DataInputStream dis = new DataInputStream(c.getInputStream());
			DataOutputStream dos = new DataOutputStream(c.getOutputStream());
			long t0 = System.nanoTime();
			double ps = 0;
			for (int k = 0; k < N; k++) {
				byte[] jpg = ScreenClientBangThong.nhanKhung(dis, dos);
				if (k % 10 == 9)
					ps += psnr(ANH.khung(k), ImageIO.read(new ByteArrayInputStream(jpg)));
			}
			kq[0] = N / ((System.nanoTime() - t0) / 1e9);        // khung/s do duoc
			kq[1] = ps / (N / 10);
			x.join();
			c.close();
			return x.nhatKy.toArray(new double[0][]);
		}
	}

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		int loi = 0;
		// 1. tieu de do dai
		int[] thu = {187_342, 999_999, 1_000_000, 2_559_999, 2_560_000, 3_000_000};
		StringBuilder bDoDai = new StringBuilder();
		boolean dTieuDe = true;
		for (int L : thu) {
			int[] c = KhungDoDai.ghiCoSo100(L);
			int doc = KhungDoDai.docCoSo100(c[0], c[1], c[2]);
			int[] b = KhungDoDai.ghiNhiPhan(L);
			boolean dung = doc == L;
			dTieuDe &= dung == (L < 2_560_000);
			System.out.printf("do dai %d -> (%d,%d,%d) doc lai %d %s; 4 byte %02X %02X %02X %02X%n",
					L, c[0], c[1], c[2], doc, dung ? "dung" : "SAI", b[0], b[1], b[2], b[3]);
			bDoDai.append(String.format(Locale.ROOT,
					"\\num{%d} & %d, %d, %d & \\num{%d} & %s & \\code{%02X %02X %02X %02X}\\\\%n",
					L, c[0], c[1], c[2], doc, dung ? "đúng" : "\\textbf{sai}", b[0], b[1], b[2], b[3]));
		}
		System.out.println("kiem tieu de 3 byte dung khi < 2560000, sai tu 2560000: "
				+ (dTieuDe ? "DAT" : "HONG"));
		if (!dTieuDe) loi++;
		// 2. TH1 va TH3
		double[] c1 = new double[N], c3 = new double[N], c3b = new double[N];
		double ps1 = 0, ps3 = 0, ps3b = 0, msMaHoa = 0;
		XulyNen n6 = new XulyNen(null, null, 0.6f, 10, 0);
		XulyNen n4 = new XulyNen(null, null, 0.4f, 10, 0);
		BufferedImage tam6 = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
		BufferedImage tam4 = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
		for (int k = 0; k < N; k++) {
			BufferedImage img = ANH.khung(k);
			long t = System.nanoTime();
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			ImageIO.write(img, "jpg", bos);                  // dung nhu Code 5.4
			msMaHoa += (System.nanoTime() - t) / 1e6;
			c1[k] = bos.size() + 3;
			byte[] g6 = n6.maHoaKhacBiet(img), g4 = n4.maHoaKhacBiet(img);
			c3[k] = g6.length + 4;
			c3b[k] = g4.length + 4;
			ScreenClientNen.ghepKhung(tam6, g6);
			ScreenClientNen.ghepKhung(tam4, g4);
			if (k % 10 == 9) {
				ps1 += psnr(img, ImageIO.read(new ByteArrayInputStream(bos.toByteArray())));
				ps3 += psnr(img, tam6);
				ps3b += psnr(img, tam4);
			}
		}
		ps1 /= N / 10; ps3 /= N / 10; ps3b /= N / 10; msMaHoa /= N;
		double[] khac = Arrays.copyOfRange(c3, 1, N);     // bo khung khoa dau
		Arrays.sort(khac);
		double trungViKhac = khac[khac.length / 2];
		// 3. TH2 chay that
		double[] k8 = new double[2], k2 = new double[2];
		double[][] nk8 = chayTH2(8e6, k8), nk2 = chayTH2(2e6, k2);
		double[] c2a = new double[N], c2b = new double[N];
		for (int k = 0; k < N; k++) {
			c2a[k] = nk8[k][1] + 4;
			c2b[k] = nk2[k][1] + 4;
		}
		// 4. bang muc cua TH2: ma hoa khung 0 o tung muc
		StringBuilder bMuc = new StringBuilder();
		for (int m = 0; m < XulyBangThong.TI_LE.length; m++) {
			double tl = XulyBangThong.TI_LE[m];
			byte[] j = ScreenServerBangThong.maHoa(ANH.khung(0), tl,
					XulyBangThong.CHAT_LUONG[m]);
			bMuc.append(String.format(Locale.ROOT,
					"%d & \\num{%s} & %d \\texttimes{} %d & \\num{%.2f} & \\num{%d} & \\num{%.1f}%s%n",
					m, String.valueOf(tl), (int) (W * tl), (int) (H * tl),
					XulyBangThong.CHAT_LUONG[m], j.length, 2e6 / (8.0 * (j.length + 4)),
					m < XulyBangThong.TI_LE.length - 1 ? "\\\\" : ""));
		}
		double tb1 = tb(c1), tb3 = tb(c3), tb3b = tb(c3b);
		double fps1o2 = 2e6 / (8 * tb1), fps1o8 = 8e6 / (8 * tb1);
		double fps3o2 = 2e6 / (8 * tb3), fps3bo2 = 2e6 / (8 * tb3b);
		System.out.printf(Locale.ROOT, "TH1: TB %.0f B, max %.0f B, ma hoa %.1f ms, PSNR %.1f dB,"
				+ " fps @2M %.1f, @8M %.1f%n", tb1, lonNhat(c1), msMaHoa, ps1, fps1o2, fps1o8);
		System.out.printf(Locale.ROOT, "TH2 @8M: TB %.0f B, fps do %.1f, PSNR %.1f, muc cuoi %.0f%n",
				tb(c2a), k8[0], k8[1], nk8[N - 1][0]);
		System.out.printf(Locale.ROOT, "TH2 @2M: TB %.0f B, fps do %.1f, PSNR %.1f, muc cuoi %.0f%n",
				tb(c2b), k2[0], k2[1], nk2[N - 1][0]);
		System.out.printf(Locale.ROOT, "TH3 q0.6: TB %.0f B, khoa %.0f, trung vi khac %.0f,"
				+ " PSNR %.1f, fps @2M %.1f%n", tb3, c3[0], trungViKhac, ps3, fps3o2);
		System.out.printf(Locale.ROOT, "TH3 q0.4: TB %.0f B, PSNR %.1f, fps @2M %.1f%n",
				tb3b, ps3b, fps3bo2);
		// van ban trong sach noi: o 2 Mbit/s ha muc ngay tu cac khung dau, ket thuc
		// o muc >= 2; o 8 Mbit/s ket thuc o muc thap hon (chat luong cao hon)
		boolean dMuc = nk2[3][0] >= 2 && nk2[N - 1][0] >= 2 && nk8[N - 1][0] < nk2[N - 1][0];
		System.out.println("kiem TH2 ha muc som o 2M, 8M giu muc cao hon: "
				+ (dMuc ? "DAT" : "HONG"));
		if (!dMuc) loi++;
		boolean d2 = tb3 * 3 < tb1 && ps3 > 30 && k2[0] > 2 * fps1o2 && k8[0] > 8
				&& tb(c2b) < tb(c2a);
		System.out.println("kiem TH3 nho hon TH1 > 3 lan, PSNR > 30 dB, TH2 @2M nhanh"
				+ " gap doi TH1: " + (d2 ? "DAT" : "HONG"));
		if (!d2) loi++;
		// o thay doi giua khung 9 va 10 (cho hinh), va phan dau JPEG cua mot o
		int[] a4 = ANH.khung(9).getRGB(0, 0, W, H, null, 0, W);
		int[] a5 = ANH.khung(10).getRGB(0, 0, W, H, null, 0, W);
		StringBuilder oDoi = new StringBuilder();
		int soO = 0;
		for (int oy = 0; oy * XulyNen.O < H; oy++)
			for (int ox = 0; ox * XulyNen.O < W; ox++)
				if (XulyNen.khac(a5, a4, W, ox * XulyNen.O, oy * XulyNen.O,
						Math.min(XulyNen.O, W - ox * XulyNen.O),
						Math.min(XulyNen.O, H - oy * XulyNen.O))) {
					oDoi.append(soO++ > 0 ? "," : "").append(ox + "/" + oy);
				}
		BufferedImage phang = new BufferedImage(XulyNen.O, XulyNen.O,
				BufferedImage.TYPE_INT_RGB);
		int dauO = ScreenServerBangThong.maHoa(phang, 1.0, 0.6f).length;
		System.out.println("o doi giua khung 9 va 10: " + soO + " o: " + oDoi
				+ "; JPEG o phang 80x80: " + dauO + " byte");
		if (tex) {
			Files.writeString(Path.of("so-o.tex"), "% sinh boi DoPhatManHinh --tex,"
					+ " KHONG sua tay\n\\newcommand{\\chnamODoi}{" + oDoi + "}%\n"
					+ "\\newcommand{\\chnamSoODoi}{" + soO + "}%\n"
					+ "\\newcommand{\\chnamDauO}{\\num{" + dauO + "}}%\n");
			StringBuilder dat = new StringBuilder("k th1 th2a th2b th3 muca mucb\n");
			for (int k = 0; k < N; k++)
				dat.append(String.format(Locale.ROOT, "%d %.1f %.1f %.1f %.1f %.0f %.0f%n", k,
						c1[k] / 1000, c2a[k] / 1000, c2b[k] / 1000, c3[k] / 1000,
						nk8[k][0], nk2[k][0]));
			Files.writeString(Path.of("khung.dat"), dat.toString());
			Files.writeString(Path.of("bang-dodai.tex"),
					"% sinh boi DoPhatManHinh --tex, KHONG sua tay\n"
					+ bDoDai.substring(0, bDoDai.length() - 3) + "\n");
			Files.writeString(Path.of("bang-muc.tex"),
					"% sinh boi DoPhatManHinh --tex, KHONG sua tay\n" + bMuc);
			Files.writeString(Path.of("bang-phat.tex"), String.format(Locale.ROOT,
					"%% sinh boi DoPhatManHinh --tex, KHONG sua tay%n"
					+ "1: JPEG mặc định, cả khung & \\num{%.0f} & \\num{%.0f} & \\num{%.1f} (ước tính) & \\num{%.1f}\\\\%n"
					+ "2: theo băng thông, đo ở \\qty{2}{Mbit/s} & \\num{%.0f} & \\num{%.0f} & \\num{%.1f} (đo) & \\num{%.1f}\\\\%n"
					+ "3: khác biệt, JPEG 0,6 & \\num{%.0f} & \\num{%.0f} & \\num{%.1f} (ước tính) & \\num{%.1f}\\\\%n"
					+ "3: khác biệt, JPEG 0,4 & \\num{%.0f} & \\num{%.0f} & \\num{%.1f} (ước tính) & \\num{%.1f}%n",
					tb1, lonNhat(c1), fps1o2, ps1, tb(c2b), lonNhat(c2b), k2[0], k2[1],
					tb3, lonNhat(c3), fps3o2, ps3, tb3b, lonNhat(c3b), fps3bo2, ps3b));
			try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(
					Path.of("so-phat.tex"), StandardCharsets.UTF_8))) {
				w.println("% sinh boi code/ch05/Code5.4/DoPhatManHinh.java --tex,"
						+ " KHONG sua tay");
				String[][] m = {
					{"Rong", "" + W}, {"Cao", "" + H}, {"SoKhung", "" + N},
					{"MotTB", f0(tb1)}, {"MotMax", f0(lonNhat(c1))}, {"MotMs", f1(msMaHoa)},
					{"MotPsnr", f1(ps1)}, {"MotFpsHai", f1(fps1o2)}, {"MotFpsTam", f1(fps1o8)},
					{"HaiTBTam", f0(tb(c2a))}, {"HaiFpsTam", f1(k8[0])}, {"HaiPsnrTam", f1(k8[1])},
					{"HaiMucTam", f0(nk8[N - 1][0])},
					{"HaiTBHai", f0(tb(c2b))}, {"HaiFpsHai", f1(k2[0])}, {"HaiPsnrHai", f1(k2[1])},
					{"HaiMucHai", f0(nk2[N - 1][0])},
					{"BaTB", f0(tb3)}, {"BaKhoa", f0(c3[0])}, {"BaKhac", f0(trungViKhac)},
					{"BaPsnr", f1(ps3)}, {"BaFpsHai", f1(fps3o2)},
					{"BaTBThap", f0(tb3b)}, {"BaPsnrThap", f1(ps3b)}, {"BaFpsHaiThap", f1(fps3bo2)},
					{"LanMotBa", f1(tb1 / tb3)}};
				for (String[] x : m)
					w.printf("\\newcommand{\\chnamPhat%s}{\\num{%s}}%%%n", x[0], x[1]);
			}
		}
		System.exit(loi > 0 ? 1 : 0);
	}

	static String f0(double x) {
		return String.format(Locale.ROOT, "%.0f", x);
	}

	static String f1(double x) {
		return String.format(Locale.ROOT, "%.1f", x);
	}
}
