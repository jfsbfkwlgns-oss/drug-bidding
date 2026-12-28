<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.Tender" %>
<%@ include file="common/header.jspf" %>
<%
    List<Tender> tenders = (List<Tender>) request.getAttribute("tenders");
    List<Integer> biddedIds = (List<Integer>) request.getAttribute("biddedIds");
    String keyword = (String) request.getAttribute("keyword");
    int status = (Integer) request.getAttribute("status");
    String scope = (String) request.getAttribute("scope");
    boolean isPublisher = curUser != null && curUser.getRole() == 2;
    boolean isBidder = curUser != null && curUser.getRole() == 1;
%>

<h2 class="page-title">招标信息
    <% if (isPublisher) { %>
        <small><%= "all".equals(scope) ? "当前显示全站所有项目" : "当前显示我发布的项目" %></small>
    <% } else { %>
        <small>共 <%= tenders == null ? 0 : tenders.size() %> 条记录</small>
    <% } %>
</h2>

<div class="card">
    <form class="toolbar" method="get" action="<%= ctx %>/tender">
        <input type="hidden" name="action" value="list">
        <input type="text" name="keyword" value="<%= com.drug.servlet.Web.esc(keyword) %>"
               placeholder="按药品名称或项目编号搜索" style="width:230px;">
        <select name="status">
            <option value="-1" <%= status == -1 ? "selected" : "" %>>全部状态</option>
            <option value="0"  <%= status == 0 ? "selected" : "" %>>招标中</option>
            <option value="1"  <%= status == 1 ? "selected" : "" %>>已截止</option>
            <option value="2"  <%= status == 2 ? "selected" : "" %>>已开标</option>
        </select>
        <% if (isPublisher) { %>
        <select name="scope">
            <option value="mine" <%= !"all".equals(scope) ? "selected" : "" %>>只看我发布的</option>
            <option value="all"  <%= "all".equals(scope) ? "selected" : "" %>>全站所有项目</option>
        </select>
        <% } %>
        <button type="submit" class="btn sm">查询</button>
        <a href="<%= ctx %>/tender?action=list" class="btn sm ghost">重置</a>
        <span style="flex:1"></span>
        <% if (isPublisher) { %>
            <a href="<%= ctx %>/tender?action=form" class="btn">＋ 发布招标</a>
        <% } %>
    </form>

    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr>
                <th>项目编号</th>
                <th>药品名称</th>
                <th>制药单位</th>
                <th>招标单位</th>
                <th>招标总量</th>
                <th>截止日期</th>
                <th>保证金</th>
                <th>投标数</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <%
                if (tenders == null || tenders.isEmpty()) {
            %>
            <tr><td colspan="10" class="empty">没有符合条件的招标项目</td></tr>
            <%
                } else {
                    for (Tender t : tenders) {
                        boolean bidded = biddedIds != null && biddedIds.contains(t.getTenderId());
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(t.getTenderNo()) %></td>
                <td><a href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>"><%= com.drug.servlet.Web.esc(t.getDrugName()) %></a></td>
                <td><%= com.drug.servlet.Web.esc(t.getMaker()) %></td>
                <td><%= com.drug.servlet.Web.esc(t.getPubUnitName()) %></td>
                <td class="num-col"><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <td><%= fmtDate.format(t.getDeadline()) %></td>
                <td class="num-col">￥<%= fmtMoney.format(t.getDeposit()) %></td>
                <td class="num-col"><%= t.getBidCount() %></td>
                <td>
                    <span class="badge <%= t.getStatus() == 0 ? "green" : (t.getStatus() == 1 ? "gray" : "blue") %>">
                        <%= t.getStatusName() %>
                    </span>
                </td>
                <td>
                    <div class="actions">
                        <a class="btn sm ghost" href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>">详情</a>
                        <% if (isBidder) { %>
                            <% if (bidded) { %>
                                <span class="badge blue">已投标</span>
                            <% } else if (t.getStatus() == 0) { %>
                                <a class="btn sm" href="<%= ctx %>/bid?action=add&tenderId=<%= t.getTenderId() %>">投标</a>
                            <% } %>
                        <% } %>
                        <% if (isPublisher && t.getPubUserId() == curUser.getUserId()) { %>
                            <a class="btn sm ghost" href="<%= ctx %>/tender?action=form&id=<%= t.getTenderId() %>">修改</a>
                            <a class="btn sm ghost" href="<%= ctx %>/bid?action=review&tenderId=<%= t.getTenderId() %>">投标情况</a>
                        <% } %>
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

<%@ include file="common/footer.jspf" %>
