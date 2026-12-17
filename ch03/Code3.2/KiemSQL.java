import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;

import model.Beans.Student;
import model.DAO.KetNoiCSDL;
import model.DAO.StudentDAO;

/**
 * CODE (Code 3.2): phan KHONG CAN MySQL, chay trong chay-thu.sh.
 *   1. dung lai dung cach noi chuoi cua slide tr.185-186, in cau SQL sinh ra
 *      voi du lieu binh thuong va du lieu co chu y (SQL injection);
 *   2. so sanh voi cau lenh PreparedStatement cua StudentDAO (co dinh);
 *   3. phep chia nguyen cua slide so voi Student.tinhAver();
 *   4. goi DriverManager khi classpath KHONG co driver MySQL.
 * Chay: java KiemSQL [--tex]   (--tex ghi so-jdbc.tex va bang-sql.tex)
 */
public class KiemSQL {
	static boolean dat = true;

	static void kiem(String ten, boolean ok) {
		System.out.println("kiem " + ten + ": " + (ok ? "DAT" : "HONG"));
		if (!ok) dat = false;
	}

	//@noiA
	// y nguyen cach noi chuoi cua slide (case 1 va case 3)
	static String themSlide(int id, String name, int math, int phys, int chem) {
		int avr = (math + phys + chem) / 3;
		return "Insert into students values(" + id + ",\"" + name + "\","
				+ math + "," + phys + "," + chem + "," + avr + ")";
	}

	static String suaSlide(int id, String name, int math, int phys, int chem) {
		int avr = (math + phys + chem) / 3;
		return "Update students set Name = \"" + name + "\",Math = " + math
				+ ",Phys=" + phys + ",Chem=" + chem + ",Aver=" + avr
				+ " where ID=" + id;
	}
	//@noiB

	static String tex(String s) {   // thoat ky tu dac biet, cho phep ngat sau dau phay
		return s.replace("\\", "\\textbackslash{}").replace("#", "\\#")
				.replace("%", "\\%").replace("_", "\\_").replace("&", "\\&")
				.replace(",", ",\\allowbreak{}");
	}

	static int dem(String s, char c) {
		int n = 0;
		for (char x : s.toCharArray()) if (x == c) n++;
		return n;
	}

	public static void main(String[] args) throws Exception {
		boolean ghiTex = args.length > 0 && args[0].equals("--tex");
		StringBuilder bang = new StringBuilder();
		String hang = "%s & \\code{%s} & \\code{%s} & %s\\\\\n";

		String t1 = themSlide(1, "An", 9, 8, 8);
		String t2 = themSlide(2, "B\",0,0,0,0),(99,\"X", 7, 7, 7);
		String s1 = suaSlide(1, "An", 9, 8, 8);
		String s2 = suaSlide(1, "X\",Aver=10#", 9, 8, 8);
		for (String s : new String[] {t1, t2, s1, s2}) System.out.println(s);
		kiem("ten co chu y lam INSERT them mot hang",
				t1.indexOf("),(") < 0 && t2.indexOf("),(") > 0);
		kiem("dau # bien menh de where thanh chu thich",
				s2.indexOf('#') > 0 && s2.indexOf('#') < s2.indexOf("where"));
		bang.append(String.format(hang, "thêm, bình thường", "An", tex(t1),
				"thêm 1 hàng; Aver = 8 vì chia nguyên"));
		bang.append(String.format(hang, "thêm, tên có chủ ý",
				tex("B\",0,0,0,0),(99,\"X"), tex(t2),
				"thêm 2 hàng, hàng thứ hai do người nhập tự đặt"));
		bang.append(String.format(hang, "sửa, bình thường", "An", tex(s1),
				"sửa đúng hàng ID = 1"));
		bang.append(String.format(hang, "sửa, tên có chủ ý", tex("X\",Aver=10#"),
				tex(s2), "phần sau \\# là chú thích: sửa MỌI hàng, Aver = 10"));

		//@prepA
		// PreparedStatement: cau lenh CO DINH, du lieu di rieng qua setXxx
		int dauHoi = dem(StudentDAO.SQL_THEM, '?') + dem(StudentDAO.SQL_SUA, '?');
		boolean coDinh = !StudentDAO.SQL_THEM.contains("An")
				&& !StudentDAO.SQL_SUA.contains("#");
		//@prepB
		kiem("PreparedStatement: 6 + 6 dau ? va khong chua du lieu",
				dauHoi == 12 && coDinh);
		bang.append(String.format(hang, "thêm, câu lệnh chuẩn bị",
				"bất kỳ", tex(StudentDAO.SQL_THEM),
				"câu lệnh không đổi; tên chỉ là giá trị của dấu ? thứ hai"));

		// phep chia nguyen
		Student st = new Student();
		st.setMath(9); st.setPhys(8); st.setChem(8);
		st.tinhAver();
		int avrSlide = (9 + 8 + 8) / 3;
		System.out.println("Aver slide = " + avrSlide + ", tinhAver = " + st.getAver());
		kiem("chia nguyen 25/3 = 8, chia thuc 8.33", avrSlide == 8 && st.getAver() == 8.33);

		// DriverManager khi khong co driver
		String loi = "", state = "";
		try {
			DriverManager.getConnection(KetNoiCSDL.getUrl(), "root", "");
		} catch (SQLException e) {
			loi = e.getMessage();
			state = e.getSQLState();
		}
		boolean coDriver = true;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			coDriver = false;
		}
		System.out.println("khong co driver: " + loi + " (SQLState " + state + ")");
		kiem("thieu driver thi DriverManager bao No suitable driver",
				!coDriver && loi.startsWith("No suitable driver found"));

		System.out.println(dat ? "KiemSQL: tat ca phep tu kiem DAT" : "KiemSQL: co phep HONG");
		if (ghiTex && dat) {
			String so = "% sinh boi code/ch03/Code3.2/KiemSQL.java --tex, KHONG sua tay\n"
					+ "\\newcommand{\\csAverNguyen}{" + avrSlide + "}%\n"
					+ "\\newcommand{\\csAverThuc}{\\num{" + st.getAver() + "}}%\n"
					+ "\\newcommand{\\csLoiDriver}{No suitable driver found}%\n"
					+ "\\newcommand{\\csSqlState}{" + state + "}%\n"
					+ "\\newcommand{\\csSoDauHoi}{" + dauHoi + "}%\n";
			Files.writeString(Path.of("so-jdbc.tex"), so, StandardCharsets.UTF_8);
			String b = bang.toString();
			Files.writeString(Path.of("bang-sql.tex"), b.substring(0, b.length() - 3),
					StandardCharsets.UTF_8);
		}
		if (!dat) System.exit(1);
	}
}
