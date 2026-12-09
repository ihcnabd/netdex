// src/main/java/com/netdex/controller/DeviceServlet.java
package com.netdex.controller;

import com.netdex.dao.JdbcDeviceDao;
import com.netdex.model.Device;
import com.netdex.model.DeviceFilter;
import com.netdex.model.DeviceStatus;
import com.netdex.model.DeviceType;
import com.netdex.service.DeviceForm;
import com.netdex.service.DeviceService;
import com.netdex.service.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * The controller for everything about devices (the "C" of MVC).
 *
 * <p>One servlet, mapped to {@code /devices/*}, handles all the device URLs. It looks at the part
 * after {@code /devices} (the "path info") to decide which action to run. This is the
 * <b>Front Controller</b> idea at the scale of one feature: one entry point that dispatches.</p>
 *
 * <pre>
 *  GET  /devices                 list + search + filters + pagination
 *  GET  /devices/view?id=5       one device, all its fields
 *  GET  /devices/new             empty form
 *  POST /devices/new             create
 *  GET  /devices/edit?id=5       form filled with the device
 *  POST /devices/edit?id=5       update
 *  POST /devices/delete          delete (id in the form body)
 * </pre>
 *
 * <p>Like every controller here, it only reads the request, calls {@link DeviceService}, and
 * chooses a view (forward) or a new URL (redirect). No SQL, no business rules. The login check
 * isn't here either: {@code AuthFilter} already ran before any of these methods.</p>
 */
@WebServlet("/devices/*")   // "/devices/*" also matches "/devices" itself (path info is then null)
public class DeviceServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/devices/list.jsp";
    private static final String DETAIL_VIEW = "/WEB-INF/views/devices/view.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/devices/form.jsp";

    private DeviceService deviceService;

    /** Runs once when Tomcat creates the servlet: build the service with its DAO (dependency injection by hand). */
    @Override
    public void init() {
        deviceService = new DeviceService(new JdbcDeviceDao());
    }

    // ------------------------------------------------------------------ GET: pages

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = action(req);
        switch (action) {
            case "/" -> showList(req, resp);
            case "/view" -> showDetail(req, resp);
            case "/new" -> showForm(req, resp, new DeviceForm(), null);
            case "/edit" -> showEditForm(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Read the search and filters from the URL: /devices?q=core&type=SWITCH&status=ACTIVE&page=2
        DeviceFilter filter = new DeviceFilter();
        filter.setQuery(req.getParameter("q"));
        filter.setType(DeviceType.fromString(req.getParameter("type")));
        filter.setStatus(DeviceStatus.fromString(req.getParameter("status")));
        filter.setPage(parsePositiveInt(req.getParameter("page"), 1));

        req.setAttribute("filter", filter);
        req.setAttribute("result", deviceService.search(filter));
        addChoiceLists(req);
        flashMessage(req);
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Device> device = findFromIdParam(req);
        if (device.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("device", device.get());
        flashMessage(req);
        req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Device> device = findFromIdParam(req);
        if (device.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        showForm(req, resp, DeviceForm.fromDevice(device.get()), device.get().getId());
    }

    /** Shows the form page. {@code id == null} means "add", otherwise "edit device id". */
    private void showForm(HttpServletRequest req, HttpServletResponse resp, DeviceForm form, Integer id)
            throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("deviceId", id);
        addChoiceLists(req);
        req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
    }

    // ------------------------------------------------------------------ POST: actions

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");   // before reading any parameter, so accents/Arabic arrive intact
        String action = action(req);
        switch (action) {
            case "/new" -> create(req, resp);
            case "/edit" -> update(req, resp);
            case "/delete" -> delete(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void create(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DeviceForm form = readForm(req);
        try {
            Device device = deviceService.create(form);
            // Post/Redirect/Get: a refresh of the next page can't create the device twice.
            resp.sendRedirect(req.getContextPath() + "/devices/view?id=" + device.getId() + "&created");
        } catch (ValidationException e) {
            showFormWithErrors(req, resp, form, null, e);
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parsePositiveInt(req.getParameter("id"), 0);
        if (id == 0 || deviceService.findById(id).isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        DeviceForm form = readForm(req);
        try {
            deviceService.update(id, form);
            resp.sendRedirect(req.getContextPath() + "/devices/view?id=" + id + "&updated");
        } catch (ValidationException e) {
            showFormWithErrors(req, resp, form, id, e);
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parsePositiveInt(req.getParameter("id"), 0);
        if (id == 0 || !deviceService.delete(id)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/devices?deleted");
    }

    /** Invalid input: show the same form again with the typed values, one message per field, status 400. */
    private void showFormWithErrors(HttpServletRequest req, HttpServletResponse resp, DeviceForm form, Integer id,
                                    ValidationException e) throws ServletException, IOException {
        req.setAttribute("errors", e.getErrors());
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        showForm(req, resp, form, id);
    }

    // ------------------------------------------------------------------ helpers

    /** "/new", "/edit"... from the path info; "/" for the bare /devices URL. */
    private static String action(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        return (pathInfo == null || pathInfo.isEmpty()) ? "/" : pathInfo;
    }

    /** Copies the form fields from the request into a DeviceForm (names = the inputs' name="..."). */
    private static DeviceForm readForm(HttpServletRequest req) {
        DeviceForm f = new DeviceForm();
        f.setName(req.getParameter("name"));
        f.setDeviceType(req.getParameter("deviceType"));
        f.setIpAddress(req.getParameter("ipAddress"));
        f.setMacAddress(req.getParameter("macAddress"));
        f.setVendor(req.getParameter("vendor"));
        f.setSerialNumber(req.getParameter("serialNumber"));
        f.setLocation(req.getParameter("location"));
        f.setPortCount(req.getParameter("portCount"));
        f.setStatus(req.getParameter("status"));
        f.setPurchaseDate(req.getParameter("purchaseDate"));
        f.setWarrantyExpiry(req.getParameter("warrantyExpiry"));
        f.setContactEmail(req.getParameter("contactEmail"));
        f.setNotes(req.getParameter("notes"));
        return f;
    }

    private Optional<Device> findFromIdParam(HttpServletRequest req) {
        int id = parsePositiveInt(req.getParameter("id"), 0);
        return id == 0 ? Optional.empty() : deviceService.findById(id);
    }

    /** Parses a whole number from a URL or form value; anything missing, invalid or below 1 gives the fallback. */
    private static int parsePositiveInt(String value, int fallback) {
        try {
            int n = Integer.parseInt(value == null ? "" : value.trim());
            return n >= 1 ? n : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** The choice lists for the dropdowns (the pages loop over them with c:forEach). */
    private static void addChoiceLists(HttpServletRequest req) {
        req.setAttribute("deviceTypes", DeviceType.values());
        req.setAttribute("deviceStatuses", DeviceStatus.values());
    }

    /** One-time message after a redirect, chosen from the URL (?created, ?updated, ?deleted). */
    private static void flashMessage(HttpServletRequest req) {
        if (req.getParameter("created") != null) {
            req.setAttribute("info", "Device added.");
        } else if (req.getParameter("updated") != null) {
            req.setAttribute("info", "Changes saved.");
        } else if (req.getParameter("deleted") != null) {
            req.setAttribute("info", "Device deleted.");
        }
    }
}
