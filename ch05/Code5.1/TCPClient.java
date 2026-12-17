package Buoi03;

import java.io.DataInputStream;
import java.net.Socket;

// Code 5.1 (goc: Code03). Ban goc ghi cung dia chi "192.168.93.1" (may cua
// giang vien tren lop) va lap 100 lan. Doi thanh tham so:
//   java Buoi03.TCPClient [may=localhost] [cong=5000] [solan=100]
public class TCPClient {

	public static void main(String[] args) {
		//@clA
		String host = args.length > 0 ? args[0] : "localhost";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
		int solan = args.length > 2 ? Integer.parseInt(args[2]) : 100;
		try {
			for (int i = 0; i < solan; i++) {
				Socket soc = new Socket(host, port);
				DataInputStream dis = new DataInputStream(soc.getInputStream());
				System.out.println(dis.readUTF());
				Thread.sleep(500);
			}
		} catch (Exception e) {

		}
		//@clB
	}

}
