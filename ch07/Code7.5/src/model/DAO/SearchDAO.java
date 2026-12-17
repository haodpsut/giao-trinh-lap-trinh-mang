// Code 7.5 (code mau tren lop). Giu nguyen logic. Doi cho ghi cung: ban goc ngu Thread.sleep(30000);
// o day do tre lay tu thuoc tinh he thong dao.delay.ms (mac dinh 30000) de chay thu duoc nhanh.
package model.DAO;

import java.util.ArrayList;
import java.util.List;

import model.Beans.Info;

//@daoA
public class SearchDAO {

	public static List<Info> getInfoList(String key) {
		// Truy cap CSDL
		try {
			Thread.sleep(Long.getLong("dao.delay.ms", 30000));   // goc: 30000
		} catch (InterruptedException e) {
		}
		// Hard code
		List<Info> infoList = new ArrayList<Info>();
		{
			Info a = new Info();
			a.setName("PMTuan");
			a.setSex("Nam");
			a.setYearsold("43");
			a.setOther("Dep trai hoc gioi");
			if (a.getName().contains(key))
				infoList.add(a);
		}
//@daoB

		{
			Info a = new Info();
			a.setName("NTKhoi");
			a.setSex("Nam");
			a.setYearsold("51");
			a.setOther("Dep trai hoc gioi");
			if (a.getName().contains(key))
				infoList.add(a);
		}

		{
			Info a = new Info();
			a.setName("LTMHanh");
			a.setSex("Nu");
			a.setYearsold("48");
			a.setOther("Dep gai hoc gioi");
			if (a.getName().contains(key))
				infoList.add(a);
		}


		return infoList;
	}

}
