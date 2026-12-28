package com.drug.servlet;

import com.drug.dao.UserDao;
import com.drug.entity.User;
import com.drug.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 注册控制器：投标单位、招标单位自助注册。
 *
 * 不提供管理员注册入口：管理员账号只能由已有管理员在后台创建，
 * 否则任何访客都能注册出管理员，属于越权漏洞。
 */
public class RegisterServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Web.forward(req, resp, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = Web.param(req, "username");
        String password = Web.param(req, "password");
        String password2 = Web.param(req, "password2");
        String unitName = Web.param(req, "unitName");
        String legalPerson = Web.param(req, "legalPerson");
        String phone = Web.param(req, "phone");
        String email = Web.param(req, "email");
        String address = Web.param(req, "address");
        int role = Web.intParam(req, "role", 1);

        // 回填，避免用户重填
        req.setAttribute("username", username);
        req.setAttribute("unitName", unitName);
        req.setAttribute("legalPerson", legalPerson);
        req.setAttribute("phone", phone);
        req.setAttribute("email", email);
        req.setAttribute("address", address);
        req.setAttribute("role", role);

        String error = validate(username, password, password2, unitName, phone, role);
        if (error != null) {
            req.setAttribute("error", error);
            Web.forward(req, resp, "register.jsp");
            return;
        }

        if (userDao.findByUsername(username) != null) {
            req.setAttribute("error", "账号「" + username + "」已存在，请换一个");
            Web.forward(req, resp, "register.jsp");
            return;
        }

        User u = new User();
        u.setUsername(username);
        String salt = PasswordUtil.randomSalt();
        u.setSalt(salt);
        u.setPassword(PasswordUtil.hash(salt, password));
        u.setRole(role);
        u.setUnitName(unitName);
        u.setLegalPerson(legalPerson.isEmpty() ? null : legalPerson);
        u.setPhone(phone);
        u.setEmail(email.isEmpty() ? null : email);
        u.setAddress(address.isEmpty() ? null : address);
        u.setStatus(1);

        int id = userDao.insert(u);
        if (id <= 0) {
            req.setAttribute("error", "注册失败，请稍后重试");
            Web.forward(req, resp, "register.jsp");
            return;
        }

        Web.flash(req, "注册成功，请使用账号「" + username + "」登录");
        Web.redirect(req, resp, "/login");
    }

    /** 返回 null 表示校验通过，否则返回第一条错误提示。 */
    private String validate(String username, String password, String password2,
                            String unitName, String phone, int role) {
        if (username.length() < 3 || username.length() > 20) {
            return "登录账号长度需为 3~20 个字符";
        }
        if (!username.matches("^[A-Za-z0-9_]+$")) {
            return "登录账号只能包含字母、数字和下划线";
        }
        if (password.length() < 6) {
            return "密码长度不得少于 6 位";
        }
        if (!password.equals(password2)) {
            return "两次输入的密码不一致";
        }
        if (unitName.isEmpty()) {
            return "单位名称不能为空";
        }
        if (unitName.length() > 100) {
            return "单位名称不能超过 100 个字符";
        }
        if (!phone.isEmpty() && !phone.matches("^[0-9\\-]{7,20}$")) {
            return "联系电话格式不正确，只能包含数字和短横线";
        }
        if (role != 1 && role != 2) {
            return "注册类型只能是投标单位或招标单位";
        }
        return null;
    }
}
