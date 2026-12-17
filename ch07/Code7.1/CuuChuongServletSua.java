// Code 7.1, ban sua: khai bang ma UTF-8 TRUOC getWriter(), in tieng Viet
// co dau, kiem tham so o bien va tra ma trang thai 400 thay vi nuot moi ngoai le.
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/CuuChuongSua")
public class CuuChuongServletSua extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@suaA
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		// 1. bang ma phai dat TRUOC getWriter(), dat sau thi khong con tac dung
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter out = response.getWriter();
		int x;
		try {
			x = Integer.parseInt(request.getParameter("x"));
		} catch (NumberFormatException e) {   // ca truong hop thieu tham so (null)
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			out.print("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
					+ "</head><body><h1>Tham số x phải là số nguyên</h1>"
					+ "</body></html>");
			return;
		}
		out.print("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
				+ "<title>Cửu chương</title></head><body>"
				+ "<h1>Cửu chương của số " + x + "</h1>");
		for (int i = 1; i <= 9; i++) {
			out.print("<p>" + x + " × " + i + " = " + (x * i) + "</p>");
		}
		out.print("</body></html>");
	}
//@suaB

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");   // than POST: mac dinh ISO-8859-1
		doGet(request, response);
	}
}
