package Buoi03;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;

// BAN SUA cua Code 5.1: mot luong, nhung
//  (1) dong socket sau moi client (try-with-resources);
//  (2) loi cua MOT client chi ghi ra va bo qua client do, server van chay;
//  (3) loi mo cong (cong da dung) thi bao ro roi thoat.
// Tham so: [cong=5000] [tre=0]: tre (ms) gia lap thoi gian phuc vu mot client,
// dung de do hien tuong client thu hai phai cho (Muc 5.2).
public class DateTimeTCPServerSua {

	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
		int tre = args.length > 1 ? Integer.parseInt(args[1]) : 0;
		//@suaA
		try (ServerSocket server = new ServerSocket(port)) {
			System.out.println("Server cho tai cong " + port);
			while (true) {
				try (Socket soc = server.accept()) {        // tu dong close
					phucVu(soc, tre);
				} catch (IOException e) {                   // loi cua 1 client
					System.err.println("Client loi: " + e);
				}
			}
		} catch (IOException e) {                           // khong mo duoc cong
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
		//@suaB
	}

	static void phucVu(Socket soc, int tre) throws IOException {
		if (tre > 0) {
			try {
				Thread.sleep(tre);                          // gia lap viec nang
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		DataOutputStream dos = new DataOutputStream(soc.getOutputStream());
		dos.writeUTF("Pham Minh Tuan:" + new Date().toString());
		dos.flush();
	}
}
