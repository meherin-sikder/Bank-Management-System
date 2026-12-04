
package com.bank.bankmanagementsystem.customer;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MyAccount extends JFrame {

    private final int userId;

    private JLabel accNumberValue;
    private JLabel accTypeValue;
    private JLabel balanceValue;
    private JLabel accStatusValue;
    private JLabel createdAtValue;

    private JPanel root;

    public MyAccount(int userId) {
        this.userId = userId;
        initComponents();
        loadAccount();
    }

    private void initComponents() {

        setTitle("My Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(15, 15));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 25, 30)
        );

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Bank Account Details");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(root));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Center section
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        // Compact account details card
        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new java.awt.Color(220, 220, 230), 1
                ),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
            )
        );

        card.setPreferredSize(new Dimension(520, 340));

        JLabel cardTitle = new JLabel("Account Information");
        PurpleTheme.styleTitleLabel(cardTitle);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        card.add(cardTitle, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0.4;

        JLabel numLbl = new JLabel("Account Number:");
        accNumberValue = new JLabel("-");

        JLabel typeLbl = new JLabel("Account Type:");
        accTypeValue = new JLabel("-");

        JLabel balLbl = new JLabel("Current Balance:");
        balanceValue = new JLabel("-");

        JLabel statusLbl = new JLabel("Status:");
        accStatusValue = new JLabel("-");

        JLabel createdLbl = new JLabel("Opened On:");
        createdAtValue = new JLabel("-");

        JLabel[] labels = {
            numLbl, typeLbl, balLbl, statusLbl, createdLbl
        };

        JLabel[] values = {
            accNumberValue, accTypeValue, balanceValue,
            accStatusValue, createdAtValue
        };

        for (int i = 0; i < labels.length; i++) {

            PurpleTheme.styleLabel(labels[i]);
            PurpleTheme.styleLabel(values[i]);

            gbc.gridy = i + 1;
            gbc.gridx = 0;
            gbc.weightx = 0.4;

            card.add(labels[i], gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.6;

            card.add(values[i], gbc);
        }

        // Keep card centered without stretching it
        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0;
        centerGbc.gridy = 0;
        centerGbc.anchor = GridBagConstraints.CENTER;

        centerPanel.add(card, centerGbc);

        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void loadAccount() {

        String sql =
            "SELECT a.account_number, a.account_type, a.balance, "
            + "a.status, a.created_at "
            + "FROM accounts a "
            + "JOIN customers c ON a.customer_id = c.customer_id "
            + "WHERE c.user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    accNumberValue.setText(
                        rs.getString("account_number")
                    );

                    accTypeValue.setText(
                        rs.getString("account_type")
                    );

                    balanceValue.setText(
                        rs.getBigDecimal("balance") != null
                            ? rs.getBigDecimal("balance").toPlainString()
                            : "0.00"
                    );

                    accStatusValue.setText(
                        rs.getString("status")
                    );

                    createdAtValue.setText(
                        rs.getString("created_at")
                    );
                }
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not load account: " + ex.getMessage()
            );
        }
    }
}
