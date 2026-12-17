package URLConnection;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.net.URI;
import java.net.URLConnection;

// Code 4.4: bản trên lớp ghi URI "....." (để
// trống cho sinh viên điền) và tên tệp "abc.pdf"; ở đây là hai đối số.
// Chạy: java URLConnection.FileDownLoad <URL> [tệp ra, mặc định abc.pdf]
public class FileDownLoad {

	public static void main(String[] args) {
		try {
			URI uri = new URI(args.length > 0 ? args[0] : ".....");
			URLConnection conn = uri.toURL().openConnection();

			BufferedInputStream bis = new BufferedInputStream(
					conn.getInputStream());
			BufferedOutputStream bos = new BufferedOutputStream(
					new FileOutputStream(args.length > 1 ? args[1] : "abc.pdf"));

			int c;
			while ((c=bis.read())!=-1) {
				bos.write(c);
			}
			bis.close();
			bos.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}
