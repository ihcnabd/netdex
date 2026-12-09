// src/main/java/com/netdex/controller/LoginServlet.java
package com.netdex.controller;

import com.netdex.dao.JdbcUserDao;
import com.netdex.model.User;
import com.netdex.service.AuthService;
import com.netdex.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Login: {@code GET /login} shows the form, {@code POST /login} checks the credentials.
 *
 * <p>HTTP is stateless: each request is independent. To remember who is logged in, the server keeps
 * a <b>session</b> (a small storage box in Tomcat's memory, one per visitor) and gives the browser a
 * cookie, {@code JSESSIONID}, holding only the box's ID. The browser sends it back with every request,
 * and {@code AuthFilter} checks that the box contains a user.</p>
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/login.jsp";
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;   // logged out after 30 min without any request

    private AuthService authService;

    /** Runs once when Tomcat creates the servlet: build the service with its DAO. */
    @Override
    public void init() {
        authService = new AuthService(new JdbcUserDao());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // getSession(false): get the session only if it exists; don't create one for nothing.
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.CURRENT_USER) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");   // already logged in: no need for the form
            return;   // a redirect doesn't stop the method by itself
        }
        // Friendly message chosen by the URL the previous page redirected to.
        if (req.getParameter("registered") != null) {
            req.setAttribute("info", "Account created. You can now log in.");
        } else if (req.getParameter("loggedout") != null) {
            req.setAttribute("info", "You have been logged out.");
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);   // forward = inside the server, to the JSP under WEB-INF
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");   // before reading parameters
        String username = req.getParameter("username");   // the input's name="username" in login.jsp
        String password = req.getParameter("password");

        Optional<User> user = authService.login(username, password);   // rules + BCrypt live in the service

        if (user.isEmpty()) {
            // Same message for "unknown user" and "wrong password": don't help an attacker guess usernames.
            req.setAttribute("error", "Invalid username or password.");
            req.setAttribute("username", username);              // refill the field, never the password
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);   // 401
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);   // get or create this visitor's session
        // New session ID at login: an ID an attacker may have planted before login becomes useless
        // (protection against "session fixation").
        req.changeSessionId();
        session.setAttribute(SessionKeys.CURRENT_USER, user.get());   // from now on, this visitor is this user
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        // Post/Redirect/Get: a refresh of the home page won't resend the login form.
        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
