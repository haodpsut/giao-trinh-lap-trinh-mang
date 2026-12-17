package Buoi07;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Code 5.6: phat man hinh TRUONG HOP 3, toi uu bang NEN.
// Hai ky thuat: (1) JPEG voi chat luong chon duoc; (2) chi gui KHAC BIET:
// chia khung thanh o 80 x 80 diem anh, chi gui cac o doi so voi khung truoc
// (khung khoa gui du moi o, moi 50 khung mot lan).
// Goi tin mot khung: [int do dai][short so o]{[short ox][short oy][int n][n byte JPEG]}*
//   java Buoi07.ScreenServerNen [cong=5557] [chat luong=0.6] [fps=10]
public class ScreenServerNen {
	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5557;
		float cl = args.length > 1 ? Float.parseFloat(args[1]) : 0.6f;
		int fps = args.length > 2 ? Integer.parseInt(args[2]) : 10;
		try (ServerSocket server = new ServerSocket(port)) {
			while (true) {
				Socket soc = server.accept();
				new XulyNen(soc, ScreenServerBangThong::chup, cl, fps, 0).start();
			}
		} catch (IOException e) {
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
	}
}
