// src/main/java/com/netdex/controller/RegisterServlet.java
package com.netdex.controller;

import com.netdex.dao.JdbcUserDao;
import com.netdex.service.AuthService;
import com.netdex.service.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Registration: {@code GET /register} shows the form, {@code POST /register} creates the account.
 *
 * <p>A typical controller (the "C" of MVC): it reads the request, calls {@link AuthService}, and
 * chooses what the browser sees next. It contains no SQL and no business rules.</p>
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/register.jsp";

    private AuthService authService;

    /** Runs once when Tomcat creates the servlet. The service is safe to share: it keeps no per-user data. */
    @Override
    public void init() {
        authService = new AuthService(new JdbcUserDao());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);   // show the JSP (only reachable through a servlet)
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");   // before reading parameters, so accents/Arabic arrive intact
        // Form fields arrive as parameters, read by the name="..." of each input in register.jsp
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.register(username, email, password, confirmPassword);
            // Success → redirect (Post/Redirect/Get): a refresh can't create the account twice.
            resp.sendRedirect(req.getContextPath() + "/login?registered");
        } catch (ValidationException e) {
            // Invalid input → same page again with one message per field and the values typed
            // (never the passwords), status 400 Bad Request.
            req.setAttribute("errors", e.getErrors());
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.getRequestDispatcher(VIEW).forward(req, resp);
        }
    }
}
