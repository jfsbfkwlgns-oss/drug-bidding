<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ page import="com.drug.servlet.Web" %>
<%
    String ctx = request.getContextPath();
    String errorTitle = (String) request.getAttribute("errorTitle");
    String errorText = (String) request.getAttribute("errorText");
    Object codeObj = request.getAttribute("javax.servlet.error.status_code");
    int code = codeObj == null ? response.getStatus() : (Integer) codeObj;

    String msgFromFilter = (String) request.getAttribute("javax.servlet.error.message");
    if (errorTitle == null) {
        if (code == 404) {
            errorTitle = "页面不存在";
            errorText = "您访问的地址可能已被删除，或链接输入有误。";
        } else if (code == 403) {
            errorTitle = "没有访问权限";
            errorText = "当前账号不允许访问该资源。";
        } else {
            errorTitle = "系统处理出错";
            errorText = "请返回上一页重试；如果持续出现，请把该页面的操作步骤告知指导老师或开发者。";
        }
    }
    if (errorText == null) {
        errorText = msgFromFilter;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= Web.esc(errorTitle) %> - 药品在线招投标系统</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="navbar">
    <div class="brand">药品<span>在线招投标</span>系统</div>
    <nav><a href="<%= ctx %>/index">返回工作台</a></nav>
</div>
<div class="container">
    <div class="err-page">
        <div class="code"><%= code %></div>
        <h2><%= Web.esc(errorTitle) %></h2>
        <p><%= Web.esc(errorText) %></p>
        <a href="<%= ctx %>/index" class="btn">返回工作台</a>
        <a href="javascript:history.back()" class="btn ghost">返回上一页</a>
    </div>
</div>
</body>
</html>
