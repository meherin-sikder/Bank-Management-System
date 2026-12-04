
package com.bank.bankmanagementsystem.transactions;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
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

public class TransactionHistory extends JFrame {

    private final int userId;

    private DefaultTableModel tableModel;
    private JPanel root;

    public TransactionHistory(int userId) {
        this.userId = userId;
        initComponents();
        loadHistory();
    }

    private void initComponents() {

        setTitle("Transaction History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(14, 14));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 25, 30)
        );

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Transaction History");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(root));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Centered table container
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 222, 238), 1
                ),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
            )
        );

        // Table heading
        JLabel tableTitle = new JLabel("Recent Transactions");
        PurpleTheme.styleTitleLabel(tableTitle);

        card.add(tableTitle, BorderLayout.NORTH);

        // Table model
        String[] columns = {
            "ID", "Type", "Amount", "Note", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);

        table.setFont(PurpleTheme.INPUT_FONT);
        table.setRowHeight(28);

        table.getTableHeader().setFont(PurpleTheme.LABEL_FONT);
        table.getTableHeader().setBackground(
            PurpleTheme.PRIMARY_PURPLE
        );
        table.getTableHeader().setForeground(Color.WHITE);

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(850, 380));

        card.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(card, BorderLayout.CENTER);

        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void loadHistory() {

        String sql =
            "SELECT t.transaction_id, t.transaction_type, "
            + "t.amount, t.reference_note, t.created_at "
            + "FROM transactions t "
            + "JOIN accounts a ON "
            + "(t.sender_account_id = a.account_id "
            + "OR t.receiver_account_id = a.account_id) "
            + "JOIN customers c ON a.customer_id = c.customer_id "
            + "WHERE c.user_id = ? "
            + "ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                tableModel.setRowCount(0);

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                        rs.getInt("transaction_id"),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount").toPlainString(),
                        rs.getString("reference_note") != null
                            ? rs.getString("reference_note")
                            : "",
                        rs.getTimestamp("created_at")
                    });
                }
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not load transaction history: "
                    + ex.getMessage()
            );
        }
    }
}
