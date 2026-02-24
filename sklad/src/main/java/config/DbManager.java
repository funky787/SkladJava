package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class DbManager {
    private static final Logger log = LoggerFactory.getLogger(DbManager.class);
    private final DbConfig cfg;

    public DbManager(DbConfig cfg) { this.cfg = cfg; }

    public Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(cfg.getUrl());
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return con;
    }

    public void initSchema() {
        String sql = readResourceToString("schema.sql");
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            log.error("Failed to init schema", e);
            throw new RuntimeException(e);
        }
    }

    private String readResourceToString(String resourceName) {
        try (InputStream is = DbManager.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) throw new IllegalStateException(resourceName + " not found in resources");
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read resource: " + resourceName, e);
        }
    }
}