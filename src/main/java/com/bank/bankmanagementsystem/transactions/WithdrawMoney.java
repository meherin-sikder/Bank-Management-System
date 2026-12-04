
package com.bank.bankmanagementsystem.transactions;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.ConfirmationDialog;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class WithdrawMoney extends JFrame {

    private final int userId;

    private JTextField amountField;
    private JTextField noteField;

    private JPanel root;

    public WithdrawMoney(int userId) {
        this.userId = userId;
        initComponents();
    }

    private void initComponents() {

        setTitle("Withdraw Money");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(14, 14));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 25, 30)
        );

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Withdraw Money");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(root));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Centered form container
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        // Withdrawal form card
        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new java.awt.Color(225, 222, 238), 1
                ),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
            )
        );

        card.setPreferredSize(new Dimension(440, 310));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(7, 0, 7, 0);

        JLabel formTitle = new JLabel("Withdrawal Details");
        PurpleTheme.styleTitleLabel(formTitle);

        card.add(formTitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 0, 5, 0);

        JLabel amtLbl = new JLabel("Amount");
        PurpleTheme.styleLabel(amtLbl);

        card.add(amtLbl, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);

        amountField = new JTextField(18);
        PurpleTheme.styleTextField(amountField);

        card.add(amountField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(8, 0, 5, 0);

        JLabel noteLbl = new JLabel("Reference Note");
        PurpleTheme.styleLabel(noteLbl);

        card.add(noteLbl, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 15, 0);

        noteField = new JTextField(18);
        PurpleTheme.styleTextField(noteField);

        card.add(noteField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(8, 0, 0, 0);

        JButton withdrawBtn = new JButton("Withdraw Money");
        PurpleTheme.stylePrimaryButton(withdrawBtn);

        withdrawBtn.addActionListener(e -> handleWithdraw());

        card.add(withdrawBtn, gbc);

        // Keep card centered without stretching
        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0;
        centerGbc.gridy = 0;
        centerGbc.anchor = GridBagConstraints.CENTER;

        centerPanel.add(card, centerGbc);

        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void handleWithdraw() {

        BigDecimal amount;

        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            MessageDialog.showError(
                this,
                "Invalid Amount",
                "Enter a valid numeric amount."
            );
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            MessageDialog.showError(
                this,
                "Invalid Amount",
                "Amount must be greater than zero."
            );
            return;
        }

        boolean confirmed = ConfirmationDialog.show(
            this,
            "Confirm Withdrawal",
            "Withdraw " + amount.toPlainString()
                + " from your account?"
        );

        if (!confirmed) {
            return;
        }

        String findAccSql =
            "SELECT a.account_id, a.balance, a.status FROM accounts a "
            + "JOIN customers c ON a.customer_id = c.customer_id "
            + "WHERE c.user_id = ?";

        String updateBalSql =
            "UPDATE accounts SET balance = balance - ? "
            + "WHERE account_id = ?";

        String insertTxSql =
            "INSERT INTO transactions "
            + "(sender_account_id, receiver_account_id, "
            + "transaction_type, amount, reference_note) "
            + "VALUES (?, NULL, 'WITHDRAW', ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int accountId = -1;
                BigDecimal balance = BigDecimal.ZERO;
                String status = "";

                try (PreparedStatement ps =
                        conn.prepareStatement(findAccSql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            accountId = rs.getInt("account_id");
                            balance = rs.getBigDecimal("balance");
                            status = rs.getString("status");
                        }
                    }
                }

                if (accountId == -1) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Account Not Found",
                        "No bank account found for this user."
                    );

                    return;
                }

                if (!"ACTIVE".equalsIgnoreCase(status)) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Account Unavailable",
                        "Account status is " + status + "."
                    );

                    return;
                }

                if (balance.compareTo(amount) < 0) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Insufficient Balance",
                        "Your current balance is "
                            + balance.toPlainString() + "."
                    );

                    return;
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(updateBalSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, accountId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(insertTxSql)) {

                    ps.setInt(1, accountId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, noteField.getText().trim());

                    ps.executeUpdate();
                }

                conn.commit();

                amountField.setText("");
                noteField.setText("");

                MessageDialog.showInfo(
                    this,
                    "Success",
                    "Withdrawal completed successfully."
                );

            } catch (SQLException ex) {

                conn.rollback();
                throw ex;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Withdrawal failed: " + ex.getMessage()
            );
        }
    }
}