package Buoi04;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

// Code 5.2 (goc: Code04). Giu nguyen logic cua code mau. Doi hai cho ghi cung
// thanh tham so: cong 5000 va duong dan "C:\\Users\\ASUS\\Desktop\\Video_...mp4".
//   java Buoi04.FileTCPServer [cong=5000] [tep=video.mp4]
// (bo ba import khong dung cua ban goc: DataOutputStream, InetAddress, Date)
public class FileTCPServer {
	static String tepGui = "video.mp4";

	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
		if (args.length > 1) tepGui = args[1];
		//@svA
		try {
			ServerSocket server = new ServerSocket(port);
			while(true) {
				Socket soc = server.accept();
				XulyFile x = new XulyFile(soc);
				x.start();
			}

		}catch(Exception e) {
		}
		//@svB
	}
}

class XulyFile extends Thread{
	//@xlA
	Socket soc;
	Vector<Integer> data = null;
	public XulyFile(Socket soc) {
		this.soc = soc;
	}
	public void run() {
		try {
			String file = FileTCPServer.tepGui;
			BufferedInputStream bis = new BufferedInputStream(
					new FileInputStream(file));
			BufferedOutputStream bos = new BufferedOutputStream(
					soc.getOutputStream());

			if (data==null) {
				Vector<Integer> tmp = new Vector<Integer>();
				int c;
				while ((c=bis.read())!=-1) {
					tmp.add(c);
				}
				tmp.add(-1);
				bis.close();
				data = tmp;
			}

			for (Integer c:data) {
				bos.write(c);
			}

			bos.close();
			soc.close();
		}catch(Exception e) {

		}
	}
	//@xlB
}
