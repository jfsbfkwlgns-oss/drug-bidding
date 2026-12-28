<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.drug.entity.Tender" %>
<%@ include file="common/header.jspf" %>
<%
    Tender t = (Tender) request.getAttribute("tender");
    boolean edit = t != null && t.getTenderId() > 0;
    String error = (String) request.getAttribute("error");
    String act = edit ? "edit" : "new";
%>

<h2 class="page-title"><%= edit ? "修改招标信息" : "发布招标信息" %>
    <small><%= edit ? "项目编号 " + t.getTenderNo() : "填写药品招标需求，发布后投标单位即可查看并投标" %></small>
</h2>

<% if (error != null) { %>
    <div class="alert err"><%= com.drug.servlet.Web.esc(error) %></div>
<% } %>

<div class="card">
    <h3>招标信息表单</h3>
    <div class="card-body">
        <form method="post" action="<%= ctx %>/tender?action=save">
            <input type="hidden" name="tenderId" value="<%= edit ? t.getTenderId() : 0 %>">

            <div class="form-row">
                <label for="tenderNo">招标项目编号<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="tenderNo" name="tenderNo" maxlength="40"
                           value="<%= t == null ? "" : com.drug.servlet.Web.esc(t.getTenderNo()) %>"
                           placeholder="如：ZB2026004（字母、数字、短横线）" required
                           <%= edit ? "readonly style=\"background:#f4f6f9;color:#7b8c98;\"" : "" %>>
                    <% if (edit) { %><div class="hint">项目编号发布后不可修改，作为该项目的唯一标识</div><% } %>
                </div>
            </div>

            <div class="form-row">
                <label for="drugName">药品名称<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="drugName" name="drugName" maxlength="100"
                           value="<%= t == null ? "" : com.drug.servlet.Web.esc(t.getDrugName()) %>"
                           placeholder="如：阿莫西林胶囊" required>
                </div>
            </div>

            <div class="form-row">
                <label for="maker">制药单位</label>
                <div class="field">
                    <input type="text" id="maker" name="maker" maxlength="100"
                           value="<%= t == null ? "" : com.drug.servlet.Web.esc(t.getMaker()) %>"
                           placeholder="如：华北制药">
                </div>
            </div>

            <div class="form-row">
                <label for="packReq">包装要求</label>
                <div class="field">
                    <input type="text" id="packReq" name="packReq" maxlength="200"
                           value="<%= t == null ? "" : com.drug.servlet.Web.esc(t.getPackReq()) %>"
                           placeholder="如：0.25g×24粒/盒，铝塑泡罩">
                </div>
            </div>

            <div class="form-row">
                <label for="totalQty">招标总量<span class="req">*</span></label>
                <div class="field">
                    <input type="number" id="totalQty" name="totalQty" min="1" step="1"
                           value="<%= t == null || t.getTotalQty() == null ? "" : t.getTotalQty() %>"
                           placeholder="最小包装单位数量" required>
                    <div class="hint">以最小包装单位计（盒 / 瓶 / 支）</div>
                </div>
            </div>

            <div class="form-row">
                <label for="deadline">招标截止日期<span class="req">*</span></label>
                <div class="field">
                    <input type="date" id="deadline" name="deadline"
                           value="<%= t == null || t.getDeadline() == null ? "" : new java.text.SimpleDateFormat("yyyy-MM-dd").format(t.getDeadline()) %>"
                           required>
                </div>
            </div>

            <div class="form-row">
                <label for="deposit">投标保证金</label>
                <div class="field">
                    <input type="number" id="deposit" name="deposit" min="0" step="0.01"
                           value="<%= t == null || t.getDeposit() == null ? "0" : t.getDeposit() %>">
                    <div class="hint">单位：元。填 0 表示不要求缴纳保证金</div>
                </div>
            </div>

            <div class="form-row">
                <label for="remark">备注</label>
                <div class="field">
                    <textarea id="remark" name="remark" maxlength="500"
                              placeholder="如资质要求、交货期要求等"><%= t == null ? "" : com.drug.servlet.Web.esc(t.getRemark()) %></textarea>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn"><%= edit ? "保存修改" : "发布招标" %></button>
                <a href="<%= edit ? ctx + "/tender?action=detail&id=" + t.getTenderId() : ctx + "/tender?action=list" %>"
                   class="btn ghost">取消</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
