<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map" %>
<%@ page import="com.drug.entity.Message, com.drug.entity.Tender" %>
<%@ include file="common/header.jspf" %>
<%
    List<Message> mains = (List<Message>) request.getAttribute("mains");
    Map<Integer, List<Message>> replies = (Map<Integer, List<Message>>) request.getAttribute("replies");
    Tender tender = (Tender) request.getAttribute("tender");
    Integer tenderId = (Integer) request.getAttribute("tenderId");
    List<Tender> recentTenders = (List<Tender>) request.getAttribute("recentTenders");
    int tid = tenderId == null ? 0 : tenderId;
%>

<h2 class="page-title">留言板
    <% if (tender != null) { %>
        <small>仅显示项目 <%= com.drug.servlet.Web.esc(tender.getTenderNo()) %> 的留言</small>
    <% } else { %>
        <small>共 <%= mains == null ? 0 : mains.size() %> 个主帖</small>
    <% } %>
</h2>

<div class="card">
    <form class="toolbar" method="get" action="<%= ctx %>/message">
        <label style="color:#5c6f7b;">按项目筛选：</label>
        <select name="tenderId" onchange="this.form.submit();">
            <option value="0">全部留言</option>
            <%
                if (recentTenders != null) {
                    for (Tender tt : recentTenders) {
            %>
            <option value="<%= tt.getTenderId() %>" <%= tid == tt.getTenderId() ? "selected" : "" %>>
                <%= com.drug.servlet.Web.esc(tt.getTenderNo()) %> - <%= com.drug.servlet.Web.esc(tt.getDrugName()) %>
            </option>
            <%
                    }
                }
            %>
        </select>
    </form>

    <div class="card-body tight">
        <%
            if (mains == null || mains.isEmpty()) {
        %>
        <div class="empty">还没有留言，欢迎在下方发起第一个话题</div>
        <%
            } else {
                for (Message m : mains) {
                    List<Message> rs = replies == null ? null : replies.get(m.getMsgId());
        %>
        <div class="msg-item">
            <div class="msg-head">
                <span class="title"><%= com.drug.servlet.Web.esc(m.getTitle()) %></span>
                <span class="msg-meta">
                    <%= com.drug.servlet.Web.esc(m.getUnitName()) %>（<%= m.getRoleName() %>）
                    · <%= fmtTime.format(m.getMsgTime()) %>
                    <% if (m.getTenderId() != null) { %>· 关联项目 #<%= m.getTenderId() %><% } %>
                </span>
            </div>
            <div class="msg-body"><%= com.drug.servlet.Web.esc(m.getContent()) %></div>
            <div class="actions">
                <a class="btn sm ghost" href="#reply-<%= m.getMsgId() %>"
                   onclick="document.getElementById('reply-box-<%= m.getMsgId() %>').style.display='block';return false;">回复</a>
                <% if (m.getUserId() == curUser.getUserId() || curUser.getRole() == 9) { %>
                    <a class="btn sm danger" href="<%= ctx %>/message?action=delete&msgId=<%= m.getMsgId() %>"
                       onclick="return confirm('确定删除该留言及其全部回复？');">删除</a>
                <% } %>
                <% if (curUser.getRole() == 9) { %>
                    <a class="btn sm ghost" href="<%= ctx %>/message?action=block&msgId=<%= m.getMsgId() %>&st=0"
                       onclick="return confirm('确定屏蔽该留言？');">屏蔽</a>
                <% } %>
            </div>

            <% if (rs != null) { for (Message r : rs) { %>
                <div class="msg-reply">
                    <span class="who"><%= com.drug.servlet.Web.esc(r.getUnitName()) %></span>
                    <span class="msg-meta"><%= fmtTime.format(r.getMsgTime()) %></span>
                    <div class="msg-body" style="margin:4px 0 0;"><%= com.drug.servlet.Web.esc(r.getContent()) %></div>
                </div>
            <% } } %>

            <div id="reply-box-<%= m.getMsgId() %>" style="display:none;margin-top:10px;">
                <form method="post" action="<%= ctx %>/message">
                    <input type="hidden" name="action" value="reply">
                    <input type="hidden" name="parentId" value="<%= m.getMsgId() %>">
                    <textarea name="content" maxlength="1000" required placeholder="输入回复内容……"
                              style="width:100%;min-height:60px;padding:7px 10px;border:1px solid #cdd8e0;border-radius:4px;"></textarea>
                    <div style="margin-top:6px;">
                        <button type="submit" class="btn sm">提交回复</button>
                    </div>
                </form>
            </div>
        </div>
        <%
                }
            }
        %>
    </div>
</div>

<div class="card" id="reply-0">
    <h3>发布新留言</h3>
    <div class="card-body">
        <form method="post" action="<%= ctx %>/message">
            <input type="hidden" name="action" value="post">
            <div class="form-row">
                <label for="title">留言标题</label>
                <div class="field">
                    <input type="text" id="title" name="title" maxlength="100" placeholder="可留空，系统显示为「无标题」">
                </div>
            </div>
            <div class="form-row">
                <label for="tenderId">关联项目</label>
                <div class="field">
                    <select id="tenderId" name="tenderId">
                        <option value="0">不关联具体项目</option>
                        <%
                            if (recentTenders != null) {
                                for (Tender tt : recentTenders) {
                        %>
                        <option value="<%= tt.getTenderId() %>" <%= tid == tt.getTenderId() ? "selected" : "" %>>
                            <%= com.drug.servlet.Web.esc(tt.getTenderNo()) %> - <%= com.drug.servlet.Web.esc(tt.getDrugName()) %>
                        </option>
                        <%
                                }
                            }
                        %>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <label for="content">留言内容<span class="req">*</span></label>
                <div class="field">
                    <textarea id="content" name="content" maxlength="1000" required
                              placeholder="请输入留言内容，最多 1000 字"></textarea>
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn">发布留言</button>
            </div>
        </form>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
