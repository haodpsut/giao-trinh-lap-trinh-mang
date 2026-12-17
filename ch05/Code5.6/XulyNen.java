package Buoi07;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.function.Supplier;

class XulyNen extends Thread {
	static final int O = 80;            // canh mot o (diem anh)
	static final int CHU_KY_KHOA = 50;  // moi 50 khung gui mot khung khoa
	final Socket soc;
	final Supplier<BufferedImage> nguon;
	final float cl;
	final int fps, soKhung;
	int[] truoc;                        // diem anh cua khung truoc (da gui)
	int dem = 0;

	XulyNen(Socket soc, Supplier<BufferedImage> nguon, float cl, int fps,
			int soKhung) {
		this.soc = soc;
		this.nguon = nguon;
		this.cl = cl;
		this.fps = fps;
		this.soKhung = soKhung;
	}

	//@khacA
	// ma hoa mot khung thanh goi tin chi chua cac o thay doi
	byte[] maHoaKhacBiet(BufferedImage img) throws IOException {
		int w = img.getWidth(), h = img.getHeight();
		int[] nay = img.getRGB(0, 0, w, h, null, 0, w);
		boolean khoa = truoc == null || dem % CHU_KY_KHOA == 0;
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		DataOutputStream d = new DataOutputStream(bos);
		d.writeShort(0);                              // cho so o, ghi sau
		int soO = 0;
		for (int oy = 0; oy * O < h; oy++)
			for (int ox = 0; ox * O < w; ox++) {
				int x0 = ox * O, y0 = oy * O;
				int cw = Math.min(O, w - x0), ch = Math.min(O, h - y0);
				if (!khoa && !khac(nay, truoc, w, x0, y0, cw, ch)) continue;
				byte[] jpg = ScreenServerBangThong.maHoa(
						img.getSubimage(x0, y0, cw, ch), 1.0, cl);
				d.writeShort(ox);
				d.writeShort(oy);
				d.writeInt(jpg.length);
				d.write(jpg);
				soO++;
			}
		truoc = nay;
		dem++;
		byte[] goi = bos.toByteArray();
		goi[0] = (byte) (soO >>> 8);                  // dien so o vao 2 byte dau
		goi[1] = (byte) soO;
		return goi;
	}

	static boolean khac(int[] a, int[] b, int w, int x0, int y0,
			int cw, int ch) {
		for (int y = y0; y < y0 + ch; y++)
			for (int x = x0; x < x0 + cw; x++)
				if (a[y * w + x] != b[y * w + x]) return true;
		return false;
	}
	//@khacB

	public void run() {
		try (soc) {
			DataOutputStream dos = new DataOutputStream(soc.getOutputStream());
			DataInputStream dis = new DataInputStream(soc.getInputStream());
			for (int k = 0; soKhung == 0 || k < soKhung; k++) {
				long t = System.nanoTime();
				byte[] goi = maHoaKhacBiet(nguon.get());
				dos.writeInt(goi.length);
				dos.write(goi);
				dos.flush();
				if (dis.read() < 0) break;                 // xac nhan cua client
				long conLai = 1_000_000_000L / fps - (System.nanoTime() - t);
				if (conLai > 0) Thread.sleep(conLai / 1_000_000);
			}
		} catch (IOException | InterruptedException e) {
			// client dong: ket thuc luong
		}
	}
}
