package Buoi03;

import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;

// Code 5.1 (goc: Code03). Giu nguyen logic cua code mau.
// Doi duy nhat: cong 5000 ghi cung thanh tham so dong lenh (mac dinh 5000).
public class DateTimeTCPServer {

	public static void main(String[] args) {
		//@svA
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
		try {
			String mypcname = InetAddress.getLocalHost().getHostName();
			System.out.println(mypcname);
			InetAddress ia[] = InetAddress.getAllByName(mypcname);
			for (InetAddress i : ia) {
				System.out.println(i.getHostAddress());
			}

			ServerSocket server = new ServerSocket(port);
			while(true) {
				Socket soc = server.accept();
				DataOutputStream dos = new DataOutputStream(soc.getOutputStream());
				dos.writeUTF("Pham Minh Tuan:"+ new Date().toString());
			}

		}catch(Exception e) {
		}
		//@svB
	}

}
