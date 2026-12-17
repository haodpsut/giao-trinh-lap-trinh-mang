package Buoi09;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

// Code 6.1, BAN SUA: do do dai bang BYTE chu khong bang ky tu,
// chi ro bang ma UTF-8 o ca hai chieu, va khong cho mai khi goi tra loi mat.
//   java Buoi09.GuiUDPSua [chuoi] [may] [cong nhan] [cong gui]
public class GuiUDPSua {
	public static void main(String[] args) {
		String str = args.length > 0 ? args[0] : "fdd";
		String may = args.length > 1 ? args[1] : "localhost";
		int congNhan = args.length > 2 ? Integer.parseInt(args[2]) : 4444;
		int congGui = args.length > 3 ? Integer.parseInt(args[3]) : 5555;
		try {
//@guisuaA
			DatagramSocket tt = new DatagramSocket(congGui);
			tt.setSoTimeout(2000);               // mat goi thi bao loi, khong treo
			byte[] b = str.getBytes(StandardCharsets.UTF_8);
			DatagramPacket lt = new DatagramPacket(b, b.length,    // so BYTE
					InetAddress.getByName(may), congNhan);
			tt.send(lt);

			DatagramPacket ltph = new DatagramPacket(new byte[1000], 1000);
			tt.receive(ltph);
			String strph = new String(ltph.getData(), ltph.getOffset(),
					ltph.getLength(), StandardCharsets.UTF_8);  // chi phan da nhan
			System.out.println(strph);
//@guisuaB
			tt.close();
		} catch (Exception e) {
			System.out.println("Loi: " + e);
		}
	}
}
