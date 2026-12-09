// src/main/java/com/netdex/controller/PingServlet.java
package com.netdex.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Health check: {@code GET /netdex/ping} → "netdex is running".
 *
 * <p>The smallest possible servlet. If it answers, the whole chain works: Tomcat is up, the app is
 * deployed, and requests reach our Java code. It's public on purpose (see {@code AuthFilter}):
 * monitoring tools and load balancers call this kind of URL to know if a server is alive.
 * It reveals nothing sensitive.</p>
 */
@WebServlet("/ping")   // Tomcat maps the path /ping (inside the app /netdex) to this class
public class PingServlet extends HttpServlet {

    /** HttpServlet calls doGet for GET requests. Other methods (POST...) get 405 Method Not Allowed. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");   // header first: the body is plain UTF-8 text
        resp.getWriter().write("netdex is running");        // the body; status is 200 OK by default
    }
}
