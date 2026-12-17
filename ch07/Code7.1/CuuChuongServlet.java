// Code 7.1 (code mau tren lop). Giu nguyen logic cua code mau; chi ngat cac dong dai.
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@cuuA
@WebServlet("/CuuChuongServlet")
public class CuuChuongServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public CuuChuongServlet() {
		super();
	}

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		try {
			int x = Integer.parseInt(request.getParameter("x"));
			response.setContentType("text/html");
			PrintWriter out = response.getWriter();
			out.print("<html><head></head><body><h1>Cuu chuong cua so "
					+ x + " la </h1>");
			for (int i = 1; i <= 9; i++) {
				out.print("<p> " + x + "*" + i + "=" + (x * i) + " </p>");
			}
			out.print("</body></html>");
		} catch (Exception e) {
			PrintWriter out = response.getWriter();
			out.print("<html><head></head><body><h1>Co loi</h1></body></html>");
		}
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
//@cuuB
