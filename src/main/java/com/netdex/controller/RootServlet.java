// src/main/java/com/netdex/controller/RootServlet.java
package com.netdex.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * The bare address {@code http://localhost:8080/netdex/} → redirect to {@code /home}.
 *
 * <p>The empty pattern {@code ""} matches exactly the application's root. Logged-out visitors never
 * reach this servlet: {@code AuthFilter} sends them to {@code /login} first.</p>
 */
@WebServlet("")
public class RootServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
