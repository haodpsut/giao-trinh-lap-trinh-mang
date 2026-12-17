// Code 7.5 (code mau tren lop). Giu nguyen logic va cac dong da tat (//).
package controller;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import model.BO.ProccessingBO;

//@ctlA
@WebServlet("/SearchServlet")
public class SearchServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public SearchServlet() {

	}

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		String Key = request.getParameter("Key");
		//Xu ly---------
		//List<Info> InfoList = SearchBO.getInfoList(Key);
		String id = ProccessingBO.Xuly(Key);
		PrintWriter pw = response.getWriter();
		pw.write("Hay nho key nay:"+id);
		//--------------
		//request.getSession().setAttribute("InfoList", InfoList);
		//response.sendRedirect("Detail.jsp");
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
//@ctlB
