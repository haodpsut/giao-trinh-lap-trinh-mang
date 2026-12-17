// Code 7.6: ban sua cua ProccessingBO (Code 7.5). Ba thay doi:
// (1) AtomicLong thay cho count++; (2) ConcurrentHashMap thay cho HashMap;
// (3) be worker co so luong co dinh va hang doi co gioi han thay cho "moi yeu cau mot luong".
// Them trang thai cua viec de trang ket qua phan biet "dang xu ly" voi "khong tim thay".
package model.BO;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import model.Beans.Info;

public class ProccessingBOSua {
//@viecA
	public enum TrangThai { DANG_XU_LY, XONG, LOI }

	public static final class Viec {
		public final String key;
		public final long taoLuc = System.currentTimeMillis();
		public volatile TrangThai trangThai = TrangThai.DANG_XU_LY;
		public volatile List<Info> ketQua;   // chi doc khi trangThai == XONG
		public volatile long xongLuc;        // System.nanoTime() khi xong

		Viec(String key) { this.key = key; }
	}
//@viecB

//@beA
	static final int SO_WORKER = Integer.getInteger("worker.count", 4);
	static final int HANG_DOI = Integer.getInteger("worker.queue", 100);
	private static final AtomicLong count = new AtomicLong();
	private static final ConcurrentHashMap<String, Viec> result =
			new ConcurrentHashMap<>();
	private static final AtomicInteger soLuong = new AtomicInteger();
	private static final ExecutorService be = new ThreadPoolExecutor(
			SO_WORKER, SO_WORKER, 0L, TimeUnit.MILLISECONDS,
			new ArrayBlockingQueue<Runnable>(HANG_DOI), r -> {
				Thread t = new Thread(r, "worker-" + soLuong.incrementAndGet());
				t.setDaemon(true);
				return t;
			});

	// Nhan viec, tra id ngay; hang doi day: RejectedExecutionException
	public static String Xuly(String key) {
		String id = "id" + count.incrementAndGet();   // nguyen tu, khong trung
		Viec v = new Viec(key);
		result.put(id, v);                              // dat TRUOC khi giao viec
		try {
			be.execute(() -> {
				try {
					v.ketQua = timKiem(key);
					v.trangThai = TrangThai.XONG;
				} catch (IOException | RuntimeException e) {
					v.trangThai = TrangThai.LOI;
				}
				v.xongLuc = System.nanoTime();
			});
		} catch (RejectedExecutionException e) {
			result.remove(id);
			throw e;
		}
		return id;
	}

	// Tim tai cho (SearchBO), hoac qua TCP khi co -Dxuly.tcp=host:port
	static List<Info> timKiem(String key) throws IOException {
		String tcp = System.getProperty("xuly.tcp");
		if (tcp == null) return SearchBO.getInfoList(key);
		int i = tcp.lastIndexOf(':');
		return TcpSearchBO.getInfoList(tcp.substring(0, i),
				Integer.parseInt(tcp.substring(i + 1)), key);
	}

	public static Viec get(String id) {
		return (id == null) ? null : result.get(id);
	}

	// Bo cac viec da xong qua tuoiMs ms; goi dinh ky de bang khong phinh
	public static int donDep(long tuoiMs) {
		long moc = System.currentTimeMillis() - tuoiMs;
		int truoc = result.size();
		result.values().removeIf(v -> v.trangThai != TrangThai.DANG_XU_LY
				&& v.taoLuc < moc);
		return truoc - result.size();
	}

	public static int soViec() { return result.size(); }

	// Goi tu contextDestroyed: dung nhan viec moi, cho viec dang chay xong
	public static void tat() throws InterruptedException {
		be.shutdown();
		be.awaitTermination(5, TimeUnit.SECONDS);
	}
//@beB
}
