// Code 7.2 (theo slide cua hoc phan, tr. 302-303): trang dai 10 000 dong, nen khi trinh duyet cho phep.
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/LongServlet")
public class LongServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@longA
	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("text/html");
		PrintWriter out;
		if (GzipUtilities.isGzipSupported(request)
				&& !GzipUtilities.isGzipDisabled(request)) {
			out = GzipUtilities.getGzipWriter(response);
			response.setHeader("Content-Encoding", "gzip");
		} else {
			out = response.getWriter();
		}
		String title = "Long Page";
		out.println("<!DOCTYPE html>\n<html>\n<head><title>" + title
				+ "</title></head>\n<body>\n<h1>" + title + "</h1>\n");
		String line = "Blah, blah, blah, blah, blah. "
				+ "Yadda, yadda, yadda, yadda.";
		for (int i = 0; i < 10000; i++)
			out.println(line);
		out.println("</body></html>");
		out.close(); // can cho gzip: ghi phan duoi cua luong nen
	}
//@longB
}
