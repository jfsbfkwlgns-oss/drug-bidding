package com.drug.filter;

import com.drug.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与权限过滤器。
 *
 * 设计取舍：这里只做"是否登录"这一道粗粒度拦截，具体"这个角色能不能删这条数据"
 * 放在 Servlet 里判断。原因：细粒度权限需要业务数据（比如这条招标是不是我发的），
 * 只有 Dao 查出来才知道，过滤器里判断会多查一次库。
 *
 * 白名单用 init-param 配置，改白名单不用改代码。
 */
public class AuthFilter implements Filter {

    /** 无需登录即可访问的路径，多个用逗号分隔。 */
    private String[] excludes = new String[0];

    @Override
    public void init(FilterConfig config) {
        String v = config.getInitParameter("excludes");
        if (v != null && !v.trim().isEmpty()) {
            excludes = v.split("\\s*,\\s*");
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 去掉 contextPath，只比较应用内路径
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isExcluded(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");

        if (user == null) {
            // 未登录：跳登录页，并带上原始目标地址，登录后可回跳
            String target = req.getQueryString() == null ? path : path + "?" + req.getQueryString();
            session = req.getSession(true);
            session.setAttribute("loginMsg", "请先登录后再访问该页面");
            resp.sendRedirect(req.getContextPath() + "/login?from="
                    + java.net.URLEncoder.encode(target, "UTF-8"));
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isExcluded(String path) {
        for (String prefix : excludes) {
            if (prefix.isEmpty()) {
                continue;
            }
            // 以 / 结尾视为目录前缀匹配（如 /css/），否则要求完全相等
            if (prefix.endsWith("/") ? path.startsWith(prefix) : path.equals(prefix)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {
    }
}
