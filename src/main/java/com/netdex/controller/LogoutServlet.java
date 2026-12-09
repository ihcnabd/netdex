// src/main/java/com/netdex/controller/LogoutServlet.java
package com.netdex.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Logout: destroys the session, then sends the user back to the login page.
 *
 * <p>Only POST, on purpose: actions that change something must not be GET, otherwise any other
 * website could log you out by embedding {@code <img src=".../logout">}. A GET here gets 405.</p>
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();   // the box is destroyed: the old JSESSIONID now points to nothing
        }
        resp.sendRedirect(req.getContextPath() + "/login?loggedout");
    }
}
