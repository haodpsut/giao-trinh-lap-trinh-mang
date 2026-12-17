// Code 7.2, ban sua: chi nen khi trinh duyet xin (Accept-Encoding), doc tep MOT lan
// trong init() va dong tep, khai Content-Length khi gui nguyen ban.
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPOutputStream;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ReadPdfSua")
public class ReadPdfServletSua extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private byte[] data;   // ghi mot lan trong init(), sau do chi doc: an toan da luong

//@pdfsuaA
	@Override
	public void init() throws ServletException {
		String duongDan = System.getProperty("pdf.path", "2019_Book.pdf");
		try (InputStream in = new FileInputStream(duongDan)) {   // tu dong
			data = in.readAllBytes();
		} catch (IOException e) {
			throw new ServletException("khong doc duoc " + duongDan, e);
		}
	}

	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/pdf");
		response.setHeader("Vary", "Accept-Encoding");   // cho bo dem trung gian
		if (GzipUtilities.isGzipSupported(request)) {
			response.setHeader("Content-Encoding", "gzip");
			try (OutputStream os = new GZIPOutputStream(response.getOutputStream())) {
				os.write(data);
			}
		} else {
			response.setContentLength(data.length);
			response.getOutputStream().write(data);
		}
	}
//@pdfsuaB
}
