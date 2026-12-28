package com.drug.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 统一字符编码过滤器。
 *
 * 解决两个中文乱码源头：
 * 1. POST 请求体 —— 由 setCharacterEncoding 解决，必须在读取任何参数之前设置；
 * 2. GET 请求的查询串 —— Tomcat 8 起默认按 UTF-8 解析，无需额外处理；
 *    若部署在 Tomcat 7，需要在 server.xml 的 Connector 上补 URIEncoding="UTF-8"。
 *
 * 过滤器在 web.xml 中必须排在登录校验过滤器之前，否则登录校验里读参数会先乱码。
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) {
        String v = config.getInitParameter("encoding");
        if (v != null && !v.trim().isEmpty()) {
            this.encoding = v.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
