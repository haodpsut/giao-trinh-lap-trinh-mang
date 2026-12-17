package Buoi04;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

// BAN SUA cua FileTCPClient: chep theo khoi 8 KB, dong moi thu
// bang try-with-resources, bao loi thay vi im lang.
//   java Buoi04.FileTCPClientSua [may=localhost] [cong=5000] [tep=out.mp4]
public class FileTCPClientSua {
	public static void main(String[] args) {
		String host = args.length > 0 ? args[0] : "localhost";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
		String file = args.length > 2 ? args[2] : "out.mp4";
		//@csA
		try (Socket soc = new Socket(host, port);
				InputStream is = soc.getInputStream();
				OutputStream os = new FileOutputStream(file)) {
			byte[] buf = new byte[8192];
			int n;
			while ((n = is.read(buf)) != -1) {     // -1: server da dong
				os.write(buf, 0, n);               // ghi dung n byte
			}
		} catch (IOException e) {
			System.err.println("Nhan tep loi: " + e);
		}
		//@csB
	}
}
