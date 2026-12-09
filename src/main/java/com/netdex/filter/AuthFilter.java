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

/**
 * The login guard for the whole application (<b>Intercepting Filter</b> pattern).
 *
 * <p>Tomcat runs this filter BEFORE every servlet, for every URL ({@code /*}). It lets public pages
 * through and sends everyone else to {@code /login} unless they are logged in. Because it is one
 * place for the rule, every new page (like the device pages) is protected automatically.</p>
 *
 * <p><b>Deny by default</b>: everything is protected except an explicit short list. Forgetting to
 * list a new page makes it protected (safe), never public by accident.</p>
 */
@WebFilter("/*")
public class AuthFilter extends HttpFilter {

    /** Pages anyone can open: the login and register forms (or nobody could ever log in), and the health check. */
    private static final Set<String> PUBLIC_PATHS = Set.of("/login", "/register", "/ping");
    /** Static files (the CSS): the login page itself needs them. */
    private static final String PUBLIC_PREFIX = "/assets/";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        // The path inside the app, without "/netdex". Servlet path + path info are already decoded and
        // normalized by Tomcat, so a crafted URL like "/assets/../home" is seen as "/home" here too.
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());

        if (PUBLIC_PATHS.contains(path) || path.startsWith(PUBLIC_PREFIX)) {
            chain.doFilter(req, resp);   // pass the request on to the servlet
            return;
        }

        HttpSession session = req.getSession(false);   // false: don't create a session just to check
        boolean loggedIn = session != null && session.getAttribute(SessionKeys.CURRENT_USER) != null;

        if (!loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/login");   // chain.doFilter not called: the servlet never runs
            return;
        }

        // Tell the browser not to keep a copy of protected pages, so the Back button after logout
        // can't show them from its cache.
        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }
}
