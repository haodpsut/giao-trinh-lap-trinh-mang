package Buoi04;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

// BAN SUA cua GameCaroServer. Giu nguyen giao thuc "x,y" cua Code 5.3
// (client goc dung duoc), them:
//  (1) xet thang bang LuatCaro, bao "END,<so nguoi thang>" cho moi client va
//      tu choi moi nuoc sau khi het van;
//  (2) chua du hai nguoi thi tu choi bang kiem tra, khong nho ngoai le
//      cua clients.get(1);
//  (3) ban co la mang n x n: kiem o trung O(1) thay vi duyet Vector;
//  (4) xu ly nuoc di trong khoi synchronized: hai luong khong cung sua ban co;
//  (5) client ngat ket noi thi luong THOAT VONG LAP, khong quay vong vo han.
//   java Buoi04.GameCaroServerSua [cong=4567]
public class GameCaroServerSua {
	static int n = 15;
	static int[][] ban = new int[n][n];
	static int soNuoc = 0;
	static int nguoiThang = -1;
	static Vector<XulyCaroSua> clients = new Vector<XulyCaroSua>();

	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 4567;
		try (ServerSocket server = new ServerSocket(port)) {
			while (true) {
				XulyCaroSua x = new XulyCaroSua(server.accept());
				synchronized (GameCaroServerSua.class) {   // cung khoa voi
					clients.add(x);                        // vong phat tin
				}
				x.start();
			}
		} catch (IOException e) {
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
	}

	//@nuocA
	// tra ve thong diep can gui cho MOI client, hoac null neu nuoc bi tu choi
	static synchronized String xuLyNuoc(XulyCaroSua ai, int ix, int iy) {
		int nguoi = clients.indexOf(ai);               // 0 = X, 1 = O
		if (nguoiThang >= 0) return null;              // van da ket thuc
		if (clients.size() < 2 || nguoi > 1) return null; // chua du / nguoi xem
		if (nguoi != soNuoc % 2) return null;          // sai luot
		if (ix < 0 || ix >= n || iy < 0 || iy >= n) return null; // ngoai ban
		if (ban[ix][iy] != 0) return null;             // o da danh
		ban[ix][iy] = nguoi + 1;
		soNuoc++;
		if (LuatCaro.thang(ban, ix, iy)) nguoiThang = nguoi;
		return ix + "," + iy;
	}
	//@nuocB

	static synchronized void guiTatCa(String tn) {
		for (XulyCaroSua x : clients) {
			try {
				x.dos.writeUTF(tn);
			} catch (IOException e) {
				// client nay da roi; luong cua no se tu go bo
			}
		}
	}

	static synchronized void guiLichSu(XulyCaroSua x) throws IOException {
		// client goc ve X/O theo THU TU nhan, nen phat lai dung thu tu nuoc
		for (int[] p : daDanh) x.dos.writeUTF(p[0] + "," + p[1]);
		if (nguoiThang >= 0) x.dos.writeUTF("END," + nguoiThang);
	}

	static Vector<int[]> daDanh = new Vector<int[]>();
}

class XulyCaroSua extends Thread {
	final Socket soc;
	DataInputStream dis;
	DataOutputStream dos;

	XulyCaroSua(Socket soc) throws IOException {
		this.soc = soc;
		dis = new DataInputStream(soc.getInputStream());
		dos = new DataOutputStream(soc.getOutputStream());
	}

	public void run() {
		try (soc) {
			GameCaroServerSua.guiLichSu(this);          // giu khoa khi duyet
			while (true) {
				String[] s = dis.readUTF().split(",");  // EOF -> nhay ra ngoai
				int ix, iy;
				try {
					ix = Integer.parseInt(s[0]);
					iy = Integer.parseInt(s[1]);
				} catch (RuntimeException e) {
					continue;                            // thong diep hong: bo qua
				}
				String tn;
				synchronized (GameCaroServerSua.class) {
					tn = GameCaroServerSua.xuLyNuoc(this, ix, iy);
					if (tn != null) {
						GameCaroServerSua.daDanh.add(new int[] {ix, iy});
						GameCaroServerSua.guiTatCa(tn);
						if (GameCaroServerSua.nguoiThang >= 0)
							GameCaroServerSua.guiTatCa(
									"END," + GameCaroServerSua.nguoiThang);
					}
				}
			}
		} catch (IOException e) {
			// client dong ket noi: ket thuc luong
		} finally {
			synchronized (GameCaroServerSua.class) {
				GameCaroServerSua.clients.remove(this);
			}
		}
	}
}
