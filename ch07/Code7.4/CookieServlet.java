// Code 7.4 (theo slide cua hoc phan, tr. 325-326): dat 3 cookie phien va 3 cookie ben,
// roi in ra bang cac cookie ma trinh duyet GUI LEN trong chinh yeu cau nay.
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/CookieServlet")
public class CookieServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@ckA
	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		for (int i = 0; i < 3; i++) {
			// khong goi setMaxAge: cookie phien, mat khi dong trinh duyet
			Cookie cookie = new Cookie("Session-Cookie-" + i, "Cookie-Value-S" + i);
			response.addCookie(cookie);
			// song 3600 giay, trinh duyet ghi xuong dia
			cookie = new Cookie("Persistent-Cookie-" + i, "Cookie-Value-P" + i);
			cookie.setMaxAge(3600);
			response.addCookie(cookie);
		}
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		out.println("<!DOCTYPE html>\n<html><head><title>Active Cookies</title>"
				+ "</head><body><table border=\"1\">\n"
				+ "<tr><th>Cookie Name</th><th>Cookie Value</th></tr>");
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			out.println("<tr><th colspan=\"2\">No cookies</th></tr>");
		} else {
			for (Cookie cookie : cookies)
				out.println("<tr><td>" + cookie.getName() + "</td><td>"
						+ cookie.getValue() + "</td></tr>");
		}
		out.println("</table></body></html>");
	}
//@ckB
}
