// Code 7.2 (code mau tren lop). Ban KHONG nen de so sanh; giu nguyen logic, duong dan nhu ReadPdfServlet.
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ReadPdfServlet_notGzip")
public class ReadPdfServlet_notGzip extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public ReadPdfServlet_notGzip() {
		super();
	}
	static byte[] data = null;
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/pdf");
		FileInputStream fis = new FileInputStream(
				System.getProperty("pdf.path", "2019_Book.pdf"));   // goc: ghi cung
		BufferedInputStream bis = new BufferedInputStream(fis);
		BufferedOutputStream os = new BufferedOutputStream(response.getOutputStream());
		if (data==null) {
			data = bis.readAllBytes();
		}
		os.write(data);
		os.close();
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
