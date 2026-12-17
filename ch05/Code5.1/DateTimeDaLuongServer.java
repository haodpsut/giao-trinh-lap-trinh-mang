package Buoi03;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Code 5.1, Muc 5.3: cau truc TCP DA LUONG cho DateTime server.
//   java Buoi03.DateTimeDaLuongServer [cong=5000] [tre=0] [soluong=0]
// soluong = 0: moi client mot luong moi (giong Code04, Code05, Code06);
// soluong > 0: be luong co dinh soluong luong (ExecutorService).
public class DateTimeDaLuongServer {

	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
		int tre = args.length > 1 ? Integer.parseInt(args[1]) : 0;
		int soLuong = args.length > 2 ? Integer.parseInt(args[2]) : 0;
		ExecutorService be = soLuong > 0
				? Executors.newFixedThreadPool(soLuong) : null;
		//@dlA
		try (ServerSocket server = new ServerSocket(port)) {
			while (true) {
				Socket soc = server.accept();       // luong chinh chi accept
				Runnable viec = () -> {
					try (soc) {                     // luong con phuc vu, dong
						DateTimeTCPServerSua.phucVu(soc, tre);
					} catch (IOException e) {
						System.err.println("Client loi: " + e);
					}
				};
				if (be == null) new Thread(viec).start(); // 1 client, 1 luong
				else be.execute(viec);                    // hoac giao be luong
			}
		} catch (IOException e) {
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
		//@dlB
	}
}
