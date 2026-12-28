<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.drug.servlet.Web" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String username = (String) request.getAttribute("username");
    String from = request.getParameter("from") == null ? "" : request.getParameter("from");
    String flashMsg = (String) session.getAttribute("flashMsg");
    String flashType = (String) session.getAttribute("flashType");
    String loginMsg = (String) session.getAttribute("loginMsg");
    session.removeAttribute("flashMsg");
    session.removeAttribute("flashType");
    session.removeAttribute("loginMsg");
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 药品在线招投标系统</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-box">
        <h1>药品在线招投标系统</h1>
        <div class="sub">软件工程课程设计 · 题目编号 002</div>

        <% if (loginMsg != null) { %>
            <div class="alert err"><%= Web.esc(loginMsg) %></div>
        <% } %>
        <% if (flashMsg != null) { %>
            <div class="alert <%= "err".equals(flashType) ? "err" : "ok" %>"><%= Web.esc(flashMsg) %></div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert err"><%= Web.esc(error) %></div>
        <% } %>

        <form method="post" action="<%= ctx %>/login" autocomplete="off">
            <input type="hidden" name="from" value="<%= Web.esc(from) %>">
            <div class="form-row">
                <label for="username">登录账号</label>
                <div class="field">
                    <input type="text" id="username" name="username" maxlength="20"
                           value="<%= Web.esc(username) %>" placeholder="请输入登录账号" required autofocus>
                </div>
            </div>
            <div class="form-row">
                <label for="password">登录密码</label>
                <div class="field">
                    <input type="password" id="password" name="password" maxlength="32"
                           placeholder="请输入登录密码" required>
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn">登 录</button>
            </div>
        </form>

        <div class="foot">
            还没有账号？<a href="<%= ctx %>/register">立即注册</a>
        </div>

        <div class="demo">
            <b>演示账号</b>（密码均为 123456）<br>
            系统管理员：admin　｜　招标单位：huadong　｜　投标单位：jianmin
        </div>
    </div>
</div>
</body>
</html>
