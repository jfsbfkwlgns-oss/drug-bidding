<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.User" %>
<%@ include file="common/header.jspf" %>
<%
    List<User> users = (List<User>) request.getAttribute("users");
    int role = (Integer) request.getAttribute("role");
    String keyword = (String) request.getAttribute("keyword");
%>

<h2 class="page-title">招投标单位管理
    <small>投标单位 <%= request.getAttribute("countBidder") %> 家 · 招标单位 <%= request.getAttribute("countPublisher") %> 家</small>
</h2>

<div class="card">
    <form class="toolbar" method="get" action="<%= ctx %>/user">
        <input type="hidden" name="action" value="list">
        <select name="role">
            <option value="0" <%= role == 0 ? "selected" : "" %>>全部单位</option>
            <option value="1" <%= role == 1 ? "selected" : "" %>>投标单位</option>
            <option value="2" <%= role == 2 ? "selected" : "" %>>招标单位</option>
        </select>
        <input type="text" name="keyword" value="<%= com.drug.servlet.Web.esc(keyword) %>"
               placeholder="按单位名称或账号搜索" style="width:220px;">
        <button type="submit" class="btn sm">查询</button>
        <a href="<%= ctx %>/user?action=list" class="btn sm ghost">重置</a>
    </form>

    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr>
                <th>账号</th><th>单位名称</th><th>类型</th><th>法人</th><th>联系电话</th>
                <th>注册时间</th><th>状态</th><th>操作</th>
            </tr>
            </thead>
            <tbody>
            <%
                if (users == null || users.isEmpty()) {
            %>
            <tr><td colspan="8" class="empty">没有符合条件的单位</td></tr>
            <%
                } else {
                    for (User u : users) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(u.getUsername()) %></td>
                <td><%= com.drug.servlet.Web.esc(u.getUnitName()) %></td>
                <td><span class="badge <%= u.getRole() == 1 ? "blue" : "orange" %>"><%= u.getRoleName() %></span></td>
                <td><%= com.drug.servlet.Web.esc(u.getLegalPerson()) %></td>
                <td><%= com.drug.servlet.Web.esc(u.getPhone()) %></td>
                <td><%= u.getRegTime() == null ? "—" : fmtDate.format(u.getRegTime()) %></td>
                <td>
                    <span class="badge <%= u.getStatus() == 1 ? "green" : "red" %>">
                        <%= u.getStatus() == 1 ? "正常" : "已禁用" %>
                    </span>
                </td>
                <td>
                    <div class="actions">
                        <% if (u.getStatus() == 1) { %>
                            <a class="btn sm danger" href="<%= ctx %>/user?action=toggle&userId=<%= u.getUserId() %>&st=0"
                               onclick="return confirm('禁用后该单位将无法登录，确定禁用？');">禁用</a>
                        <% } else { %>
                            <a class="btn sm" href="<%= ctx %>/user?action=toggle&userId=<%= u.getUserId() %>&st=1">启用</a>
                        <% } %>
                        <a class="btn sm ghost" href="<%= ctx %>/user?action=reset&userId=<%= u.getUserId() %>"
                           onclick="return confirm('确定将该单位密码重置为 123456？');">重置密码</a>
                    </div>
                </td>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>

<div class="alert ok" style="border-left-color:#1a6b8a;background:#f0f6f9;color:#16485c;">
    说明：单位账号由单位自行注册，管理员不直接新增账号，只做审核与维护（禁用违规单位、重置遗忘的密码）。
    重置后的初始密码为 123456，应提醒对方登录后立即修改。
</div>

<%@ include file="common/footer.jspf" %>
