// Code 7.2 (code mau tren lop). Giu nguyen logic.
// Doi cho ghi cung: ban goc mo "C:/Users/ASUS/Downloads/2019_Book.pdf"; o day duong dan
// lay tu thuoc tinh he thong pdf.path (Tomcat: them -Dpdf.path=... vao CATALINA_OPTS).
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@pdfA
@WebServlet("/ReadPdfServlet")
public class ReadPdfServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public ReadPdfServlet() {
		super();
	}
	static byte[] data = null;
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/pdf");
		response.setHeader("Content-Encoding", "gzip");
		FileInputStream fis = new FileInputStream(
				System.getProperty("pdf.path", "2019_Book.pdf"));   // goc: ghi cung
		BufferedInputStream bis = new BufferedInputStream(fis);
		BufferedOutputStream os = new BufferedOutputStream(
				new GZIPOutputStream(response.getOutputStream()));
		if (data==null) {
			data = bis.readAllBytes();
		}
		os.write(data);
		os.close();
	}
//@pdfB

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
