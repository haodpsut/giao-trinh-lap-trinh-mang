// Code 7.7: MAY XU LY rieng, nhan viec tim kiem qua TCP. Giao thuc dong van ban UTF-8:
//   client gui:  TIM <key>\n
//   server tra:  KQ <name>;<sex>;<yearsold>;<other>\n  (0 hoac nhieu dong)  roi  HET <so dong>\n
// Moi ket noi mot luong nhu chuong 5; viec cham (SearchBO) chay o day, khong chay trong Tomcat.
package tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import model.BO.SearchBO;
import model.Beans.Info;

public class XuLyServer extends Thread {
	private final ServerSocket server;

	public XuLyServer(int port) throws IOException {
		server = new ServerSocket(port);   // port 0: he dieu hanh chon cong trong
		setDaemon(true);
	}

	public int getPort() { return server.getLocalPort(); }

//@xlA
	@Override
	public void run() {
		while (!server.isClosed()) {
			try {
				Socket s = server.accept();                 // chan cho ket noi
				new Thread(() -> phucVu(s)).start();
			} catch (IOException e) {
				return;                                     // server da dong
			}
		}
	}

	static void phucVu(Socket s) {
		try (s;
			 BufferedReader in = new BufferedReader(new InputStreamReader(
					 s.getInputStream(), StandardCharsets.UTF_8));
			 PrintWriter out = new PrintWriter(new OutputStreamWriter(
					 s.getOutputStream(), StandardCharsets.UTF_8), true)) {
			String dong = in.readLine();                    // chan cho lenh
			if (dong == null || !dong.startsWith("TIM ")) {
				out.println("LOI lenh khong hop le");
				return;
			}
			List<Info> ds = SearchBO.getInfoList(dong.substring(4));
			for (Info a : ds) {
				out.println("KQ " + a.getName() + ";" + a.getSex() + ";"
						+ a.getYearsold() + ";" + a.getOther());
			}
			out.println("HET " + ds.size());
		} catch (IOException e) {
			System.err.println("XuLyServer: " + e.getMessage());
		}
	}
//@xlB

	public void dong() throws IOException { server.close(); }

	public static void main(String[] args) throws IOException {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 9090;
		XuLyServer x = new XuLyServer(port);
		System.out.println("XuLyServer nghe o cong " + x.getPort());
		x.setDaemon(false);
		x.start();
	}
}
