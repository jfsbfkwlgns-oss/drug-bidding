<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
    站点入口：访问 http://localhost:8080/drug-bidding/ 时由容器定位到本页，
    本页不做任何展示，直接转到首页控制器，避免出现 "index.jsp" 这样的地址。
--%>
<%
    response.sendRedirect(request.getContextPath() + "/index");
%>
