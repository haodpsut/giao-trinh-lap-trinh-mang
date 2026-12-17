// Code 7.6: bo dieu khien cua ban sua. Kiem tham so o bien, giao viec cho be
// worker, roi CHUYEN HUONG trinh duyet sang trang ket qua (mau POST/Redirect/GET);
// het cho trong hang doi thi tra 503 kem Retry-After thay vi tao them luong.
package controller;

import java.io.IOException;
import java.util.concurrent.RejectedExecutionException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import model.BO.ProccessingBOSua;

@WebServlet("/SearchSua")
public class SearchServletSua extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@ctlsuaA
	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String key = request.getParameter("Key");
		if (key == null || key.isBlank() || key.length() > 50) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST,
					"Key phai co tu 1 toi 50 ky tu");
			return;
		}
		String id;
		try {
			id = ProccessingBOSua.Xuly(key.strip());
		} catch (RejectedExecutionException e) {
			response.setIntHeader("Retry-After", 10);
			response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
					"May chu dang ban, thu lai sau 10 giay");
			return;
		}
		response.sendRedirect("DetailWithIdSua.jsp?id=" + id);
	}

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
//@ctlsuaB
}
