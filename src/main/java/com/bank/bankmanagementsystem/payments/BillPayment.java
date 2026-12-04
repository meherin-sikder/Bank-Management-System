
package com.bank.bankmanagementsystem.payments;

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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class BillPayment extends JFrame {

    private final int userId;

    private JComboBox<String> billTypeBox;
    private JTextField billerField;
    private JTextField amountField;

    private JPanel root;

    public BillPayment(int userId) {
        this.userId = userId;
        initComponents();
    }

    private void initComponents() {

        setTitle("Bill Payment");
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

        JLabel title = new JLabel("Pay Utility Bill");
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

        // Form card
        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        card.setPreferredSize(new Dimension(460, 370));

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
        JLabel formTitle = new JLabel("Bill Payment Details");
        PurpleTheme.styleTitleLabel(formTitle);

        card.add(formTitle, gbc);

        // Bill type
        gbc.gridy++;

        JLabel typeLabel = new JLabel("Bill Type");
        PurpleTheme.styleLabel(typeLabel);

        card.add(typeLabel, gbc);

        gbc.gridy++;

        billTypeBox = new JComboBox<>(
            new String[]{
                "Electricity",
                "Water",
                "Internet",
                "Gas"
            }
        );

        billTypeBox.setFont(PurpleTheme.INPUT_FONT);

        card.add(billTypeBox, gbc);

        // Biller or meter number
        gbc.gridy++;

        JLabel billerLabel =
            new JLabel("Biller / Meter Number");

        PurpleTheme.styleLabel(billerLabel);

        card.add(billerLabel, gbc);

        gbc.gridy++;

        billerField = new JTextField(20);
        PurpleTheme.styleTextField(billerField);

        card.add(billerField, gbc);

        // Amount
        gbc.gridy++;

        JLabel amountLabel = new JLabel("Payment Amount");
        PurpleTheme.styleLabel(amountLabel);

        card.add(amountLabel, gbc);

        gbc.gridy++;

        amountField = new JTextField(20);
        PurpleTheme.styleTextField(amountField);

        card.add(amountField, gbc);

        // Pay button
        gbc.gridy++;
        gbc.insets = new Insets(18, 0, 5, 0);

        JButton payBtn = new JButton("Pay Bill");
        PurpleTheme.stylePrimaryButton(payBtn);

        payBtn.addActionListener(e -> handlePayBill());

        card.add(payBtn, gbc);

        // Center the card
        GridBagConstraints centerGbc =
            new GridBagConstraints();

        centerGbc.gridx = 0;
        centerGbc.gridy = 0;
        centerGbc.anchor = GridBagConstraints.CENTER;

        centerPanel.add(card, centerGbc);

        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void handlePayBill() {

        String billType =
            (String) billTypeBox.getSelectedItem();

        String biller =
            billerField.getText().trim();

        // Validate biller
        if (biller.isEmpty()) {

            MessageDialog.showError(
                this,
                "Missing Biller",
                "Enter a biller or meter number."
            );

            return;
        }

        // Validate amount
        BigDecimal amount;

        try {

            amount = new BigDecimal(
                amountField.getText().trim()
            );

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
            "Confirm Bill Payment",
            "Pay " + amount.toPlainString()
                + " for " + billType
                + " (" + biller + ")?"
        );

        if (!confirmed) {
            return;
        }

        // SQL queries
        String accSql =
            "SELECT a.account_id, a.balance, a.status "
            + "FROM accounts a "
            + "JOIN customers c ON a.customer_id = c.customer_id "
            + "WHERE c.user_id = ?";

        String debitSql =
            "UPDATE accounts SET balance = balance - ? "
            + "WHERE account_id = ?";

        String txSql =
            "INSERT INTO transactions "
            + "(sender_account_id, receiver_account_id, "
            + "transaction_type, amount, reference_note) "
            + "VALUES (?, NULL, 'BILL_PAYMENT', ?, ?)";

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Find customer account
                int accountId = -1;
                BigDecimal balance = BigDecimal.ZERO;
                String status = "";

                try (PreparedStatement ps =
                        conn.prepareStatement(accSql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            accountId =
                                rs.getInt("account_id");

                            balance =
                                rs.getBigDecimal("balance");

                            status =
                                rs.getString("status");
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

                // Deduct payment from account
                try (PreparedStatement ps =
                        conn.prepareStatement(debitSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, accountId);

                    ps.executeUpdate();
                }

                // Record bill payment transaction
                try (PreparedStatement ps =
                        conn.prepareStatement(txSql)) {

                    ps.setInt(1, accountId);
                    ps.setBigDecimal(2, amount);

                    ps.setString(
                        3,
                        billType + " - " + biller
                    );

                    ps.executeUpdate();
                }

                // Commit payment
                conn.commit();

                billerField.setText("");
                amountField.setText("");

                MessageDialog.showInfo(
                    this,
                    "Payment Successful",
                    "Bill paid successfully."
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
                "Bill payment failed: " + ex.getMessage()
            );
        }
    }
}
