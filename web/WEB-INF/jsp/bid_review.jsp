<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.Tender, com.drug.entity.Bid" %>
<%@ include file="common/header.jspf" %>
<%
    Tender t = (Tender) request.getAttribute("tender");
    List<Bid> bids = (List<Bid>) request.getAttribute("bids");
    Boolean ownerAttr = (Boolean) request.getAttribute("isOwner");
    boolean isOwner = ownerAttr != null && ownerAttr;
%>

<h2 class="page-title">投标情况与评标
    <small><%= com.drug.servlet.Web.esc(t.getTenderNo()) %> · <%= com.drug.servlet.Web.esc(t.getDrugName()) %></small>
</h2>

<div class="card">
    <h3>项目概况</h3>
    <div class="card-body tight">
        <table class="kv">
            <tr><th>招标总量</th><td><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <th>截止日期</th><td><%= fmtDate.format(t.getDeadline()) %></td></tr>
            <tr><th>投标保证金</th><td>￥<%= fmtMoney.format(t.getDeposit()) %></td>
                <th>项目状态</th>
                <td><span class="badge <%= t.getStatus() == 0 ? "green" : (t.getStatus() == 1 ? "gray" : "blue") %>"><%= t.getStatusName() %></span></td></tr>
        </table>
    </div>
</div>

<div class="card">
    <h3>收到的投标（共 <%= bids == null ? 0 : bids.size() %> 份）</h3>
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr>
                <th>投标单位</th><th>法人</th><th>联系电话</th><th>投标日期</th>
                <th>产品批号</th><th>生产日期</th><th>有效期至</th>
                <th class="num-col">投标总金额</th><th>保证金缴款</th><th>结果</th>
                <% if (isOwner) { %><th>评标操作</th><% } %>
            </tr>
            </thead>
            <tbody>
            <%
                if (bids == null || bids.isEmpty()) {
            %>
            <tr><td colspan="<%= isOwner ? 11 : 10 %>" class="empty">暂时还没有单位投标</td></tr>
            <%
                } else {
                    for (Bid b : bids) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(b.getUnitName()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getLegalPerson()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getPhone()) %></td>
                <td><%= fmtDate.format(b.getBidDate()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getBatchNo()) %></td>
                <td><%= b.getProduceDate() == null ? "—" : fmtDate.format(b.getProduceDate()) %></td>
                <td><%= b.getValidDate() == null ? "—" : fmtDate.format(b.getValidDate()) %></td>
                <td class="num-col">￥<%= fmtMoney.format(b.getTotalAmount()) %></td>
                <td><%= b.getDepositPayDate() == null ? "—" : fmtDate.format(b.getDepositPayDate()) %></td>
                <td>
                    <span class="badge <%= b.getStatus() == 1 ? "green" : (b.getStatus() == 2 ? "gray" : "orange") %>">
                        <%= b.getStatusName() %>
                    </span>
                </td>
                <% if (isOwner) { %>
                <td>
                    <div class="actions">
                        <% if (b.getStatus() != 1) { %>
                        <a class="btn sm" href="<%= ctx %>/bid?action=award&bidId=<%= b.getBidId() %>&st=1"
                           onclick="return confirm('确定由「<%= com.drug.servlet.Web.esc(b.getUnitName()) %>」中标？同项目其他投标将自动置为未中标。');">定为中标</a>
                        <% } %>
                        <% if (b.getStatus() != 2) { %>
                        <a class="btn sm ghost" href="<%= ctx %>/bid?action=award&bidId=<%= b.getBidId() %>&st=2"
                           onclick="return confirm('确定将「<%= com.drug.servlet.Web.esc(b.getUnitName()) %>」置为未中标？');">未中标</a>
                        <% } %>
                    </div>
                </td>
                <% } %>
            </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-body">
        <a href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>" class="btn ghost">返回项目详情</a>
        <a href="<%= ctx %>/tender?action=list" class="btn ghost">返回招标列表</a>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
