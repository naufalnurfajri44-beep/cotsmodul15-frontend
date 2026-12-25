package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ApiConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/api";
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream file = new FileInputStream("api.properties")) {
            properties.load(file);
        } catch (IOException ignored) {
        }
    }

    private ApiConfig() {
        // Utility class
    }

    public static String getBaseUrl() {
        String url = properties.getProperty("api.base-url", DEFAULT_BASE_URL);
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
