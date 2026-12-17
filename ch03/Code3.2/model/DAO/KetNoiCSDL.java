package model.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * CODE (Code 3.2): mot cho duy nhat giu thong tin ket noi CSDL.
 * Slide tr.179 ghi cung "jdbc:mysql://localhost:3306/studentmanagement",
 * "root", "" ngay trong main; o day thanh THAM SO co gia tri mac dinh,
 * doi bang caiDat(...) (vd tu doi so dong lenh, hoac tu web.xml o Chuong 7).
 */
public class KetNoiCSDL {
	//@ketnoiA
	// Connector/J 8: lop Driver la com.mysql.cj.jdbc.Driver (ban 5.1 cua
	// slide: com.mysql.jdbc.Driver). JDBC 4 tu nap Driver co trong classpath.
	static final String DRIVER = "com.mysql.cj.jdbc.Driver";
	static String url = "jdbc:mysql://localhost:3306/studentmanagement"
			+ "?characterEncoding=UTF-8";
	static String user = "root", pass = "";

	public static void caiDat(String url, String user, String pass) {
		KetNoiCSDL.url = url;
		KetNoiCSDL.user = user;
		KetNoiCSDL.pass = pass;
	}

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url, user, pass);
	}
	//@ketnoiB

	public static String getUrl() {
		return url;
	}
}
