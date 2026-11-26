package com.intellihire.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database configuration from Environment Variables, local .env,
 * or classpath application.properties.
 */
public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private static void loadProperties() {
        // 1. Try to load classpath application.properties
        try (InputStream is = DatabaseConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConfig] Note: Could not load application.properties: " + e.getMessage());
        }

        // 2. Try to load local .env file if it exists
        File envFile = new File(".env");
        if (envFile.exists() && envFile.isFile()) {
            try (FileInputStream fis = new FileInputStream(envFile)) {
                Properties envProps = new Properties();
                envProps.load(fis);
                for (String name : envProps.stringPropertyNames()) {
                    properties.setProperty(name, envProps.getProperty(name));
                }
            } catch (Exception e) {
                System.err.println("[DatabaseConfig] Note: Could not parse .env: " + e.getMessage());
            }
        }
    }

    private static String getEnvOrProp(String envKey, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String propVal = properties.getProperty(envKey); // from .env
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        propVal = properties.getProperty(propKey); // from application.properties
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static String getHost() {
        return getEnvOrProp("DB_HOST", "db.host", "127.0.0.1");
    }

    public static int getPort() {
        String portStr = getEnvOrProp("DB_PORT", "db.port", "3307");
        try {
            return Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            return 3307;
        }
    }

    public static String getDatabaseName() {
        return getEnvOrProp("DB_NAME", "db.name", "intellihire_db");
    }

    public static String getUsername() {
        return getEnvOrProp("DB_USER", "db.username", "root");
    }

    public static String getPassword() {
        return getEnvOrProp("DB_PASSWORD", "db.password", "");
    }

    public static String getResumeStorageDir() {
        return getEnvOrProp("RESUME_STORAGE_DIR", "resume.storage.dir", "resumes");
    }

    public static String getJdbcUrl() {
        return String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=5000&characterEncoding=UTF-8",
            getHost(), getPort(), getDatabaseName()
        );
    }
}
