package Buoi09;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

// Code 6.1 (goc: Code07). Ban goc ghi cung cong 4444; nay la doi so:
//   java Buoi09.NhanUDP [cong]
public class NhanUDP {
	public static void main(String[] args) {
		int cong = args.length > 0 ? Integer.parseInt(args[0]) : 4444;
		try {
//@nhanA
			DatagramSocket tt = new DatagramSocket(cong);
			while (true) {
				DatagramPacket lt = new DatagramPacket(new byte[1000], 1000);
				tt.receive(lt);
				String str = new String(lt.getData())
						.substring(0, lt.getLength());
				str = str.toUpperCase();
				DatagramPacket ltph = new DatagramPacket(str.getBytes(),
						str.length(), lt.getAddress(), lt.getPort());
				tt.send(ltph);
			}
//@nhanB
		} catch (Exception e) {

		}

	}
}
