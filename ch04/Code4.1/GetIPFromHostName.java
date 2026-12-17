package Buoi03;

import java.net.InetAddress;

// Code 4.1: bản trên lớp ghi cứng "yahoo.com";
// ở đây tên miền là đối số dòng lệnh, mặc định vẫn là yahoo.com.
public class GetIPFromHostName {

	public static void main(String[] args) {
		String host = args.length > 0 ? args[0] : "yahoo.com";
		try {
			InetAddress ia[] = InetAddress.getAllByName(host);
			for (InetAddress i: ia) {
				System.out.println(i.getHostAddress());
			}
		}catch(Exception e) {
		}
	}

}
