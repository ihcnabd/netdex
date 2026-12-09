// src/main/java/com/netdex/controller/HomeServlet.java
package com.netdex.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/home.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // AuthFilter already checked the login: only logged-in users get here.
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
