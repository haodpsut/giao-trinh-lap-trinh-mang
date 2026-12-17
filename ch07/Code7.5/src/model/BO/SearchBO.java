// Code 7.5 (code mau tren lop). Giu nguyen.
package model.BO;

import java.util.List;

import model.Beans.Info;
import model.DAO.SearchDAO;

public class SearchBO {

	public static List<Info> getInfoList(String key) {
		return SearchDAO.getInfoList(key);
	}

}
