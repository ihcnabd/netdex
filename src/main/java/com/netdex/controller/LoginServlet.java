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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/login.jsp";
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;

    private AuthService authService;

    @Override
    public void init() {
        authService = new AuthService(new JdbcUserDao());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.CURRENT_USER) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        if (req.getParameter("registered") != null) {
            req.setAttribute("info", "Account created. You can now log in.");
        } else if (req.getParameter("loggedout") != null) {
            req.setAttribute("info", "You have been logged out.");
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        Optional<User> user = authService.login(username, password);

        if (user.isEmpty()) {
            req.setAttribute("error", "Invalid username or password.");
            req.setAttribute("username", username);
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute(SessionKeys.CURRENT_USER, user.get());
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
