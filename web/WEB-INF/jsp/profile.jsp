<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">个人资料
    <small>账号 <%= com.drug.servlet.Web.esc(curUser.getUsername()) %> · 注册于
        <%= curUser.getRegTime() == null ? "—" : fmtDate.format(curUser.getRegTime()) %></small>
</h2>

<div class="card">
    <h3>基本信息</h3>
    <div class="card-body">
        <form method="post" action="<%= ctx %>/profile">
            <input type="hidden" name="op" value="info">

            <div class="form-row">
                <label>账号 / 角色</label>
                <div class="field" style="padding-top:7px;">
                    <b><%= com.drug.servlet.Web.esc(curUser.getUsername()) %></b>
                    <span class="badge blue" style="margin-left:8px;"><%= curUser.getRoleName() %></span>
                    <div class="hint">账号与角色不可自行修改</div>
                </div>
            </div>

            <div class="form-row">
                <label for="unitName">单位名称<span class="req">*</span></label>
                <div class="field">
                    <input type="text" id="unitName" name="unitName" maxlength="100"
                           value="<%= com.drug.servlet.Web.esc(curUser.getUnitName()) %>" required>
                </div>
            </div>

            <div class="form-row">
                <label for="legalPerson">法人姓名</label>
                <div class="field">
                    <input type="text" id="legalPerson" name="legalPerson" maxlength="30"
                           value="<%= com.drug.servlet.Web.esc(curUser.getLegalPerson()) %>">
                </div>
            </div>

            <div class="form-row">
                <label for="phone">联系电话</label>
                <div class="field">
                    <input type="text" id="phone" name="phone" maxlength="20"
                           value="<%= com.drug.servlet.Web.esc(curUser.getPhone()) %>">
                </div>
            </div>

            <div class="form-row">
                <label for="email">电子邮箱</label>
                <div class="field">
                    <input type="text" id="email" name="email" maxlength="80"
                           value="<%= com.drug.servlet.Web.esc(curUser.getEmail()) %>">
                </div>
            </div>

            <div class="form-row">
                <label for="address">单位地址</label>
                <div class="field">
                    <input type="text" id="address" name="address" maxlength="200"
                           value="<%= com.drug.servlet.Web.esc(curUser.getAddress()) %>">
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn">保存资料</button>
            </div>
        </form>
    </div>
</div>

<div class="card">
    <h3>修改密码</h3>
    <div class="card-body">
        <form method="post" action="<%= ctx %>/profile" autocomplete="off">
            <input type="hidden" name="op" value="pwd">

            <div class="form-row">
                <label for="oldPassword">原密码<span class="req">*</span></label>
                <div class="field">
                    <input type="password" id="oldPassword" name="oldPassword" maxlength="32" required>
                </div>
            </div>

            <div class="form-row">
                <label for="newPassword">新密码<span class="req">*</span></label>
                <div class="field">
                    <input type="password" id="newPassword" name="newPassword" maxlength="32" required>
                    <div class="hint">不少于 6 位，修改成功后需要重新登录</div>
                </div>
            </div>

            <div class="form-row">
                <label for="newPassword2">确认新密码<span class="req">*</span></label>
                <div class="field">
                    <input type="password" id="newPassword2" name="newPassword2" maxlength="32" required>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn warn">修改密码</button>
            </div>
        </form>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
