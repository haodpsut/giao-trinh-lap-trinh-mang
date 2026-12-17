package Buoi09;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

// Code 6.1, BAN SUA cua NhanUDP: giai ma dung so byte nhan duoc,
// dem do dai goi tra loi bang byte.   java Buoi09.NhanUDPSua [cong]
public class NhanUDPSua {
	public static void main(String[] args) {
		int cong = args.length > 0 ? Integer.parseInt(args[0]) : 4444;
		try {
			DatagramSocket tt = new DatagramSocket(cong);
			while (true) {
//@nhansuaA
				DatagramPacket lt = new DatagramPacket(new byte[1000], 1000);
				tt.receive(lt);
				String str = new String(lt.getData(), lt.getOffset(),
						lt.getLength(), StandardCharsets.UTF_8);
				byte[] b = str.toUpperCase().getBytes(StandardCharsets.UTF_8);
				DatagramPacket ltph = new DatagramPacket(b, b.length,
						lt.getAddress(), lt.getPort());
				tt.send(ltph);
//@nhansuaB
			}
		} catch (Exception e) {
			System.out.println("Loi: " + e);
		}
	}
}
