package com.drug.servlet;

import com.drug.dao.UserDao;
import com.drug.entity.User;
import com.drug.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 个人资料与密码修改。
 *
 * GET  /profile           查看/编辑资料
 * POST /profile op=info   保存资料
 * POST /profile op=pwd    修改密码
 *
 * 改密码必须校验原密码：只凭 session 就允许改密码，
 * 意味着别人借用了你未锁屏的电脑就能改掉你的密码。
 */
public class ProfileServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("loginUser", Web.me(req));
        Web.forward(req, resp, "profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User me = Web.me(req);
        String op = Web.param(req, "op", "info");

        if ("pwd".equals(op)) {
            changePassword(req, resp, me);
        } else {
            updateInfo(req, resp, me);
        }
    }

    private void updateInfo(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        String unitName = Web.param(req, "unitName");
        String legalPerson = Web.param(req, "legalPerson");
        String phone = Web.param(req, "phone");
        String email = Web.param(req, "email");
        String address = Web.param(req, "address");

        if (unitName.isEmpty()) {
            Web.flash(req, "单位名称不能为空", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }
        if (!phone.isEmpty() && !phone.matches("^[0-9\\-]{7,20}$")) {
            Web.flash(req, "联系电话格式不正确", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$")) {
            Web.flash(req, "电子邮箱格式不正确", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }

        me.setUnitName(unitName);
        me.setLegalPerson(legalPerson.isEmpty() ? null : legalPerson);
        me.setPhone(phone.isEmpty() ? null : phone);
        me.setEmail(email.isEmpty() ? null : email);
        me.setAddress(address.isEmpty() ? null : address);

        if (userDao.update(me)) {
            // 同步刷新 session 里的对象，否则页面头部还是旧单位名
            req.getSession().setAttribute("loginUser", userDao.findById(me.getUserId()));
            Web.flash(req, "资料已保存");
        } else {
            Web.flash(req, "保存失败，请稍后重试", "err");
        }
        Web.redirect(req, resp, "/profile");
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        String oldPwd = Web.param(req, "oldPassword");
        String newPwd = Web.param(req, "newPassword");
        String newPwd2 = Web.param(req, "newPassword2");

        if (!PasswordUtil.verify(me.getSalt(), oldPwd, me.getPassword())) {
            Web.flash(req, "原密码不正确", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }
        if (newPwd.length() < 6) {
            Web.flash(req, "新密码长度不得少于 6 位", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }
        if (!newPwd.equals(newPwd2)) {
            Web.flash(req, "两次输入的新密码不一致", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }
        if (newPwd.equals(oldPwd)) {
            Web.flash(req, "新密码不能与原密码相同", "err");
            Web.redirect(req, resp, "/profile");
            return;
        }

        String salt = PasswordUtil.randomSalt();
        String hash = PasswordUtil.hash(salt, newPwd);
        if (userDao.updatePassword(me.getUserId(), hash, salt)) {
            // 改完密码强制重新登录，避免旧会话继续享有权限
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            HttpSession fresh = req.getSession(true);
            fresh.setAttribute("flashMsg", "密码修改成功，请用新密码重新登录");
            fresh.setAttribute("flashType", "ok");
            resp.sendRedirect(req.getContextPath() + "/login");
        } else {
            Web.flash(req, "密码修改失败", "err");
            Web.redirect(req, resp, "/profile");
        }
    }
}
