<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat" %>
<%@ page import="com.drug.entity.Tender, com.drug.entity.Bid, com.drug.entity.Log" %>
<%@ include file="common/header.jspf" %>
<%
    String roleView = (String) request.getAttribute("roleView");
    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
%>

<h2 class="page-title">工作台
    <small>欢迎回来，<%= com.drug.servlet.Web.esc(curUser.getUnitName()) %>（<%= curUser.getRoleName() %>）</small>
</h2>

<%-- ============================ 管理员视图 ============================ --%>
<% if ("admin".equals(roleView)) { %>
<div class="stats">
    <div class="stat"><div class="num"><%= request.getAttribute("statUnits") %></div><div class="label">招投标单位总数</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statBidders") %></div><div class="label">投标单位</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statPublishers") %></div><div class="label">招标单位</div></div>
    <div class="stat ok"><div class="num"><%= request.getAttribute("statTenderOpen") %></div><div class="label">招标中的项目</div></div>
</div>
<div class="stats">
    <div class="stat"><div class="num"><%= request.getAttribute("statTenders") %></div><div class="label">招标项目总数</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statBids") %></div><div class="label">投投标总数</div></div>
    <div class="stat warn"><div class="num"><%= request.getAttribute("statBidsPending") %></div><div class="label">待评标投标</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statMessages") %></div><div class="label">留言总数</div></div>
</div>

<div class="card">
    <h3>快捷操作</h3>
    <div class="card-body">
        <a href="<%= ctx %>/user?action=list" class="btn">单位信息管理</a>
        <a href="<%= ctx %>/tender?action=list&scope=all" class="btn ghost">查看全部招标</a>
        <a href="<%= ctx %>/message" class="btn ghost">留言板管理</a>
        <a href="<%= ctx %>/user?action=logs" class="btn ghost">操作日志</a>
    </div>
</div>

<div class="card">
    <h3>最近操作记录</h3>
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr><th>时间</th><th>操作人</th><th>操作类型</th><th>操作对象</th><th>来源 IP</th></tr>
            </thead>
            <tbody>
            <%
                List<Log> logs = (List<Log>) request.getAttribute("recentLogs");
                if (logs == null || logs.isEmpty()) {
            %>
            <tr><td colspan="5" class="empty">暂无操作记录</td></tr>
            <%
                } else {
                    for (Log lg : logs) {
            %>
            <tr>
                <td><%= fmtTime.format(lg.getLogTime()) %></td>
                <td><%= lg.getUnitName() == null ? "—" : com.drug.servlet.Web.esc(lg.getUnitName()) %></td>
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

<%-- ============================ 招标单位视图 ============================ --%>
<% } else if ("publisher".equals(roleView)) { %>
<div class="stats">
    <div class="stat"><div class="num"><%= request.getAttribute("statMyTenders") %></div><div class="label">我发布的招标</div></div>
    <div class="stat ok"><div class="num"><%= request.getAttribute("statMyOpen") %></div><div class="label">正在招标中</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statBidsReceived") %></div><div class="label">收到的投标</div></div>
    <div class="stat warn"><div class="num"><%= request.getAttribute("statBidsPending") %></div><div class="label">待我评标</div></div>
</div>

<div class="card">
    <h3>快捷操作</h3>
    <div class="card-body">
        <a href="<%= ctx %>/tender?action=form" class="btn">发布新的招标</a>
        <a href="<%= ctx %>/tender?action=list" class="btn ghost">管理我的招标</a>
        <a href="<%= ctx %>/tender?action=list&scope=all" class="btn ghost">浏览全站招标</a>
    </div>
</div>

<div class="card">
    <h3>我最近的招标项目</h3>
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr><th>项目编号</th><th>药品名称</th><th>招标总量</th><th>截止日期</th><th>投标数</th><th>状态</th><th>操作</th></tr>
            </thead>
            <tbody>
            <%
                List<Tender> mine = (List<Tender>) request.getAttribute("myTenders");
                if (mine == null || mine.isEmpty()) {
            %>
            <tr><td colspan="7" class="empty">还没有发布过招标项目，点上方「发布新的招标」开始</td></tr>
            <%
                } else {
                    for (Tender t : mine) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(t.getTenderNo()) %></td>
                <td><a href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>"><%= com.drug.servlet.Web.esc(t.getDrugName()) %></a></td>
                <td class="num-col"><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <td><%= df.format(t.getDeadline()) %></td>
                <td class="num-col"><%= t.getBidCount() %></td>
                <td>
                    <span class="badge <%= t.getStatus() == 0 ? "green" : (t.getStatus() == 1 ? "gray" : "blue") %>">
                        <%= t.getStatusName() %>
                    </span>
                </td>
                <td><a class="btn sm ghost" href="<%= ctx %>/bid?action=review&tenderId=<%= t.getTenderId() %>">查看投标</a></td>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>

<%-- ============================ 投标单位视图 ============================ --%>
<% } else { %>
<div class="stats">
    <div class="stat ok"><div class="num"><%= request.getAttribute("statOpenTenders") %></div><div class="label">正在招标的项目</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statMyBids") %></div><div class="label">我的投标总数</div></div>
    <div class="stat"><div class="num"><%= request.getAttribute("statMyWin") %></div><div class="label">其中已中标</div></div>
    <div class="stat warn"><div class="num"><%= request.getAttribute("statMyPending") %></div><div class="label">等待结果</div></div>
</div>

<div class="card">
    <h3>可参与的招标项目</h3>
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr><th>项目编号</th><th>药品名称</th><th>招标单位</th><th>招标总量</th><th>截止日期</th><th>保证金</th><th>操作</th></tr>
            </thead>
            <tbody>
            <%
                List<Tender> open = (List<Tender>) request.getAttribute("openTenders");
                if (open == null || open.isEmpty()) {
            %>
            <tr><td colspan="7" class="empty">当前没有正在招标的项目</td></tr>
            <%
                } else {
                    for (Tender t : open) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(t.getTenderNo()) %></td>
                <td><a href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>"><%= com.drug.servlet.Web.esc(t.getDrugName()) %></a></td>
                <td><%= com.drug.servlet.Web.esc(t.getPubUnitName()) %></td>
                <td class="num-col"><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <td><%= df.format(t.getDeadline()) %></td>
                <td class="num-col">￥<%= t.getDeposit() %></td>
                <td><a class="btn sm" href="<%= ctx %>/bid?action=add&tenderId=<%= t.getTenderId() %>">参与投标</a></td>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>
<% } %>

<%@ include file="common/footer.jspf" %>
