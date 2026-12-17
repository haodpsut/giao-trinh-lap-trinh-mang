// Code 7.2 (theo slide cua hoc phan, tr. 295-296): in dong yeu cau va moi tieu de thanh bang HTML.
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/HeaderServlet")
public class HeaderServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@hdA
	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		String title = "Servlet Example: Showing Request Headers";
		out.println("<!DOCTYPE html>\n<html><head><title>" + title
				+ "</title></head><body><h1>" + title + "</h1>\n"
				+ "<b>Request Method: </b>" + request.getMethod() + "<br>\n"
				+ "<b>Request URI: </b>" + request.getRequestURI() + "<br>\n"
				+ "<b>Request Protocol: </b>" + request.getProtocol() + "<br>\n"
				+ "<table border=\"1\">\n<tr><th>Header Name<th>Header Value");
		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String headerName = headerNames.nextElement();
			out.println("<tr><td>" + headerName);
			out.println("    <td>" + request.getHeader(headerName));
		}
		out.println("</table>\n</body></html>");
	}
//@hdB
}
