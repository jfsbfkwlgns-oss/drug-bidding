<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.drug.entity.Tender, com.drug.entity.Bid, com.drug.entity.Message" %>
<%@ include file="common/header.jspf" %>
<%
    Tender t = (Tender) request.getAttribute("tender");
    List<Bid> bids = (List<Bid>) request.getAttribute("bids");
    Bid myBid = (Bid) request.getAttribute("myBid");
    List<Message> msgs = (List<Message>) request.getAttribute("messages");
    Boolean isOwnerAttr = (Boolean) request.getAttribute("isOwner");
    boolean isOwner = isOwnerAttr != null && isOwnerAttr;
    boolean isBidder = curUser.getRole() == 1;
    boolean expired = t.getDeadline() != null && t.getDeadline().before(new java.util.Date());
    boolean canBid = isBidder && t.getStatus() == 0 && !expired && myBid == null;
%>

<h2 class="page-title">招标详情
    <small><%= com.drug.servlet.Web.esc(t.getTenderNo()) %></small>
</h2>

<div class="card">
    <h3>基本信息</h3>
    <div class="card-body tight">
        <table class="kv">
            <tr>
                <th>招标项目编号</th><td><%= com.drug.servlet.Web.esc(t.getTenderNo()) %></td>
                <th>项目状态</th>
                <td><span class="badge <%= t.getStatus() == 0 ? "green" : (t.getStatus() == 1 ? "gray" : "blue") %>"><%= t.getStatusName() %></span></td>
            </tr>
            <tr>
                <th>药品名称</th><td><%= com.drug.servlet.Web.esc(t.getDrugName()) %></td>
                <th>制药单位</th><td><%= com.drug.servlet.Web.esc(t.getMaker()) %></td>
            </tr>
            <tr>
                <th>包装要求</th><td colspan="3"><%= com.drug.servlet.Web.esc(t.getPackReq()) %></td>
            </tr>
            <tr>
                <th>招标总量</th><td><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <th>投标保证金</th><td>￥<%= fmtMoney.format(t.getDeposit()) %></td>
            </tr>
            <tr>
                <th>招标截止日期</th>
                <td><%= fmtDate.format(t.getDeadline()) %>
                    <% if (expired) { %><span class="badge red">已过期</span><% } %></td>
                <th>发布时间</th><td><%= t.getPubTime() == null ? "—" : fmtTime.format(t.getPubTime()) %></td>
            </tr>
            <tr>
                <th>招标单位</th><td><%= com.drug.servlet.Web.esc(t.getPubUnitName()) %></td>
                <th>已收到投标</th><td><%= t.getBidCount() %> 份</td>
            </tr>
            <tr>
                <th>备注</th><td colspan="3"><%= com.drug.servlet.Web.esc(t.getRemark()) %></td>
            </tr>
        </table>
    </div>
    <div class="card-body" style="border-top:1px solid #eef2f5;">
        <% if (canBid) { %>
            <a href="<%= ctx %>/bid?action=add&tenderId=<%= t.getTenderId() %>" class="btn">我要投标</a>
        <% } else if (isBidder && myBid != null) { %>
            <span class="badge blue">您已投标，结果：<%= myBid.getStatusName() %></span>
        <% } else if (isBidder && t.getStatus() == 0 && expired) { %>
            <span class="badge red">已过截止日期，无法投标</span>
        <% } %>
        <% if (isOwner) { %>
            <a href="<%= ctx %>/bid?action=review&tenderId=<%= t.getTenderId() %>" class="btn warn">查看投标并评标</a>
            <a href="<%= ctx %>/tender?action=form&id=<%= t.getTenderId() %>" class="btn ghost">修改信息</a>
            <% if (t.getStatus() == 0) { %>
                <a href="<%= ctx %>/tender?action=status&id=<%= t.getTenderId() %>&st=1" class="btn ghost"
                   onclick="return confirm('确定将该项目置为「已截止」？截止后投标单位不能再投标。');">设为已截止</a>
            <% } %>
            <% if (t.getStatus() != 2) { %>
                <a href="<%= ctx %>/tender?action=status&id=<%= t.getTenderId() %>&st=2" class="btn ghost"
                   onclick="return confirm('确定将该项目置为「已开标」？');">设为已开标</a>
            <% } %>
            <% if (t.getBidCount() == 0) { %>
                <a href="<%= ctx %>/tender?action=delete&id=<%= t.getTenderId() %>" class="btn danger"
                   onclick="return confirm('确定删除该招标项目？删除后不可恢复。');">删除</a>
            <% } %>
        <% } %>
        <a href="<%= ctx %>/tender?action=list" class="btn ghost">返回列表</a>
    </div>
</div>

<% if (bids != null) { %>
<div class="card">
    <h3>投标情况（共 <%= bids.size() %> 份）</h3>
    <div class="card-body tight">
        <table class="grid">
            <thead>
            <tr><th>投标单位</th><th>投标日期</th><th>产品批号</th><th>有效期至</th><th class="num-col">投标总金额</th><th>结果</th></tr>
            </thead>
            <tbody>
            <%
                if (bids.isEmpty()) {
            %>
            <tr><td colspan="6" class="empty">暂时还没有单位投标</td></tr>
            <%
                } else {
                    for (Bid b : bids) {
            %>
            <tr>
                <td><%= com.drug.servlet.Web.esc(b.getUnitName()) %></td>
                <td><%= fmtDate.format(b.getBidDate()) %></td>
                <td><%= com.drug.servlet.Web.esc(b.getBatchNo()) %></td>
                <td><%= b.getValidDate() == null ? "—" : fmtDate.format(b.getValidDate()) %></td>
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
<% } %>

<div class="card">
    <h3>项目留言（<%= msgs == null ? 0 : msgs.size() %> 条）</h3>
    <div class="card-body tight">
        <%
            if (msgs == null || msgs.isEmpty()) {
        %>
        <div class="empty">该项目暂无留言</div>
        <%
            } else {
                for (Message m : msgs) {
        %>
        <div class="msg-item">
            <div class="msg-head">
                <span class="title"><%= com.drug.servlet.Web.esc(m.getTitle()) %></span>
                <span class="msg-meta"><%= com.drug.servlet.Web.esc(m.getUnitName()) %>（<%= m.getRoleName() %>）
                    · <%= fmtTime.format(m.getMsgTime()) %></span>
            </div>
            <div class="msg-body"><%= com.drug.servlet.Web.esc(m.getContent()) %></div>
        </div>
        <%
                }
            }
        %>
        <div style="padding:14px 18px;background:#fafcfd;">
            <form method="post" action="<%= ctx %>/message">
                <input type="hidden" name="action" value="post">
                <input type="hidden" name="tenderId" value="<%= t.getTenderId() %>">
                <input type="text" name="title" maxlength="100" placeholder="留言标题（可留空）"
                       style="width:100%;padding:7px 10px;border:1px solid #cdd8e0;border-radius:4px;margin-bottom:8px;">
                <textarea name="content" maxlength="1000" required placeholder="就该项目向招标单位提问……"
                          style="width:100%;min-height:70px;padding:7px 10px;border:1px solid #cdd8e0;border-radius:4px;"></textarea>
                <div style="margin-top:8px;">
                    <button type="submit" class="btn sm">发布留言</button>
                    <a href="<%= ctx %>/message?tenderId=<%= t.getTenderId() %>" class="btn sm ghost">查看全部留言</a>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
