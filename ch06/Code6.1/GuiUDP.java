package Buoi09;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

// Code 6.1 (goc: Code07). Ban goc ghi cung chuoi "fdd", may "localhost",
// cong gui 5555, cong nhan 4444; nay la doi so dong lenh, giu mac dinh:
//   java Buoi09.GuiUDP [chuoi] [may] [cong nhan] [cong gui]
public class GuiUDP {
	public static void main(String[] args) {
		String str = args.length > 0 ? args[0] : "fdd";
		String may = args.length > 1 ? args[1] : "localhost";
		int congNhan = args.length > 2 ? Integer.parseInt(args[2]) : 4444;
		int congGui = args.length > 3 ? Integer.parseInt(args[3]) : 5555;
		try {
//@guiA
			DatagramSocket tt = new DatagramSocket(congGui);
			DatagramPacket lt = new DatagramPacket(str.getBytes(), str.length(),
					InetAddress.getByName(may), congNhan);
			tt.send(lt);

			DatagramPacket ltph = new DatagramPacket(new byte[1000], 1000);
			tt.receive(ltph);
			String strph = new String(ltph.getData())
					.substring(0, ltph.getLength());
			System.out.println(strph);
//@guiB
			tt.close(); // them: dong socket de bo do goi main nhieu lan
		} catch (Exception e) {
		}
	}

}
