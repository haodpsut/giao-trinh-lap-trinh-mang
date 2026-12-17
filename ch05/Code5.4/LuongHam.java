package Buoi07;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

// Lop do: GIA LAP mot duong truyen bang thong B bit/s tren localhost.
// Duong truyen chi chuyen mot byte moi luc: n byte ghi vao chiem duong truyen
// n*8/B giay, bat dau tu khi duong truyen ranh. Luong ghi ngu toi luc cac byte
// do "di het". Thoi gian ranh roi chi duoc tinh toi da 20 ms (du bu sai so cua
// Thread.sleep), khong duoc tich luy thanh tin dung lon.
public class LuongHam extends FilterOutputStream {
	final double bitMoiGiay;
	long ranhLuc = System.nanoTime();     // thoi diem duong truyen ranh (ns)

	public LuongHam(OutputStream out, double bitMoiGiay) {
		super(out);
		this.bitMoiGiay = bitMoiGiay;
	}

	void ham(int n) throws IOException {
		long bay = System.nanoTime();
		if (bay - ranhLuc > 20_000_000L) ranhLuc = bay;   // ranh qua 20 ms
		ranhLuc += (long) (n * 8e9 / bitMoiGiay);         // (ngu qua da: bu)
		long ns = ranhLuc - bay;
		if (ns > 0) {
			try {
				Thread.sleep(ns / 1_000_000, (int) (ns % 1_000_000));
			} catch (InterruptedException e) {
				throw new IOException(e);
			}
		}
	}

	@Override
	public void write(int b) throws IOException {
		out.write(b);
		ham(1);
	}

	@Override
	public void write(byte[] b, int off, int len) throws IOException {
		for (int i = 0; i < len; i += 1024) {            // tung khuc 1 KB
			int k = Math.min(1024, len - i);
			out.write(b, off + i, k);
			ham(k);
		}
	}
}
