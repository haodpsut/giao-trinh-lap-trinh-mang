package GiaoTiep2TienTrinh;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.Random;

/**
 * CODE (Code 3.1): HAI TIEN TRINH THAT giao tiep qua pipe cua he
 * dieu hanh. Tien trinh cha khoi dong mot JVM thu hai (tien trinh con)
 * bang ProcessBuilder; cha ghi writeUTF vao stdin cua con, con tra loi
 * qua stdout. Hai tien trinh co hai PID khac nhau, hai vung nho rieng.
 * Chay: java -cp out GiaoTiep2TienTrinh.HaiTienTrinh [so tin, mac dinh 3]
 */
public class HaiTienTrinh {

	public static void main(String[] args) throws Exception {
		if (args.length > 0 && args[0].equals("con")) {
			con();
			return;
		}
		int n = args.length > 0 ? Integer.parseInt(args[0]) : 3;
		//@chaA
		String java = ProcessHandle.current().info().command().orElse("java");
		ProcessBuilder pb = new ProcessBuilder(java, "-cp",
				System.getProperty("java.class.path"),
				"GiaoTiep2TienTrinh.HaiTienTrinh", "con");
		pb.redirectError(ProcessBuilder.Redirect.INHERIT);
		Process p = pb.start();                    // JVM thu hai
		long cha = ProcessHandle.current().pid();
		System.out.println("PID cha = " + cha + ", PID con = " + p.pid());
		int dung = 0;
		try (DataOutputStream dos = new DataOutputStream(p.getOutputStream());
				DataInputStream dis = new DataInputStream(p.getInputStream())) {
			Random rand = new Random(2026);
			for (int i = 0; i < n; i++) {
				String tin = "Toi " + rand.nextInt(100) + " tuoi!";
				dos.writeUTF(tin);
				dos.flush();                           // stdin cua con co dem
				String tl = dis.readUTF();             // chan cho con tra loi
				System.out.println("cha nhan: " + tl);
				if (tl.equals("PID " + p.pid() + " nhan: " + tin)) dung++;
			}
		}                                  // dong stdin: con doc gap EOF
		int ma = p.waitFor();
		//@chaB
		boolean ok = cha != p.pid() && dung == n && ma == 0;
		System.out.println("kiem hai tien trinh, hai PID, " + n + " tin: "
				+ (ok ? "DAT" : "HONG"));
		if (!ok) System.exit(1);
	}

	//@conA
	static void con() throws IOException {
		DataInputStream dis = new DataInputStream(System.in);
		DataOutputStream dos = new DataOutputStream(System.out);
		long pid = ProcessHandle.current().pid();
		try {
			while (true) {
				String s = dis.readUTF();          // chan cho cha gui
				dos.writeUTF("PID " + pid + " nhan: " + s);
				dos.flush();
			}
		} catch (EOFException e) {                 // cha da dong pipe
		}
	}
	//@conB
}
