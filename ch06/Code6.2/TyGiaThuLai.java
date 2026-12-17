package ExchangeRate;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

// Code 6.2, phan THEM: hoi ty gia co thoi gian cho va gui lai. Thay cho
// vong "gui moi giay, nhan duoc thi ve" cua ExchangeRateTable.
//   java ExchangeRate.TyGiaThuLai [may] [cong] [cho ms] [toi da lan]
public class TyGiaThuLai {
	DatagramSocket tt;
	InetAddress may;
	int cong;
	int lanGui;          // so lan gui cua lan hoi gan nhat

	public TyGiaThuLai(String may, int cong) throws Exception {
		this.tt = new DatagramSocket();
		this.may = InetAddress.getByName(may);
		this.cong = cong;
	}

//@thulaiA
	// Gui yeu cau, cho toi da choMs; het han thi gui lai, toi da toiDa lan.
	// Tra ve chuoi tra loi, hoac null neu ca toiDa lan deu khong co tra loi.
	public String hoi(String tien, int choMs, int toiDa) throws Exception {
		byte[] yc = ("ExchangeRate" + tien + "toVND").getBytes("UTF-8");
		tt.setSoTimeout(choMs);
		for (lanGui = 1; lanGui <= toiDa; lanGui++) {
			tt.send(new DatagramPacket(yc, yc.length, may, cong));
			DatagramPacket tl = new DatagramPacket(new byte[200], 200);
			try {
				while (true) {
					tt.receive(tl);
					String s = new String(tl.getData(), 0, tl.getLength(),
							"UTF-8");
					if (s.startsWith("ExchangeRate" + tien + "to"))
						return s;   // bo qua tra loi muon cua loai tien khac
				}
			} catch (SocketTimeoutException e) {
				// het han: vong for gui lai
			}
		}
		lanGui = toiDa;
		return null;
	}
//@thulaiB

	public int lanGuiCuoi() {
		return lanGui;
	}

	public static void main(String[] args) throws Exception {
		TyGiaThuLai c = new TyGiaThuLai(args.length > 0 ? args[0] : "localhost",
				args.length > 1 ? Integer.parseInt(args[1]) : 5000);
		int cho = args.length > 2 ? Integer.parseInt(args[2]) : 200;
		int toiDa = args.length > 3 ? Integer.parseInt(args[3]) : 50;
		for (String t : new String[] { "USD", "EUR", "JPY" }) {
			String s = c.hoi(t, cho, toiDa);
			System.out.println(t + " sau " + c.lanGui + " lan gui: " + s);
		}
	}
}
