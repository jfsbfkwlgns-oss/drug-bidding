package com.drug.servlet;

import com.drug.dao.LogDao;
import com.drug.dao.UserDao;
import com.drug.entity.User;
import com.drug.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统管理员：招投标单位信息维护。
 *
 * 动作：
 *   list    单位列表（可按角色筛选、按名称搜索）
 *   toggle  启用 / 禁用账号
 *   reset   重置密码为 123456
 *   logs    查看操作日志
 *
 * 所有动作入口都先做角色判断，不依赖"页面上没显示链接"这种前端约束——
 * 前端隐藏链接挡不住直接敲 URL 的人。
 */
public class UserServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final LogDao logDao = new LogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User me = Web.me(req);
        if (!Web.isAdmin(me)) {
            req.setAttribute("errorTitle", "无权访问");
            req.setAttribute("errorText", "该功能仅对系统管理员开放");
            resp.setStatus(403);
            Web.forward(req, resp, "error.jsp");
            return;
        }

        String action = Web.param(req, "action", "list");
        switch (action) {
            case "toggle":
                toggle(req, resp, me);
                break;
            case "reset":
                reset(req, resp, me);
                break;
            case "logs":
                req.setAttribute("logs", logDao.recent(100));
                Web.forward(req, resp, "log_list.jsp");
                break;
            default:
                list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int role = Web.intParam(req, "role", 0);
        String keyword = Web.param(req, "keyword", "");

        List<User> all = userDao.listByRole(role);
        List<User> result = new ArrayList<>();
        for (User u : all) {
            if (keyword.isEmpty()
                    || (u.getUnitName() != null && u.getUnitName().contains(keyword))
                    || (u.getUsername() != null && u.getUsername().contains(keyword))) {
                result.add(u);
            }
        }

        req.setAttribute("users", result);
        req.setAttribute("role", role);
        req.setAttribute("keyword", keyword);
        req.setAttribute("countBidder", userDao.countByRole(1));
        req.setAttribute("countPublisher", userDao.countByRole(2));
        Web.forward(req, resp, "user_list.jsp");
    }

    private void toggle(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int userId = Web.intParam(req, "userId", 0);
        int st = Web.intParam(req, "st", 1);

        if (userId == me.getUserId()) {
            Web.flash(req, "不能禁用自己的账号", "err");
            Web.redirect(req, resp, "/user?action=list");
            return;
        }
        User target = userDao.findById(userId);
        if (target == null) {
            Web.flash(req, "账号不存在", "err");
            Web.redirect(req, resp, "/user?action=list");
            return;
        }
        if (userDao.updateStatus(userId, st == 1 ? 1 : 0)) {
            logDao.insert(me.getUserId(), st == 1 ? "启用账号" : "禁用账号", target.getUnitName(), Web.ip(req));
            Web.flash(req, st == 1 ? "账号已启用" : "账号已禁用");
        } else {
            Web.flash(req, "操作失败", "err");
        }
        Web.redirect(req, resp, "/user?action=list&role=" + target.getRole());
    }

    private void reset(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int userId = Web.intParam(req, "userId", 0);
        User target = userDao.findById(userId);
        if (target == null) {
            Web.flash(req, "账号不存在", "err");
            Web.redirect(req, resp, "/user?action=list");
            return;
        }
        String salt = PasswordUtil.randomSalt();
        String hash = PasswordUtil.hash(salt, "123456");
        if (userDao.updatePassword(userId, hash, salt)) {
            logDao.insert(me.getUserId(), "重置密码", target.getUnitName(), Web.ip(req));
            Web.flash(req, "已将「" + target.getUnitName() + "」的密码重置为 123456，请提醒对方登录后修改");
        } else {
            Web.flash(req, "重置失败", "err");
        }
        Web.redirect(req, resp, "/user?action=list&role=" + target.getRole());
    }
}
