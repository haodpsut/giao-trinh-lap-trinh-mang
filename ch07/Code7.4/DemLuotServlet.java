// Code 7.4: dem so lan moi nguoi dung ghe trang bang HttpSession.
// Container tu tao cookie JSESSIONID; servlet chi lam viec voi doi tuong phien.
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/DemLuot")
public class DemLuotServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@phienA
	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();   // chua co thi tao moi
		Integer soLan = (Integer) session.getAttribute("soLan");
		soLan = (soLan == null) ? 1 : soLan + 1;
		session.setAttribute("soLan", soLan);
		session.setMaxInactiveInterval(30 * 60);      // het han sau 30 phut im lang
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter out = response.getWriter();
		out.print("<!DOCTYPE html><html><body><p>Mã phiên: " + session.getId()
				+ "</p><p>Phiên mới: " + session.isNew()
				+ "</p><p>Bạn đã ghé trang này " + soLan + " lần.</p>"
				+ "</body></html>");
	}
//@phienB
}
