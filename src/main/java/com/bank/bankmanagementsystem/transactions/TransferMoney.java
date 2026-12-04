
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

public class TransferMoney extends JFrame {

    private final int userId;

    private JTextField receiverAccountField;
    private JTextField amountField;
    private JTextField noteField;

    private JPanel root;

    public TransferMoney(int userId) {
        this.userId = userId;
        initComponents();
    }

    private void initComponents() {

        setTitle("Transfer Money");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main panel
        root = new JPanel(new BorderLayout(15, 15));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 25, 30)
        );

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Transfer Money");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(root));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Center container
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        // Transfer form card
        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        card.setPreferredSize(new Dimension(460, 390));

        card.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 8, 0);

        // Form heading
        JLabel formTitle = new JLabel("Transfer Details");
        PurpleTheme.styleTitleLabel(formTitle);

        card.add(formTitle, gbc);

        // Receiver account
        gbc.gridy++;

        JLabel receiverLabel = new JLabel("Receiver Account Number");
        PurpleTheme.styleLabel(receiverLabel);

        card.add(receiverLabel, gbc);

        gbc.gridy++;

        receiverAccountField = new JTextField(20);
        PurpleTheme.styleTextField(receiverAccountField);

        card.add(receiverAccountField, gbc);

        // Amount
        gbc.gridy++;

        JLabel amountLabel = new JLabel("Transfer Amount");
        PurpleTheme.styleLabel(amountLabel);

        card.add(amountLabel, gbc);

        gbc.gridy++;

        amountField = new JTextField(20);
        PurpleTheme.styleTextField(amountField);

        card.add(amountField, gbc);

        // Reference note
        gbc.gridy++;

        JLabel noteLabel = new JLabel("Reference Note");
        PurpleTheme.styleLabel(noteLabel);

        card.add(noteLabel, gbc);

        gbc.gridy++;

        noteField = new JTextField(20);
        PurpleTheme.styleTextField(noteField);

        card.add(noteField, gbc);

        // Transfer button
        gbc.gridy++;
        gbc.insets = new Insets(18, 0, 5, 0);

        JButton transferBtn = new JButton("Confirm Transfer");
        PurpleTheme.stylePrimaryButton(transferBtn);

        transferBtn.addActionListener(e -> handleTransfer());

        card.add(transferBtn, gbc);

        // Center the card
        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0;
        centerGbc.gridy = 0;
        centerGbc.anchor = GridBagConstraints.CENTER;

        centerPanel.add(card, centerGbc);

        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void handleTransfer() {

        String receiverAccNum =
            receiverAccountField.getText().trim();

        // Validate receiver account
        if (receiverAccNum.isEmpty()) {
            MessageDialog.showError(
                this,
                "Missing Account",
                "Enter a receiver account number."
            );
            return;
        }

        // Validate amount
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

        // Confirmation
        boolean confirmed = ConfirmationDialog.show(
            this,
            "Confirm Transfer",
            "Transfer " + amount.toPlainString()
                + " to account " + receiverAccNum + "?"
        );

        if (!confirmed) {
            return;
        }

        // SQL queries
        String senderSql =
            "SELECT a.account_id, a.balance, a.status "
            + "FROM accounts a "
            + "JOIN customers c ON a.customer_id = c.customer_id "
            + "WHERE c.user_id = ?";

        String receiverSql =
            "SELECT account_id, status "
            + "FROM accounts WHERE account_number = ?";

        String debitSql =
            "UPDATE accounts SET balance = balance - ? "
            + "WHERE account_id = ?";

        String creditSql =
            "UPDATE accounts SET balance = balance + ? "
            + "WHERE account_id = ?";

        String transactionSql =
            "INSERT INTO transactions "
            + "(sender_account_id, receiver_account_id, "
            + "transaction_type, amount, reference_note) "
            + "VALUES (?, ?, 'SEND_MONEY', ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Find sender account
                int senderId = -1;
                BigDecimal senderBalance = BigDecimal.ZERO;
                String senderStatus = "";

                try (PreparedStatement ps =
                        conn.prepareStatement(senderSql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            senderId = rs.getInt("account_id");
                            senderBalance = rs.getBigDecimal("balance");
                            senderStatus = rs.getString("status");
                        }
                    }
                }

                if (senderId == -1) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Sender Account Missing",
                        "No bank account found for your user."
                    );

                    return;
                }

                if (!"ACTIVE".equalsIgnoreCase(senderStatus)) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Sender Inactive",
                        "Your account status is " + senderStatus + "."
                    );

                    return;
                }

                if (senderBalance.compareTo(amount) < 0) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Insufficient Balance",
                        "Your current balance is "
                            + senderBalance.toPlainString() + "."
                    );

                    return;
                }

                // Find receiver account
                int receiverId = -1;
                String receiverStatus = "";

                try (PreparedStatement ps =
                        conn.prepareStatement(receiverSql)) {

                    ps.setString(1, receiverAccNum);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            receiverId = rs.getInt("account_id");
                            receiverStatus = rs.getString("status");
                        }
                    }
                }

                if (receiverId == -1) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Receiver Not Found",
                        "No account exists with number "
                            + receiverAccNum + "."
                    );

                    return;
                }

                if (receiverId == senderId) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Same Account",
                        "Cannot transfer money to your own account."
                    );

                    return;
                }

                if (!"ACTIVE".equalsIgnoreCase(receiverStatus)) {

                    conn.rollback();

                    MessageDialog.showError(
                        this,
                        "Receiver Inactive",
                        "Receiver account is "
                            + receiverStatus + "."
                    );

                    return;
                }

                // Debit sender
                try (PreparedStatement ps =
                        conn.prepareStatement(debitSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, senderId);

                    ps.executeUpdate();
                }

                // Credit receiver
                try (PreparedStatement ps =
                        conn.prepareStatement(creditSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, receiverId);

                    ps.executeUpdate();
                }

                // Save transaction history
                try (PreparedStatement ps =
                        conn.prepareStatement(transactionSql)) {

                    ps.setInt(1, senderId);
                    ps.setInt(2, receiverId);
                    ps.setBigDecimal(3, amount);
                    ps.setString(4, noteField.getText().trim());

                    ps.executeUpdate();
                }

                // Commit transaction
                conn.commit();

                // Clear fields
                receiverAccountField.setText("");
                amountField.setText("");
                noteField.setText("");

                MessageDialog.showInfo(
                    this,
                    "Transfer Successful",
                    "Your money has been transferred successfully."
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
                "Transfer failed: " + ex.getMessage()
            );
        }
    }
}
