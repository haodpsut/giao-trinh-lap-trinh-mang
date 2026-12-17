// Code 7.5 (code mau tren lop). Giu nguyen logic.
package model.BO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Beans.Info;

//@boA
public class ProccessingBO {
	public static Map <String,List<Info>> result =
			new HashMap<String, List<Info>>();
	static int count = 0;
	public static String Xuly(String key) {
		String id = "id"+(++count);
		Xuly x = new Xuly(id,key);
		x.start();
		return id;
	}
}

class Xuly extends Thread{
	String id;
	String key;
	public Xuly(String id,String key) {
		this.id = id;
		this.key = key;
	}
	public void run() {
		System.out.println("Bat dau");
		ProccessingBO.result.put(id, SearchBO.getInfoList(key));
		System.out.println("KetThuc");
	}
	
}
//@boB
