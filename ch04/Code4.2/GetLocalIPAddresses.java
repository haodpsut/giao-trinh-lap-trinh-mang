package Buoi03;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Collections;

// Code 4.2: tên máy, IP của localhost và MỌI địa chỉ IP
// của máy, duyệt qua từng giao diện mạng (NetworkInterface).
// Chạy: java Buoi03.GetLocalIPAddresses [--an]
//   --an: ẩn tên máy, thay địa chỉ bằng dấu * (khi chụp màn hình nộp bài)
public class GetLocalIPAddresses {

	//@loaiA
	// Xếp một địa chỉ vào một loại, theo các dải dành riêng
	public static String loai(InetAddress a) {
		String ban = (a instanceof Inet4Address) ? "IPv4" : "IPv6";
		if (a.isLoopbackAddress()) return ban + " loopback";
		if (a.isLinkLocalAddress()) return ban + " link-local";
		if (a.isSiteLocalAddress()) return ban + " riêng (LAN)";
		return ban + " toàn cục";
	}
	//@loaiB

	static String in(InetAddress a, boolean an) {
		String s = a.getHostAddress();
		return an ? s.replaceAll("[0-9a-fA-F]", "*") : s;
	}

	//@chinhA
	public static void main(String[] args) throws SocketException {
		boolean an = args.length > 0 && args[0].equals("--an");
		// B. IP của localhost: tên máy và một địa chỉ "đại diện"
		try {
			InetAddress myHost = InetAddress.getLocalHost();
			System.out.println("Tên máy: "
					+ (an ? "(đã ẩn)" : myHost.getHostName()));
			System.out.println("getLocalHost(): " + in(myHost, an)
					+ " [" + loai(myHost) + "]");
		} catch (UnknownHostException ex) {
			System.out.println("Không tra được tên máy: " + ex);
		}
		System.out.println("127.0.0.1 luôn là chính máy này: "
				+ InetAddress.getLoopbackAddress());
		// C. Mọi địa chỉ: duyệt từng giao diện mạng
		int nGd = 0, nDc = 0;
		for (NetworkInterface ni : Collections.list(
				NetworkInterface.getNetworkInterfaces())) {
			nGd++;
			System.out.println(ni.getName() + " (" + ni.getDisplayName()
					+ ") " + (ni.isUp() ? "đang bật" : "tắt")
					+ (ni.isLoopback() ? ", loopback" : ""));
			for (InetAddress a : Collections.list(ni.getInetAddresses())) {
				nDc++;
				System.out.println("    " + in(a, an) + "  [" + loai(a) + "]");
			}
		}
		System.out.println("Tổng: " + nGd + " giao diện, " + nDc
				+ " địa chỉ IP");
	}
	//@chinhB
}
