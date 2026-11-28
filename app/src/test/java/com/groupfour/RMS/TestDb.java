package com.groupfour.RMS;

import com.groupfour.RMS.config.DBConfig;
import com.groupfour.RMS.dao.UserDAO;
import com.groupfour.RMS.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

// Helpers for the database test cases. Set RMS_TEST_DB_URL, RMS_TEST_DB_USER and
// RMS_TEST_DB_PASSWORD to a database that has the schema applied (see docs/test-cases.md).
final class TestDb {
    static final String PASSWORD = "secret123";

    private TestDb() {}

    static boolean available() {
        return System.getenv("RMS_TEST_DB_URL") != null;
    }

    static String unique(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    static User createUser(String role) throws SQLException {
        String username = unique("user");
        new UserDAO().createUser(username, PASSWORD, User.UserRole.valueOf(role));
        return new UserDAO().authenticate(username, PASSWORD);
    }

    static int scalarInt(String sql, Object... params) throws SQLException {
        try (Connection c = DBConfig.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) s.setObject(i + 1, params[i]);
            try (ResultSet r = s.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    static String scalarString(String sql, Object... params) throws SQLException {
        try (Connection c = DBConfig.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) s.setObject(i + 1, params[i]);
            try (ResultSet r = s.executeQuery()) {
                r.next();
                return r.getString(1);
            }
        }
    }

    static int menuItemId(String name) throws SQLException {
        return scalarInt("SELECT id FROM menu_items WHERE name = ?", name);
    }
}
