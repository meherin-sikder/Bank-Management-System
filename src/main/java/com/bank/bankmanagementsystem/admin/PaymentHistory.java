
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

public class PaymentHistory extends JFrame {

    private DefaultTableModel tableModel;
    private JPanel root;

    public PaymentHistory() {
        initComponents();
        loadPayments();
    }

    private void initComponents() {

        setTitle("Payment History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(14, 14));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Header with Back button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Bill Payment History");
        PurpleTheme.styleTitleLabel(title);

        JButton backButton = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backButton);

        backButton.addActionListener(e -> AppWindow.goBack(root));

        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Payment history card
        JPanel card = new JPanel(new BorderLayout(0, 12));
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );

        String[] cols = {
            "TX ID",
            "Account ID",
            "Amount",
            "Bill Details",
            "Date"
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

        refreshBtn.addActionListener(e -> loadPayments());

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshBtn, BorderLayout.EAST);

        card.add(tableScrollPane, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void loadPayments() {

        String sql =
            "SELECT transaction_id, sender_account_id, amount, "
            + "reference_note, created_at "
            + "FROM transactions "
            + "WHERE transaction_type = 'BILL_PAYMENT' "
            + "ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            tableModel.setRowCount(0);

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getInt("sender_account_id"),
                    rs.getBigDecimal("amount").toPlainString(),
                    rs.getString("reference_note") != null
                        ? rs.getString("reference_note")
                        : "",
                    rs.getTimestamp("created_at")
                });
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not load payment history: " + ex.getMessage()
            );
        }
    }
}
