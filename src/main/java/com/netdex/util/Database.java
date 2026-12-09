// src/main/java/com/netdex/util/Database.java
package com.netdex.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * The single entry point to MySQL: a <b>connection pool</b> shared by the whole application.
 *
 * <p>Opening a database connection is slow (TCP handshake to port 3306, login, password check).
 * HikariCP opens a few connections in advance and lends them to whoever asks; "closing" a borrowed
 * connection just gives it back. Every DAO gets its connections here.</p>
 *
 * <p>The settings (URL, user, password, pool size) are read from {@code db.properties}, a file kept
 * out of Git so the password never reaches the public repository. Because the database is reached
 * through a network URL, MySQL could run on another machine by changing only that file: one of the
 * "distributed" aspects of the project.</p>
 */
public final class Database {   // final: a utility class, not meant to be extended

    /**
     * The one pool of the application. {@code static} = one for the whole app (not one per object),
     * {@code final} = created once, never replaced. Java builds it the first time any code uses
     * this class (in practice: the first request that touches the database).
     */
    private static final HikariDataSource DATA_SOURCE = createDataSource();

    /** Private constructor: nobody can write {@code new Database()}; everything is static. */
    private Database() {
    }

    private static HikariDataSource createDataSource() {
        Properties props = new Properties();   // key=value pairs, like the lines of db.properties

        // Read db.properties from the CLASSPATH (src/main/resources → WEB-INF/classes once deployed),
        // so it works wherever the app runs, without any hard-coded C:\ or D:\ path.
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                // Typical after a fresh git clone: the file is git-ignored and must be recreated from the .example
                throw new IllegalStateException("db.properties not found on the classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read db.properties", e);
        }

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");       // MySQL's JDBC driver (mysql-connector-j)
        config.setJdbcUrl(props.getProperty("db.url"));              // jdbc:mysql://host:port/database?options
        config.setUsername(props.getProperty("db.user"));            // netdex_app, never root
        config.setPassword(props.getProperty("db.password"));
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.size", "10")));   // "10" if missing
        return new HikariDataSource(config);
    }

    /** The pool as a standard JDBC {@link DataSource} (code can depend on the interface, not on HikariCP). */
    public static DataSource getDataSource() {
        return DATA_SOURCE;
    }

    /**
     * Borrows a connection from the pool. Always use it in a try-with-resources block:
     * closing it returns it to the pool for the next request.
     */
    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }
}
