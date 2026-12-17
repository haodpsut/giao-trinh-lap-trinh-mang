package Buoi07;

import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

class XulyBangThong extends Thread {
	//@mucA
	// cac MUC, tu tot nhat (0) toi tiet kiem nhat (4)
	static final double[] TI_LE = {1.0, 0.75, 0.5, 0.375, 0.25};
	static final float[] CHAT_LUONG = {0.75f, 0.7f, 0.6f, 0.5f, 0.4f};
	static final double ALPHA = 0.3;      // trong so mau moi khi lam tron B
	//@mucB
	final Socket soc;
	final Supplier<BufferedImage> nguon;
	final int fps, soKhung;               // soKhung = 0: chay mai
	DataOutputStream dos;
	DataInputStream dis;
	// nhat ky moi khung (cho lop do): {muc, so byte, ms gui, B uoc luong}
	final List<double[]> nhatKy = new ArrayList<>();

	// boc: lop do boc luong ra bang LuongHam de gia lap bang thong; null = khong
	XulyBangThong(Socket soc, Supplier<BufferedImage> nguon, int fps, int soKhung,
			java.util.function.UnaryOperator<OutputStream> boc) throws IOException {
		this.soc = soc;
		this.nguon = nguon;
		this.fps = fps;
		this.soKhung = soKhung;
		OutputStream os = soc.getOutputStream();
		dos = new DataOutputStream(boc == null ? os : boc.apply(os));
		dis = new DataInputStream(soc.getInputStream());
	}

	public void run() {
		try (soc) {
			//@guiA
			int muc = 0;
			double bUoc = 0;                                   // bit/s
			for (int k = 0; soKhung == 0 || k < soKhung; k++) {
				long tKhung = System.nanoTime();
				byte[] jpg = ScreenServerBangThong.maHoa(nguon.get(),
						TI_LE[muc], CHAT_LUONG[muc]);
				long t0 = System.nanoTime();
				dos.writeInt(jpg.length);                      // 4 byte do dai
				dos.write(jpg);
				dos.flush();
				if (dis.read() < 0) break;                     // cho xac nhan
				double giay = (System.nanoTime() - t0) / 1e9;
				double bDo = 8.0 * (jpg.length + 4) / giay;    // bang thong do
				bUoc = bUoc == 0 ? bDo : (1 - ALPHA) * bUoc + ALPHA * bDo;
				double ngan = bUoc / (8.0 * fps);              // byte/khung
				nhatKy.add(new double[] {muc, jpg.length, giay * 1000, bUoc});
				if (jpg.length > ngan && muc < TI_LE.length - 1) muc++;
				else if (jpg.length < 0.4 * ngan && muc > 0) muc--;
				long conLai = 1_000_000_000L / fps - (System.nanoTime() - tKhung);
				if (conLai > 0) Thread.sleep(conLai / 1_000_000);  // giu <= fps
			}
			//@guiB
		} catch (IOException | InterruptedException e) {
			// client dong cua so: ket thuc luong
		}
	}
}
