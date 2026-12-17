// Code 7.5, ban noi CSDL: cung chu ky getInfoList nhu SearchDAO nhung doc bang
// JDBC (xem chuong 3). Bang gia dinh: info(name, sex, yearsold, other). URL, tai khoan
// lay tu thuoc tinh he thong; can Connector/J trong $CATALINA_HOME/lib (o WEB-INF/lib thi phai Class.forName).
package model.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Beans.Info;

public class SearchDAOJdbc {
//@jdbcA
	static final String SQL = "SELECT name, sex, yearsold, other FROM info"
			+ " WHERE name LIKE ?";

	public static List<Info> getInfoList(String key) throws SQLException {
		String url = System.getProperty("db.url",
				"jdbc:mysql://localhost:3306/ltm?useUnicode=true"
				+ "&characterEncoding=UTF-8");
		List<Info> infoList = new ArrayList<Info>();
		try (Connection con = DriverManager.getConnection(url,
				System.getProperty("db.user", "root"),
				System.getProperty("db.pass", ""));
			 PreparedStatement ps = con.prepareStatement(SQL)) {
			ps.setString(1, "%" + key + "%");   // tham so, khong noi chuoi SQL
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Info a = new Info();
					a.setName(rs.getString("name"));
					a.setSex(rs.getString("sex"));
					a.setYearsold(rs.getString("yearsold"));
					a.setOther(rs.getString("other"));
					infoList.add(a);
				}
			}
		}
		return infoList;
	}
//@jdbcB
}
