package GiaoTiep2TienTrinh;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * CODE (Code 3.1): loi cua Code 3.1 (ban lop) KHONG GIAO DIEN, de do va tu kiem.
 * P1 va P2 giu dung vai tro cua Code 3.1 (ban lop) (P1 ghi writeUTF vao pipe, P2 doc
 * readUTF), chi bo JFrame. Bon phep do:
 *   1. gui n tin tu luong P1 sang luong P2: ca hai cung mot PID;
 *   2. so byte writeUTF ghi ra cho chuoi khong dau va co dau;
 *   3. bo dem cua pipe: P1 ghi ma P2 chua doc thi P1 bi CHAN sau bao nhieu tin;
 *   4. luong ghi da ket thuc: vong doc kieu Code 3.1 (ban lop) (catch rong, while true)
 *      quay mai; ban sua thoat sau loi dau tien.
 * Chay: java GiaoTiep2TienTrinh.PipeDo [--tex]
 */
public class PipeDo {
	static boolean dat = true;

	static void kiem(String ten, boolean ok) {
		System.out.println("kiem " + ten + ": " + (ok ? "DAT" : "HONG"));
		if (!ok) dat = false;
	}

	//@haiA
	// Phep do 1: P1, P2 cua Code 3.1 (ban lop) bo giao dien; hai LUONG, mot JVM
	static List<String> guiNhan(int n, long[] pid) throws Exception {
		PipedOutputStream pos = new PipedOutputStream();
		PipedInputStream pis = new PipedInputStream(pos);
		List<String> nhan = Collections.synchronizedList(new ArrayList<>());
		Thread p1 = new Thread(() -> {
			pid[0] = ProcessHandle.current().pid();
			Random rand = new Random(2026);      // Code 3.1 (ban lop): new Random()
			try {
				DataOutputStream dos = new DataOutputStream(pos);
				for (int i = 0; i < n; i++)
					dos.writeUTF("Toi " + rand.nextInt(100) + " tuoi!");
			} catch (IOException e) {
				System.out.println("P1 loi: " + e.getMessage());
			}
		}, "P1");
		Thread p2 = new Thread(() -> {
			pid[1] = ProcessHandle.current().pid();
			try {
				DataInputStream dis = new DataInputStream(pis);
				for (int i = 0; i < n; i++) nhan.add(dis.readUTF());
			} catch (IOException e) {
				System.out.println("P2 loi: " + e.getMessage());
			}
		}, "P2");
		p2.start(); p1.start();
		p1.join(); p2.join();
		return nhan;
	}
	//@haiB

	static int soByteUTF(String s) throws IOException {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		new DataOutputStream(b).writeUTF(s);
		return b.size();
	}

	// Phep do 3: P1 ghi lien tuc, P2 chua doc; dem so tin ghi xong truoc khi bi chan
	static int[] boDem(String tin, int tong) throws Exception {
		PipedOutputStream pos = new PipedOutputStream();
		PipedInputStream pis = new PipedInputStream(pos);
		AtomicInteger dem = new AtomicInteger();
		Thread p1 = new Thread(() -> {
			try {
				DataOutputStream dos = new DataOutputStream(pos);
				for (int i = 0; i < tong; i++) {
					dos.writeUTF(tin);
					dem.incrementAndGet();
				}
			} catch (IOException e) {
				System.out.println("P1 loi: " + e.getMessage());
			}
		}, "P1");
		p1.start();
		int truoc = -1;
		while (dem.get() != truoc) {      // cho toi khi dem dung yen 300 ms
			truoc = dem.get();
			Thread.sleep(300);
		}
		int truocChan = dem.get();
		int trongPipe = pis.available();
		boolean biChan = p1.getState() == Thread.State.TIMED_WAITING
				|| p1.getState() == Thread.State.WAITING;
		DataInputStream dis = new DataInputStream(pis);   // P2 bat dau doc
		int doc = 0;
		for (int i = 0; i < tong; i++) {
			if (dis.readUTF().equals(tin)) doc++;
		}
		p1.join(5000);
		return new int[] {truocChan, trongPipe, biChan ? 1 : 0, doc, p1.isAlive() ? 0 : 1};
	}

	//@vongA
	// Phep do 4: luong ghi da ket thuc. Vong doc y nhu P2.run() cua Code 3.1 (ban lop)
	// (moi vong tao DataInputStream, catch rong), them co 'dung' de do.
	static volatile boolean dung = false;

	static int[] vongDoc(boolean banSua, AtomicReference<String> loiDau)
			throws Exception {
		PipedOutputStream pos = new PipedOutputStream();
		PipedInputStream pis = new PipedInputStream(pos);
		Thread p1 = new Thread(() -> {
			try {
				new DataOutputStream(pos).writeUTF("Toi 42 tuoi!");
			} catch (IOException e) {
				System.out.println("P1 loi: " + e.getMessage());
			}
		}, "P1");
		p1.start();
		p1.join();                           // P1 ghi mot tin roi KET THUC
		AtomicInteger soTin = new AtomicInteger(), soLoi = new AtomicInteger();
		dung = false;
		Thread p2 = new Thread(() -> {
			while (!dung) {
				try {
					DataInputStream dis = new DataInputStream(pis);
					dis.readUTF();
					soTin.incrementAndGet();
				} catch (Exception e) {      // Code 3.1 (ban lop): catch rong
					soLoi.incrementAndGet();
					loiDau.compareAndSet(null, e.getMessage());
					if (banSua) break;       // ban sua: thoat vong lap
				}
			}
		}, "P2");
		p2.start();
		Thread.sleep(100);                   // de vong doc chay 100 ms
		dung = true;
		p2.join();
		return new int[] {soTin.get(), soLoi.get()};
	}
	//@vongB

	public static void main(String[] args) throws Exception {
		boolean tex = args.length > 0 && args[0].equals("--tex");
		StringBuilder so = new StringBuilder("% sinh boi code/ch03/Code3.1/"
				+ "PipeDo.java --tex, KHONG sua tay\n");
		StringBuilder may = new StringBuilder("% sinh boi PipeDo --tex; DO TREN"
				+ " MAY THAT, moi lan chay mot khac\n");

		// 1. hai luong, mot tien trinh
		int n = 5;
		long[] pid = new long[2];
		List<String> nhan = guiNhan(n, pid);
		Random rand = new Random(2026);
		List<String> gui = new ArrayList<>();
		for (int i = 0; i < n; i++) gui.add("Toi " + rand.nextInt(100) + " tuoi!");
		System.out.println("P1 gui: " + gui);
		System.out.println("P2 nhan: " + nhan);
		System.out.println("PID cua luong P1 = " + pid[0] + ", cua luong P2 = " + pid[1]);
		kiem("P2 nhan du va dung thu tu " + n + " tin", nhan.equals(gui));
		kiem("hai luong cung mot PID (mot tien trinh)", pid[0] == pid[1] && pid[0] > 0);
		so.append(mac("csSoTin", "" + n)).append(mac("csTinDau", gui.get(0)));

		// 2. so byte cua writeUTF
		String khong = "Toi 42 tuoi!", co = "Tôi 42 tuổi!";
		int bk = soByteUTF(khong), bc = soByteUTF(co);
		System.out.println("writeUTF(\"" + khong + "\"): " + khong.length()
				+ " ky tu, " + bk + " byte");
		System.out.println("writeUTF(\"" + co + "\"): " + co.length()
				+ " ky tu, " + bc + " byte");
		kiem("writeUTF = 2 byte do dai + UTF-8", bk == 2 + khong.getBytes(
				StandardCharsets.UTF_8).length && bc == 2 + co.getBytes(StandardCharsets.UTF_8).length);
		so.append(mac("csKyTu", "" + khong.length())).append(mac("csByteKhong", "" + bk))
			.append(mac("csByteCo", "" + bc));

		// 3. bo dem pipe
		int[] b = boDem(khong, 100);
		int boDem = 1024;                     // PipedInputStream mac dinh
		System.out.println("P1 ghi xong " + b[0] + " tin (" + b[0] * bk
				+ " byte) roi bi chan; trong pipe co " + b[1] + " byte; "
				+ "P2 doc du " + b[3] + " tin, P1 ket thuc: " + (b[4] == 1));
		kiem("P1 bi chan khi day bo dem " + boDem + " byte",
				b[0] == boDem / bk && b[1] == boDem && b[2] == 1);
		kiem("P2 doc thi P1 chay tiep, du 100 tin", b[3] == 100 && b[4] == 1);
		so.append(mac("csBoDem", "" + boDem)).append(mac("csTinChan", "" + b[0]))
			.append(mac("csByteChan", "" + b[0] * bk)).append(mac("csTongTin", "100"));

		// 4. vong doc khi luong ghi da chet
		AtomicReference<String> loi1 = new AtomicReference<>();
		int[] v1 = vongDoc(false, loi1);
		AtomicReference<String> loi2 = new AtomicReference<>();
		int[] v2 = vongDoc(true, loi2);
		System.out.println("Code 3.1 (ban lop): doc " + v1[0] + " tin, nuot " + v1[1]
				+ " ngoai le trong 100 ms, loi dau: " + loi1.get());
		System.out.println("ban sua: doc " + v2[0] + " tin, " + v2[1]
				+ " ngoai le roi thoat, loi: " + loi2.get());
		kiem("vong Code 3.1 (ban lop) quay mai sau khi P1 ket thuc", v1[0] == 1 && v1[1] > 100);
		kiem("ban sua thoat sau dung 1 ngoai le", v2[0] == 1 && v2[1] == 1);
		so.append(mac("csLoiPipe", loi1.get()));
		may.append(mac("csSoNgoaiLe", "" + v1[1]));

		System.out.println(dat ? "PipeDo: tat ca phep tu kiem DAT" : "PipeDo: co phep HONG");
		if (tex && dat) {
			Files.writeString(Path.of("so-pipe.tex"), so.toString(), StandardCharsets.UTF_8);
			Files.writeString(Path.of("so-maythat-pipe.tex"), may.toString(),
					StandardCharsets.UTF_8);
		}
		if (!dat) System.exit(1);
	}

	static String mac(String ten, String gt) {
		return "\\newcommand{\\" + ten + "}{" + gt + "}%\n";
	}
}
