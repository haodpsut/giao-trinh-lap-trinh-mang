package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Beans.Student;

/**
 * CODE (Code 3.2): truy xuat bang Students bang JDBC, viet lai bai
 * tap 1 va bai tap 2 cua slide tr.176-186. Moi cau lenh dung
 * PreparedStatement (khong noi chuoi), moi tai nguyen dong bang
 * try-with-resources. getStudentList(key) co cung dang voi
 * SearchDAO.getInfoList(key) cua Code 7.3 de Chuong 7 thay phan "Hard code".
 */
public class StudentDAO {
	public static final String SQL_TIM = "SELECT ID, Name, Math, Phys, Chem,"
			+ " Aver FROM Students WHERE Name LIKE ? ORDER BY ID";
	public static final String SQL_THEM = "INSERT INTO Students"
			+ " (ID, Name, Math, Phys, Chem, Aver) VALUES (?, ?, ?, ?, ?, ?)";
	public static final String SQL_SUA = "UPDATE Students SET Name = ?,"
			+ " Math = ?, Phys = ?, Chem = ?, Aver = ? WHERE ID = ?";
	public static final String SQL_XOA = "DELETE FROM Students WHERE ID = ?";

	// bai tap 1 cua slide: ten cac cot cua bang Students
	public static List<String> getColumnLabels() throws SQLException {
		List<String> ten = new ArrayList<String>();
		try (Connection conn = KetNoiCSDL.getConnection();
				PreparedStatement ps = conn.prepareStatement(SQL_TIM)) {
			ps.setString(1, "%");
			ResultSetMetaData rsm = ps.getMetaData();
			for (int i = 1; i <= rsm.getColumnCount(); i++)
				ten.add(rsm.getColumnLabel(i));
		}
		return ten;
	}

	//@timA
	// cung dang voi SearchDAO.getInfoList(key) cua Code 7.3
	public static List<Student> getStudentList(String key) throws SQLException {
		List<Student> ds = new ArrayList<Student>();
		try (Connection conn = KetNoiCSDL.getConnection();
				PreparedStatement ps = conn.prepareStatement(SQL_TIM)) {
			ps.setString(1, "%" + key + "%");      // nhu name.contains(key)
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {                    // tung hang mot
					Student s = new Student();
					s.setId(rs.getInt("ID"));
					s.setName(rs.getString("Name"));
					s.setMath(rs.getInt("Math"));
					s.setPhys(rs.getInt("Phys"));
					s.setChem(rs.getInt("Chem"));
					s.setAver(rs.getDouble("Aver"));
					ds.add(s);
				}
			}
		}                                  // dong rs, ps, conn theo thu tu nguoc
		return ds;
	}
	//@timB

	//@themA
	public static int insert(Student s) throws SQLException {
		try (Connection conn = KetNoiCSDL.getConnection();
				PreparedStatement ps = conn.prepareStatement(SQL_THEM)) {
			s.tinhAver();
			ps.setInt(1, s.getId());
			ps.setString(2, s.getName());      // ten co dau nhay cung an toan
			ps.setInt(3, s.getMath());
			ps.setInt(4, s.getPhys());
			ps.setInt(5, s.getChem());
			ps.setDouble(6, s.getAver());
			return ps.executeUpdate();         // so hang bi anh huong
		}
	}
	//@themB

	public static int update(Student s) throws SQLException {
		try (Connection conn = KetNoiCSDL.getConnection();
				PreparedStatement ps = conn.prepareStatement(SQL_SUA)) {
			s.tinhAver();
			ps.setString(1, s.getName());
			ps.setInt(2, s.getMath());
			ps.setInt(3, s.getPhys());
			ps.setInt(4, s.getChem());
			ps.setDouble(5, s.getAver());
			ps.setInt(6, s.getId());
			return ps.executeUpdate();
		}
	}

	public static int delete(int id) throws SQLException {
		try (Connection conn = KetNoiCSDL.getConnection();
				PreparedStatement ps = conn.prepareStatement(SQL_XOA)) {
			ps.setInt(1, id);
			return ps.executeUpdate();
		}
	}
}
