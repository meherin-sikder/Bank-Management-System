
package com.bank.bankmanagementsystem.admin;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ManageCustomers extends JFrame {

    private DefaultTableModel tableModel;
    private JPanel root;

    public ManageCustomers() {
        initComponents();
        loadCustomers();
    }

    private void initComponents() {

        setTitle("Manage Customers");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(14, 14));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Header with Back button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("All Customers");
        PurpleTheme.styleTitleLabel(title);

        JButton backButton = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backButton);

        backButton.addActionListener(e -> AppWindow.goBack(root));

        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Customer table card
        JPanel card = new JPanel(new BorderLayout(0, 12));
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );

        String[] cols = {
            "Customer ID",
            "User ID",
            "Full Name",
            "Email",
            "Phone",
            "NID / Passport"
        };

        tableModel = new DefaultTableModel(cols, 0) {

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);

        table.setFont(PurpleTheme.INPUT_FONT);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        table.getTableHeader().setFont(PurpleTheme.LABEL_FONT);
        table.getTableHeader().setBackground(PurpleTheme.PRIMARY_PURPLE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane tableScrollPane = new JScrollPane(table);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh");
        PurpleTheme.stylePrimaryButton(refreshBtn);

        refreshBtn.addActionListener(e -> loadCustomers());

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshBtn, BorderLayout.EAST);

        card.add(tableScrollPane, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void loadCustomers() {

        String sql =
            "SELECT customer_id, user_id, full_name, email, phone, "
            + "nid_or_passport "
            + "FROM customers ORDER BY customer_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            tableModel.setRowCount(0);

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                    rs.getInt("customer_id"),
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("nid_or_passport")
                });
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not load customers: " + ex.getMessage()
            );
        }
    }
}
