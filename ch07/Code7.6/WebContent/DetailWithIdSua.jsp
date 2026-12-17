<%-- Code 7.6: trang ket qua cua ban sua. Bon truong hop phan biet ro;
     con dang xu ly thi dat Refresh de trinh duyet tu hoi lai sau 2 giay. --%>
<%@page import="model.BO.ProccessingBOSua"%>
<%@page import="model.BO.ProccessingBOSua.Viec"%>
<%@page import="model.BO.ProccessingBOSua.TrangThai"%>
<%@page import="model.Beans.Info"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Kết quả tìm kiếm</title></head>
<body>
<%
	String id = request.getParameter("id");
	Viec v = ProccessingBOSua.get(id);
	if (v == null) {
		response.setStatus(HttpServletResponse.SC_NOT_FOUND);
%>
	<p>Không có việc nào mang mã này (sai mã hoặc đã quá hạn).</p>
<%
	} else if (v.trangThai == TrangThai.DANG_XU_LY) {
		response.setIntHeader("Refresh", 2);
%>
	<p>Đang xử lý, trang tự tải lại sau 2 giây...</p>
<%
	} else if (v.trangThai == TrangThai.LOI) {
%>
	<p>Xử lý gặp lỗi, hãy tìm lại.</p>
<%
	} else if (v.ketQua.isEmpty()) {
%>
	<p>Không tìm thấy ai.</p>
<%
	} else {
		for (Info info : v.ketQua) {
%>
	Name: <%= info.getName() %><br>
	Sex: <%= info.getSex() %><br>
	Years old: <%= info.getYearsold() %><br>
	Other: <%= info.getOther() %><br>
	---------------------------<br>
<%
		}
	}
%>
</body>
</html>
