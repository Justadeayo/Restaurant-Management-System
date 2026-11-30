package com.groupfour.RMS.config;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class DBConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/restaurant_management";
    private static final String DB_URL = "DB_URL";
    private static final String DB_USER = "DB_USER";
    private static final String DB_PASSWORD = "DB_PASSWORD";

    private static String url;
    private static String username;
    private static String password;

    static {
        load();
    }

    /**
     * Loads settings in increasing priority: bundled default URL, local
     * {@code .env}, real environment variables, then the test database
     * overrides. No credential value is ever printed.
     */
    private static void load() {
        Map<String, String> values = new LinkedHashMap<>();
        Optional<Path> envFile = EnvFile.find();
        if (envFile.isPresent()) {
            try {
                values.putAll(EnvFile.read(envFile.get()));
            } catch (IOException e) {
                throw new IllegalStateException("Could not read .env file at " + envFile.get(), e);
            }
        }

        // A variable exported by the shell or CI wins over the local file.
        for (String key : new String[]{DB_URL, DB_USER, DB_PASSWORD}) {
            String fromEnvironment = System.getenv(key);
            if (fromEnvironment != null) {
                values.put(key, fromEnvironment);
            }
        }

        // The database tests always use their own database, never the live one.
        String testUrl = System.getenv("RMS_TEST_DB_URL");
        if (testUrl != null && !testUrl.isBlank()) {
            url = testUrl;
            username = System.getenv("RMS_TEST_DB_USER");
            password = System.getenv("RMS_TEST_DB_PASSWORD");
        } else {
            url = values.getOrDefault(DB_URL, DEFAULT_URL);
            username = values.get(DB_USER);
            password = values.get(DB_PASSWORD);
        }

        if (username == null || password == null) {
            throw new IllegalStateException("Database credentials missing. Copy .env.example to .env "
                    + "in the project root and set DB_URL, DB_USER and DB_PASSWORD "
                    + "(or export them as environment variables).");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void reload() {
        load();
    }
}
