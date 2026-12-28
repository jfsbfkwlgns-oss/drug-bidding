package com.drug.servlet;

import com.drug.dao.LogDao;
import com.drug.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 退出登录：销毁整个 session，而不是只 removeAttribute。
 * 只删属性的话 sessionId 仍然有效，攻击者拿到旧 id 仍可能复用，属于会话残留问题。
 */
public class LogoutServlet extends HttpServlet {

    private final LogDao logDao = new LogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            User u = (User) session.getAttribute("loginUser");
            if (u != null) {
                logDao.insert(u.getUserId(), "退出登录", u.getUnitName(), Web.ip(req));
            }
            session.invalidate();
        }
        HttpSession fresh = req.getSession(true);
        fresh.setAttribute("flashMsg", "您已安全退出");
        fresh.setAttribute("flashType", "ok");
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
