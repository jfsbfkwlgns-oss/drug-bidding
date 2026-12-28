<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.drug.servlet.Web" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String username = (String) request.getAttribute("username");
    String unitName = (String) request.getAttribute("unitName");
    String legalPerson = (String) request.getAttribute("legalPerson");
    String phone = (String) request.getAttribute("phone");
    String email = (String) request.getAttribute("email");
    String address = (String) request.getAttribute("address");
    Integer role = (Integer) request.getAttribute("role");
    int roleVal = role == null ? 1 : role;
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 - 药品在线招投标系统</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-box wide">
        <h1>单位注册</h1>
        <div class="sub">请选择注册类型并填写单位基本信息，带 <span class="req">*</span> 的为必填项</div>

        <% if (error != null) { %>
            <div class="alert err"><%= Web.esc(error) %></div>
        <% } %>

        <form method="post" action="<%= ctx %>/register" autocomplete="off">
            <div class="form-row">
                <label>注册类型<span class="req">*</span></label>
                <div class="field">
                    <label style="display:inline-block;margin-right:18px;font-weight:400;">
                        <input type="radio" name="role" value="1" <%= roleVal == 1 ? "checked" : "" %>>
                        投标单位（参与投标）
                    </label>
                    <label style="display:inline-block;font-weight:400;">
                        <input type="radio" name="role" value="2" <%= roleVal == 2 ? "checked" : "" %>>
                        招标单位（发布招标）
                    </label>
                </div>
            </div>
            <div class="form-row">
                <label for="username">登录账号<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="username" name="username" maxlength="20"
                           value="<%= Web.esc(username) %>" placeholder="3~20 位字母、数字或下划线" required>
                </div>
            </div>
            <div class="form-row">
                <label for="password">登录密码<span class="req">*</span></label>
                <div class="field">
                    <input type="password" id="password" name="password" maxlength="32"
                           placeholder="不少于 6 位" required>
                </div>
            </div>
            <div class="form-row">
                <label for="password2">确认密码<span class="req">*</span></label>
                <div class="field">
                    <input type="password" id="password2" name="password2" maxlength="32"
                           placeholder="请再次输入密码" required>
                </div>
            </div>
            <div class="form-row">
                <label for="unitName">单位名称<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="unitName" name="unitName" maxlength="100"
                           value="<%= Web.esc(unitName) %>" placeholder="如：济民药业有限公司" required>
                </div>
            </div>
            <div class="form-row">
                <label for="legalPerson">法人姓名</label>
                <div class="field">
                    <input type="text" id="legalPerson" name="legalPerson" maxlength="30"
                           value="<%= Web.esc(legalPerson) %>">
                </div>
            </div>
            <div class="form-row">
                <label for="phone">联系电话</label>
                <div class="field">
                    <input type="text" id="phone" name="phone" maxlength="20"
                           value="<%= Web.esc(phone) %>" placeholder="如：0791-88882002">
                </div>
            </div>
            <div class="form-row">
                <label for="email">电子邮箱</label>
                <div class="field">
                    <input type="text" id="email" name="email" maxlength="80"
                           value="<%= Web.esc(email) %>" placeholder="用于接收系统通知（选填）">
                </div>
            </div>
            <div class="form-row">
                <label for="address">单位地址</label>
                <div class="field">
                    <input type="text" id="address" name="address" maxlength="200"
                           value="<%= Web.esc(address) %>">
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn">提交注册</button>
                <a href="<%= ctx %>/login" class="btn ghost">返回登录</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>
