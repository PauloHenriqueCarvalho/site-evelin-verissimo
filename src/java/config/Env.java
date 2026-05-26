package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Env {

    private static final Properties DOTENV = loadDotEnv();

    private Env() {
    }

    public static String get(String key) {
        String systemProperty = System.getProperty(key);
        if (systemProperty != null && !systemProperty.trim().isEmpty()) {
            return systemProperty.trim();
        }

        String environmentValue = System.getenv(key);
        if (environmentValue != null && !environmentValue.trim().isEmpty()) {
            return environmentValue.trim();
        }

        String dotenvValue = DOTENV.getProperty(key);
        return dotenvValue == null || dotenvValue.trim().isEmpty() ? null : dotenvValue.trim();
    }

    public static String getOrDefault(String key, String defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : value;
    }

    private static Properties loadDotEnv() {
        Properties properties = new Properties();
        try (InputStream input = new FileInputStream(".env")) {
            properties.load(input);
        } catch (IOException ignored) {
            // .env is optional; production should use real environment variables.
        }
        return properties;
    }
}
