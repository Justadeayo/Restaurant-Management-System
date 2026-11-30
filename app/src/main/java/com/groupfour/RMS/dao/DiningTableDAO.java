package com.groupfour.RMS.dao;

import com.groupfour.RMS.config.DBConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiningTableDAO {

    public static final String FREE = "Free";
    public static final String OCCUPIED = "Occupied";
    public static final String WAITING_FOR_PAYMENT = "Waiting for payment";

    public record TableState(String tableNumber, String status) {}

    /**
     * Every dining table with its current state. A table is waiting for payment when it has
     * a READY table order, occupied when it has an order still being prepared, and free otherwise.
     */
    public List<TableState> listTableStates() {
        String sql = "SELECT t.table_number, "
            + "MAX(CASE WHEN o.status = 'READY' THEN 1 ELSE 0 END) AS waiting, "
            + "MAX(CASE WHEN o.status IN ('PLACED', 'SENT_TO_KITCHEN') THEN 1 ELSE 0 END) AS occupied "
            + "FROM dining_tables t "
            + "LEFT JOIN orders o ON o.table_number = t.table_number AND o.order_type = 'TABLE' "
            + "AND o.status IN ('PLACED', 'SENT_TO_KITCHEN', 'READY') "
            + "GROUP BY t.table_number ORDER BY t.table_number";
        List<TableState> tables = new ArrayList<>();
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String status = rs.getInt("waiting") == 1 ? WAITING_FOR_PAYMENT
                    : rs.getInt("occupied") == 1 ? OCCUPIED : FREE;
                tables.add(new TableState(rs.getString("table_number"), status));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    /** Adds a table. Returns false when the number is already in use or the save fails. */
    public boolean addTable(String tableNumber) {
        String sql = "INSERT INTO dining_tables (table_number) VALUES (?)";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tableNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
