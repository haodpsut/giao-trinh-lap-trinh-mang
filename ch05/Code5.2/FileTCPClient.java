package Buoi04;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.net.Socket;

// Code 5.2 (goc: Code04). Doi cho ghi cung "C:\\Users\\ASUS\\Desktop\\out.mp4"
// va "localhost", 5000 thanh tham so:
//   java Buoi04.FileTCPClient [may=localhost] [cong=5000] [tep=out.mp4]
// (bo import DataInputStream khong dung cua ban goc)
public class FileTCPClient {

	public static void main(String[] args) {
		String host = args.length > 0 ? args[0] : "localhost";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
		String file = args.length > 2 ? args[2] : "out.mp4";
		//@clA
		try {
			Socket soc = new Socket(host, port);
			BufferedInputStream bis = new BufferedInputStream(
					soc.getInputStream());
			BufferedOutputStream bos = new BufferedOutputStream(
					new FileOutputStream(file));
			int c;
			while ((c=bis.read())!=-1) {
				bos.write(c);
			}
			bis.close();
			bos.close();
			soc.close();

		} catch (Exception e) {

		}
		//@clB
	}

}
