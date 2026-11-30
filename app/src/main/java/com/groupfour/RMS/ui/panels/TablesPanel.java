package com.groupfour.RMS.ui.panels;

import com.groupfour.RMS.dao.DiningTableDAO;
import com.groupfour.RMS.dao.DiningTableDAO.TableState;
import com.groupfour.RMS.service.AuthService;
import com.groupfour.RMS.ui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Shows each dining table as free, occupied or waiting for payment (FR-58). */
public class TablesPanel extends JPanel {
    private final AuthService authService;
    private final DiningTableDAO diningTableDAO = new DiningTableDAO();
    private DefaultTableModel tableModel;

    public TablesPanel(AuthService authService) {
        this.authService = authService;
        initComponents();
        loadTables();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton refreshButton = Theme.secondaryButton("Refresh");
        toolbar.add(refreshButton);
        if (authService.isManager()) {
            JButton addButton = Theme.primaryButton("Add table");
            addButton.addActionListener(e -> addTable());
            toolbar.add(addButton);
        }
        refreshButton.addActionListener(e -> loadTables());
        add(Theme.headerWithToolbar("Tables",
                "Free, occupied, or waiting for payment. Refresh to see the latest.", toolbar), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Table", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        Theme.styleScrollPane(scrollPane);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadTables() {
        tableModel.setRowCount(0);
        List<TableState> tables = diningTableDAO.listTableStates();
        for (TableState t : tables) {
            tableModel.addRow(new Object[]{t.tableNumber(), t.status()});
        }
    }

    private void addTable() {
        String number = JOptionPane.showInputDialog(this, "Table number (up to 20 characters):", "Add table", JOptionPane.QUESTION_MESSAGE);
        if (number == null) return;
        String clean = number.trim();
        if (clean.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a table number", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (clean.length() > 20) {
            JOptionPane.showMessageDialog(this, "The table number must be 20 characters or fewer", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (diningTableDAO.addTable(clean)) {
            loadTables();
        } else {
            JOptionPane.showMessageDialog(this, "That table already exists, or it could not be saved.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
