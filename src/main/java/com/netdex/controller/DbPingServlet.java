// src/main/java/com/netdex/controller/DbPingServlet.java
package com.netdex.controller;

import com.netdex.util.Database;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database health check: {@code GET /netdex/db-ping} → "database OK, devices: N".
 *
 * <p>Proves the full chain to MySQL: {@code db.properties} is found, the HikariCP pool starts,
 * MySQL accepts the {@code netdex_app} login, and the {@code devices} table exists.
 * Unlike {@code /ping}, it is protected by {@code AuthFilter} (login required), because it touches
 * the database and reveals data (the device count).</p>
 */
@WebServlet("/db-ping")
public class DbPingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");

        // try-with-resources: the ResultSet, Statement and Connection are closed automatically at the
        // end (in reverse order), even if an error happens. Closing the connection returns it to the pool.
        // A plain Statement is fine here because the SQL is fixed text with no user input.
        try (Connection con = Database.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM devices")) {
            rs.next();                                   // move onto the single result row
            resp.getWriter().write("database OK, devices: " + rs.getInt(1));   // columns are numbered from 1
        } catch (SQLException e) {
            // Full details go to the server log only; the client gets a generic message,
            // because error texts can reveal internal details (hosts, users, table names).
            log("db-ping failed", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);   // 500
            resp.getWriter().write("database error");
        }
    }
}
