package config;

import java.io.InputStream;
import java.util.Properties;

public class DbConfig {
    private final String url;

    public DbConfig(String url) { this.url = url; }
    public String getUrl() { return url; }

    public static DbConfig load() {
        try (InputStream is = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) throw new IllegalStateException("db.properties not found");
            Properties p = new Properties();
            p.load(is);
            String url = p.getProperty("db.url");
            if (url == null || url.isBlank()) throw new IllegalStateException("db.url is empty");
            return new DbConfig(url.trim());
        } catch (Exception e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }
    }
}