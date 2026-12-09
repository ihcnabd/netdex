// src/main/java/com/netdex/controller/HomeServlet.java
package com.netdex.controller;

import com.netdex.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/home.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Temporary check: step 3 moves this into a filter that protects every page.
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.CURRENT_USER) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
