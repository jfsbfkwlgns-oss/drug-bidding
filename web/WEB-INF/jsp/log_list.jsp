<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.Log" %>
<%@ include file="common/header.jspf" %>
<%
    List<Log> logs = (List<Log>) request.getAttribute("logs");
%>

<h2 class="page-title">操作日志
    <small>最近 <%= logs == null ? 0 : logs.size() %> 条 · 用于追溯关键业务操作</small>
</h2>

<div class="card">
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr><th style="width:150px;">操作时间</th><th style="width:140px;">操作人</th>
                <th style="width:110px;">操作类型</th><th>操作对象</th><th style="width:130px;">来源 IP</th></tr>
            </thead>
            <tbody>
            <%
                if (logs == null || logs.isEmpty()) {
            %>
            <tr><td colspan="5" class="empty">暂无日志记录</td></tr>
            <%
                } else {
                    for (Log lg : logs) {
            %>
            <tr>
                <td><%= fmtTime.format(lg.getLogTime()) %></td>
                <td><%= lg.getUnitName() == null ? "（未知）" : com.drug.servlet.Web.esc(lg.getUnitName()) %></td>
                <td><span class="badge blue"><%= com.drug.servlet.Web.esc(lg.getAction()) %></span></td>
                <td><%= com.drug.servlet.Web.esc(lg.getTarget()) %></td>
                <td><%= com.drug.servlet.Web.esc(lg.getIp()) %></td>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>

<p style="color:#7b8c98;font-size:12.5px;">
    说明：日志表只记录登录、招标维护、投标、评标、留言管理等关键操作，不记录浏览行为，避免日志膨胀。
</p>

<%@ include file="common/footer.jspf" %>
