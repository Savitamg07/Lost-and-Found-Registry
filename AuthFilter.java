package com.lostfound.util;

import com.lostfound.model.User;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Protects authenticated user routes and admin-only routes.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // Protect admin routes (excluding /admin/login and /admin/register)
        if (path.startsWith("/admin/") && !path.equals("/admin/login") && !path.equals("/admin/register")) {
            if (currentUser == null) {
                res.sendRedirect(contextPath + "/admin/login?error=Please+log+in+as+administrator.");
                return;
            }
            if (!currentUser.isAdmin()) {
                res.sendRedirect(contextPath + "/home?error=Access+denied.+Administrator+privileges+required.");
                return;
            }
        }

        // Protect authenticated user actions
        boolean requiresUser = path.equals("/report-lost")
                || path.equals("/report-found")
                || path.equals("/my-reports")
                || path.equals("/claim")
                || path.startsWith("/lost-items/edit")
                || path.startsWith("/lost-items/delete")
                || path.startsWith("/found-items/edit")
                || path.startsWith("/found-items/delete");

        if (requiresUser && currentUser == null) {
            res.sendRedirect(contextPath + "/login?error=Please+log+in+to+continue.");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
