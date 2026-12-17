// Code 7.7: phia CLIENT TCP, chay trong worker cua Tomcat. Cung chu ky voi
// SearchBO.getInfoList nen ProccessingBOSua chi can doi mot dong goi ham.
package model.BO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import model.Beans.Info;

public class TcpSearchBO {
//@tcpA
	public static List<Info> getInfoList(String host, int port, String key)
			throws IOException {
		List<Info> ds = new ArrayList<Info>();
		try (Socket s = new Socket()) {
			s.connect(new InetSocketAddress(host, port), 3000);  // het han ket noi
			s.setSoTimeout(Integer.getInteger("xuly.timeout.ms", 60000));
			PrintWriter out = new PrintWriter(new OutputStreamWriter(
					s.getOutputStream(), StandardCharsets.UTF_8), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(
					s.getInputStream(), StandardCharsets.UTF_8));
			out.println("TIM " + key);
			String dong;
			while ((dong = in.readLine()) != null && dong.startsWith("KQ ")) {
				String[] t = dong.substring(3).split(";", 4);
				Info a = new Info();
				a.setName(t[0]); a.setSex(t[1]);
				a.setYearsold(t[2]); a.setOther(t[3]);
				ds.add(a);
			}
			if (dong == null || !dong.equals("HET " + ds.size()))
				throw new IOException("tra loi thieu hoac sai: " + dong);
		}
		return ds;
	}
//@tcpB
}
