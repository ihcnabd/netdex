// src/main/java/com/netdex/filter/AuthFilter.java
package com.netdex.filter;

import com.netdex.util.SessionKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter extends HttpFilter {

    private static final Set<String> PUBLIC_PATHS = Set.of("/login", "/register", "/ping", "/db-ping");
    private static final String PUBLIC_PREFIX = "/assets/";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        // Servlet path + path info: already decoded and normalized by Tomcat (no "/assets/../home" tricks).
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());

        if (PUBLIC_PATHS.contains(path) || path.startsWith(PUBLIC_PREFIX)) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SessionKeys.CURRENT_USER) != null;

        if (!loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }
}
