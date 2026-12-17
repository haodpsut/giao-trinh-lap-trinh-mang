package Buoi04;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

// BAN SUA cua Code 5.2:
//  (1) KHONG gui them -1: ket thuc tep duoc bao bang viec DONG ket noi;
//  (2) bo nho dem tep la STATIC, nap MOT lan, moi luong dung chung;
//  (3) gui ca mang byte mot lan thay vi tung byte qua Vector<Integer>;
//  (4) loi duoc ghi ra, socket luon duoc dong.
//   java Buoi04.FileTCPServerSua [cong=5000] [tep=video.mp4]
public class FileTCPServerSua {
	static String tepGui = "video.mp4";

	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
		if (args.length > 1) tepGui = args[1];
		try (ServerSocket server = new ServerSocket(port)) {
			while (true) {
				new XulyFileSua(server.accept()).start();
			}
		} catch (IOException e) {
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
	}

	static void xoaBoDem() {                        // dung khi doi tep (lop do)
		XulyFileSua.data = null;
	}
}

class XulyFileSua extends Thread {
	//@xsA
	static byte[] data = null;                     // DUNG CHUNG moi luong
	final Socket soc;

	XulyFileSua(Socket soc) {
		this.soc = soc;
	}

	static synchronized byte[] layDuLieu() throws IOException {
		if (data == null)                          // chi doc tep lan dau
			data = Files.readAllBytes(Path.of(FileTCPServerSua.tepGui));
		return data;
	}

	public void run() {
		try (soc) {
			OutputStream os = soc.getOutputStream();
			os.write(layDuLieu());                 // ca mang, khong -1
			os.flush();
		} catch (IOException e) {
			System.err.println("Gui tep loi: " + e);
		}
	}                                              // dong soc = het tep
	//@xsB
}
