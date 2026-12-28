package com.drug.servlet;

import com.drug.dao.LogDao;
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
 * 登录控制器。
 *
 * GET  /login  显示登录页（已登录则直接回首页）
 * POST /login  校验账号密码
 *
 * 安全处理要点：
 * 1. 账号不存在与密码错误返回同一句提示，避免被用来枚举有效账号；
 * 2. 登录成功必须换一个新 session（防会话固定攻击）；
 * 3. 失败次数不在此处锁定，避免误伤，禁用账号由管理员在后台操作。
 */
public class LoginServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final LogDao logDao = new LogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (Web.me(req) != null) {
            Web.redirect(req, resp, "/index");
            return;
        }
        Web.forward(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = Web.param(req, "username");
        String password = Web.param(req, "password");
        String from = Web.param(req, "from", "");

        req.setAttribute("username", username);

        if (username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "账号和密码都不能为空");
            Web.forward(req, resp, "login.jsp");
            return;
        }

        User user = userDao.findByUsername(username);

        // 故意不区分"用户不存在"和"密码错误"
        if (user == null || !PasswordUtil.verify(user.getSalt(), password, user.getPassword())) {
            logDao.insert(user == null ? null : user.getUserId(), "登录失败", "账号：" + username, Web.ip(req));
            req.setAttribute("error", "账号或密码错误");
            Web.forward(req, resp, "login.jsp");
            return;
        }

        if (user.getStatus() != 1) {
            req.setAttribute("error", "该账号已被禁用，请联系系统管理员");
            Web.forward(req, resp, "login.jsp");
            return;
        }

        // 防会话固定：销毁旧 session 再建新的
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("loginUser", user);
        session.setMaxInactiveInterval(30 * 60); // 30 分钟无操作自动退出

        logDao.insert(user.getUserId(), "登录", user.getUnitName(), Web.ip(req));

        // 登录前想去的页面，登录后送回去；没有则回首页
        if (!from.isEmpty() && from.startsWith("/") && !from.startsWith("//")) {
            resp.sendRedirect(req.getContextPath() + from);
        } else {
            Web.redirect(req, resp, "/index");
        }
    }
}
