<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.Bid" %>
<%@ include file="common/header.jspf" %>
<%
    List<Bid> bids = (List<Bid>) request.getAttribute("bids");
%>

<h2 class="page-title">我的投标
    <small>共 <%= bids == null ? 0 : bids.size() %> 条记录</small>
</h2>

<div class="card">
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr>
                <th>招标项目编号</th><th>药品名称</th><th>招标单位</th>
                <th>投标日期</th><th>产品批号</th><th class="num-col">投标总金额</th><th>结果</th>
            </tr>
            </thead>
            <tbody>
            <%
                if (bids == null || bids.isEmpty()) {
            %>
            <tr><td colspan="7" class="empty">
                还没有投标记录，去<a href="<%= ctx %>/tender?action=list">招标信息</a>看看有哪些项目可以参与
            </td></tr>
            <%
                } else {
                    for (Bid b : bids) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(b.getTenderNo()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getDrugName()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getUnitName()) %></td>
                <td><%= fmtDate.format(b.getBidDate()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getBatchNo()) %></td>
                <td class="num-col">￥<%= fmtMoney.format(b.getTotalAmount()) %></td>
                <td>
                    <span class="badge <%= b.getStatus() == 1 ? "green" : (b.getStatus() == 2 ? "gray" : "orange") %>">
                        <%= b.getStatusName() %>
                    </span>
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
    提示：评标结果由招标单位确定，「待审」表示尚未评标；「未中标」不影响您参与其他项目的投标。
</div>

<%@ include file="common/footer.jspf" %>
