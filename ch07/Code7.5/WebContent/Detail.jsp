<%@page import="model.Beans.Info"%>
<%@page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Thông tin tìm kiếm</title>
</head>
<body>
<%
	List<Info> InfoList =
		(List<Info>)request.getSession().getAttribute("InfoList");
	if (InfoList!=null && InfoList.size()>0){
		for (Info info:InfoList){
%>
			Name: <%=info.getName() %><br>
			Sex: <%=info.getSex() %><br>
			Years old: <%=info.getYearsold() %><br>
			Other: <%=info.getOther() %><br>
			---------------------------<br>
<%			
		}
	}
%>
</body>
</html>