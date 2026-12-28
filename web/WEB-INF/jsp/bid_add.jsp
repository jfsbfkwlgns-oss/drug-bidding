<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.drug.entity.Tender, com.drug.entity.Bid" %>
<%@ include file="common/header.jspf" %>
<%
    Tender t = (Tender) request.getAttribute("tender");
    Bid b = (Bid) request.getAttribute("bid");
    String error = (String) request.getAttribute("error");
    String legalPerson = (String) request.getAttribute("legalPerson");
    String phone = (String) request.getAttribute("phone");
    if (b != null) {
        if (b.getLegalPerson() != null) legalPerson = b.getLegalPerson();
        if (b.getPhone() != null) phone = b.getPhone();
    }
%>

<h2 class="page-title">参与投标
    <small><%= com.drug.servlet.Web.esc(t.getTenderNo()) %> · <%= com.drug.servlet.Web.esc(t.getDrugName()) %></small>
</h2>

<% if (error != null) { %>
    <div class="alert err"><%= com.drug.servlet.Web.esc(error) %></div>
<% } %>

<div class="card">
    <h3>招标要求（请对照填写投标信息）</h3>
    <div class="card-body tight">
        <table class="kv">
            <tr><th>制药单位</th><td><%= com.drug.servlet.Web.esc(t.getMaker()) %></td>
                <th>包装要求</th><td><%= com.drug.servlet.Web.esc(t.getPackReq()) %></td></tr>
            <tr><th>招标总量</th><td><%= t.getTotalQty() == null ? "—" : t.getTotalQty() %></td>
                <th>截止日期</th><td><%= fmtDate.format(t.getDeadline()) %></td></tr>
            <tr><th>投标保证金</th><td colspan="3">￥<%= fmtMoney.format(t.getDeposit()) %>
                <% if (t.getDeposit() != null && t.getDeposit().doubleValue() > 0) { %>
                    <span class="badge orange">需填写缴款日期</span>
                <% } %></td></tr>
        </table>
    </div>
</div>

<div class="card">
    <h3>投标信息表单</h3>
    <div class="card-body">
        <form method="post" action="<%= ctx %>/bid?action=add&tenderId=<%= t.getTenderId() %>">

            <div class="form-row">
                <label for="legalPerson">法人姓名<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="legalPerson" name="legalPerson" maxlength="30"
                           value="<%= com.drug.servlet.Web.esc(legalPerson) %>" required>
                </div>
            </div>

            <div class="form-row">
                <label for="phone">联系电话<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="phone" name="phone" maxlength="20"
                           value="<%= com.drug.servlet.Web.esc(phone) %>" placeholder="如：0791-88882002" required>
                </div>
            </div>

            <div class="form-row">
                <label for="batchNo">产品批号<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="batchNo" name="batchNo" maxlength="50"
                           value="<%= b == null || b.getBatchNo() == null ? "" : com.drug.servlet.Web.esc(b.getBatchNo()) %>"
                           placeholder="如：PH20260901" required>
                </div>
            </div>

            <div class="form-row">
                <label for="produceDate">生产日期</label>
                <div class="field">
                    <input type="date" id="produceDate" name="produceDate"
                           value="<%= b == null || b.getProduceDate() == null ? "" : new java.text.SimpleDateFormat("yyyy-MM-dd").format(b.getProduceDate()) %>">
                </div>
            </div>

            <div class="form-row">
                <label for="validDate">有效期至</label>
                <div class="field">
                    <input type="date" id="validDate" name="validDate"
                           value="<%= b == null || b.getValidDate() == null ? "" : new java.text.SimpleDateFormat("yyyy-MM-dd").format(b.getValidDate()) %>">
                    <div class="hint">有效期必须晚于生产日期</div>
                </div>
            </div>

            <div class="form-row">
                <label for="totalAmount">投标总金额<span class="req">*</span></label>
                <div class="field">
                    <input type="number" id="totalAmount" name="totalAmount" min="0.01" step="0.01"
                           value="<%= b == null || b.getTotalAmount() == null ? "" : b.getTotalAmount() %>"
                           placeholder="单位：元" required>
                </div>
            </div>

            <div class="form-row">
                <label for="depositPayDate">保证金缴款日期<%= t.getDeposit() != null && t.getDeposit().doubleValue() > 0 ? "*" : "" %></label>
                <div class="field">
                    <input type="date" id="depositPayDate" name="depositPayDate"
                           value="<%= b == null || b.getDepositPayDate() == null ? "" : new java.text.SimpleDateFormat("yyyy-MM-dd").format(b.getDepositPayDate()) %>">
                    <div class="hint">本项目保证金 ￥<%= fmtMoney.format(t.getDeposit()) %></div>
                </div>
            </div>

            <div class="form-row">
                <label for="remark">备注</label>
                <div class="field">
                    <textarea id="remark" name="remark" maxlength="500"
                              placeholder="如交货周期、付款方式等"><%= b == null || b.getRemark() == null ? "" : com.drug.servlet.Web.esc(b.getRemark()) %></textarea>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn"
                        onclick="return confirm('投标一经提交不可修改，确定提交？');">提交投标</button>
                <a href="<%= ctx %>/tender?action=detail&id=<%= t.getTenderId() %>" class="btn ghost">返回详情</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
