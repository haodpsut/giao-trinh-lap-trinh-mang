package Buoi03;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

// Code 4.1, bản sửa: nhiều tên miền một lần, ghi rõ loại
// địa chỉ, và KHÔNG nuốt ngoại lệ như catch rỗng của bản trên lớp.
public class GetIPFromHostName2 {

	//@suaA
	public static void main(String[] args) {
		if (args.length == 0) {
			args = new String[] { "yahoo.com" };
		}
		for (String host : args) {
			try {
				long t0 = System.nanoTime();
				InetAddress[] ia = InetAddress.getAllByName(host);
				long ms = (System.nanoTime() - t0) / 1_000_000;
				System.out.println(host + ": " + ia.length
						+ " địa chỉ, tra mất " + ms + " ms");
				for (InetAddress i : ia) {
					String loai = (i instanceof Inet4Address)
							? "IPv4" : "IPv6";
					System.out.println("  " + loai + "  "
							+ i.getHostAddress());
				}
			} catch (UnknownHostException e) {
				// thông báo cho người dùng thay vì im lặng
				System.out.println(host + ": không phân giải được ("
						+ e.getMessage() + ")");
			}
		}
	}
	//@suaB
}
