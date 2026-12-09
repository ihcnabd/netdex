// src/main/java/com/netdex/controller/HomeServlet.java
package com.netdex.controller;

import com.netdex.dao.JdbcDeviceDao;
import com.netdex.service.DeviceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * The home page after login: a welcome line and the number of devices in the inventory.
 *
 * <p>No login check here: {@code AuthFilter} runs before every request and only lets
 * logged-in users reach this servlet.</p>
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/home.jsp";

    private DeviceService deviceService;

    @Override
    public void init() {
        deviceService = new DeviceService(new JdbcDeviceDao());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("deviceCount", deviceService.countAll());   // read by home.jsp as ${deviceCount}
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
