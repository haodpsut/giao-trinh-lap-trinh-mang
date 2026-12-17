import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import model.Beans.Student;
import model.DAO.KetNoiCSDL;
import model.DAO.StudentDAO;

/**
 * CODE (Code 3.2): ban viet lai chuong trinh Ketnoi cua slide
 * tr.184-186 (them, xoa, sua, xem bang Students), giu menu va ten lop cua
 * slide. Khac slide: dung StudentDAO (PreparedStatement), bao loi thay vi
 * catch rong, URL/user/mat khau la doi so dong lenh.
 * Can MySQL dang chay va tep mysql-connector-j-8.x.jar trong classpath:
 *   java -cp out:mysql-connector-j-8.0.33.jar Ketnoi [url] [user] [matkhau]
 */
public class Ketnoi {
	public static void main(String[] args) {
		if (args.length >= 3) KetNoiCSDL.caiDat(args[0], args[1], args[2]);
		Scanner sc = new Scanner(System.in);
		try {
			System.out.println("Cot: " + StudentDAO.getColumnLabels());
			lap: while (true) {
				List<Student> ds = StudentDAO.getStudentList("");
				for (Student s : ds)
					System.out.println(s.getId() + "\t" + s.getName() + "\t"
							+ s.getMath() + "\t" + s.getPhys() + "\t"
							+ s.getChem() + "\t" + s.getAver());
				System.out.println("1. Them....2.Xoa....3.Sua....4.Ketthuc");
				int chon = sc.nextInt();
				switch (chon) {
				case 1:
					System.out.println("Them " + StudentDAO.insert(nhap(sc)) + " hang");
					break;
				case 2:
					System.out.print("Nhap ID:");
					System.out.println("Xoa " + StudentDAO.delete(sc.nextInt()) + " hang");
					break;
				case 3:
					System.out.println("Sua " + StudentDAO.update(nhap(sc)) + " hang");
					break;
				case 4:
					break lap;
				default:
					break;
				}
			}
		} catch (SQLException e) {         // slide: catch(Exception e){}
			System.out.println("Loi CSDL (SQLState " + e.getSQLState() + "): "
					+ e.getMessage());
		}
	}

	static Student nhap(Scanner sc) {
		Student s = new Student();
		System.out.print("Nhap ID:");
		s.setId(sc.nextInt());
		System.out.print("Nhap ten:");
		s.setName(sc.next());
		System.out.print("Nhap diem toan:");
		s.setMath(sc.nextInt());
		System.out.print("Nhap diem ly:");
		s.setPhys(sc.nextInt());
		System.out.print("Nhap diem hoa:");
		s.setChem(sc.nextInt());
		return s;
	}
}
