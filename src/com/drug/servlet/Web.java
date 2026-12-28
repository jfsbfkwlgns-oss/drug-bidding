package com.drug.servlet;

import com.drug.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Web 层公共小工具。
 *
 * 目的只有一个：把"取参数 / 取当前用户 / 提示消息"这三件每个 Servlet 都要做的事
 * 收敛到一处，避免十个 Servlet 里出现十遍同样的判空代码。
 */
public final class Web {

    private Web() {
    }

    /** 取字符串参数，去首尾空格；参数不存在时返回 def。 */
    public static String param(HttpServletRequest req, String name, String def) {
        String v = req.getParameter(name);
        if (v == null) {
            return def;
        }
        v = v.trim();
        return v.isEmpty() ? def : v;
    }

    /** 取字符串参数，不做默认值替换，可能返回空串。 */
    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    /** 取整型参数，解析失败时返回 def，绝不抛 NumberFormatException 出去。 */
    public static int intParam(HttpServletRequest req, String name, int def) {
        String v = req.getParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return def;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** 当前登录用户，未登录返回 null。 */
    public static User me(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    /** 角色判断，集中在这里以后加角色只改一处。 */
    public static boolean isBidder(User u) { return u != null && u.getRole() == 1; }
    public static boolean isPublisher(User u) { return u != null && u.getRole() == 2; }
    public static boolean isAdmin(User u) { return u != null && u.getRole() == 9; }

    /**
     * 一次性提示消息：写进 session，跳转后由页面头部读取并清除。
     * 这样刷新页面不会重复弹提示（读一次就删）。
     */
    public static void flash(HttpServletRequest req, String msg) {
        flash(req, msg, "ok");
    }

    public static void flash(HttpServletRequest req, String msg, String type) {
        HttpSession session = req.getSession();
        session.setAttribute("flashMsg", msg);
        session.setAttribute("flashType", type);
    }

    /** 跳转到应用内某个路径（自动补 contextPath）。 */
    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** 转发到 /WEB-INF/jsp/ 下的页面。JSP 放在 WEB-INF 下，浏览器无法直接访问。 */
    public static void forward(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws javax.servlet.ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(req, resp);
    }

    /** 取客户端真实 IP：经过 Nginx 反代时 getRemoteAddr 拿到的是代理地址。 */
    public static String ip(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            int idx = xff.indexOf(',');
            return idx > 0 ? xff.substring(0, idx).trim() : xff.trim();
        }
        return req.getRemoteAddr();
    }

    /** 把用户输入回填到页面，避免表单校验失败后用户重填一遍。 */
    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
