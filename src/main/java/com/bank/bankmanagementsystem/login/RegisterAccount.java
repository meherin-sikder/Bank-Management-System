
package com.bank.bankmanagementsystem.login;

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
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.Scrollable;
import javax.swing.JTextField;

public class RegisterAccount extends JPanel implements Scrollable {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField nidField;
    private JTextField dobField;
    private JTextField addressField;
    private JComboBox<String> accountTypeBox;
    private JTextField initialDepositField;

    public RegisterAccount() {
        initComponents();
    }

    private void initComponents() {

        setLayout(new BorderLayout());

        JPanel container = new JPanel(new BorderLayout(0, 12));

        PurpleTheme.styleBackgroundPanel(container);

        container.setBorder(
            BorderFactory.createEmptyBorder(18, 24, 18, 24)
        );

        // Top Bar

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Open a New Bank Account");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back");
        PurpleTheme.stylePrimaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(this));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        container.add(topBar, BorderLayout.NORTH);

        // Registration Form Card

        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;

        card.add(makeLabel("Username"), gbc);

        gbc.gridy++;
        usernameField = makeTextField();
        card.add(usernameField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Password"), gbc);

        gbc.gridy++;
        passwordField = new JPasswordField(22);
        PurpleTheme.stylePasswordField(passwordField);
        card.add(passwordField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Full Name"), gbc);

        gbc.gridy++;
        fullNameField = makeTextField();
        card.add(fullNameField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Email"), gbc);

        gbc.gridy++;
        emailField = makeTextField();
        card.add(emailField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Phone"), gbc);

        gbc.gridy++;
        phoneField = makeTextField();
        card.add(phoneField, gbc);

        gbc.gridy++;
        card.add(makeLabel("NID / Passport"), gbc);

        gbc.gridy++;
        nidField = makeTextField();
        card.add(nidField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Date of Birth (YYYY-MM-DD)"), gbc);

        gbc.gridy++;
        dobField = makeTextField();
        card.add(dobField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Address"), gbc);

        gbc.gridy++;
        addressField = makeTextField();
        card.add(addressField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Account Type"), gbc);

        gbc.gridy++;
        accountTypeBox = new JComboBox<>(
            new String[]{"SAVINGS", "CURRENT"}
        );

        accountTypeBox.setFont(PurpleTheme.INPUT_FONT);
        card.add(accountTypeBox, gbc);

        gbc.gridy++;
        card.add(makeLabel("Initial Deposit"), gbc);

        gbc.gridy++;
        initialDepositField = makeTextField();
        initialDepositField.setText("0.00");

        card.add(initialDepositField, gbc);

        // Form Area: keeps the card at the top and lets it expand horizontally.

        JPanel formArea = new JPanel(new GridBagLayout());
        formArea.setOpaque(false);

        GridBagConstraints formGbc = new GridBagConstraints();

        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.weightx = 1;
        formGbc.weighty = 1;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.anchor = GridBagConstraints.NORTH;

        formArea.add(card, formGbc);

        container.add(formArea, BorderLayout.CENTER);

        // Register Button

        JButton registerBtn = new JButton("Create My Account");

        PurpleTheme.stylePrimaryButton(registerBtn);

        registerBtn.addActionListener(e -> handleRegister());

        container.add(registerBtn, BorderLayout.SOUTH);

        add(container, BorderLayout.CENTER);
    }

    private JLabel makeLabel(String text) {

        JLabel lbl = new JLabel(text);

        PurpleTheme.styleLabel(lbl);

        return lbl;
    }

    private JTextField makeTextField() {

        JTextField tf = new JTextField(22);

        PurpleTheme.styleTextField(tf);

        return tf;
    }

    private void handleRegister() {

        String username = usernameField.getText().trim();

        String password = new String(
            passwordField.getPassword()
        );

        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String nid = nidField.getText().trim();
        String dob = dobField.getText().trim();
        String address = addressField.getText().trim();

        String accType = (String) accountTypeBox.getSelectedItem();

        // Validate Required Fields

        if (username.isEmpty()
                || password.isEmpty()
                || fullName.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || nid.isEmpty()
                || dob.isEmpty()
                || address.isEmpty()) {

            MessageDialog.showError(
                this,
                "Missing Fields",
                "Please fill in all fields."
            );

            return;
        }

        // Validate Initial Deposit

        BigDecimal initialDeposit;

        try {

            initialDeposit = new BigDecimal(
                initialDepositField.getText().trim()
            );

        } catch (NumberFormatException ex) {

            MessageDialog.showError(
                this,
                "Invalid Deposit",
                "Enter a valid numeric initial deposit."
            );

            return;
        }

        if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {

            MessageDialog.showError(
                this,
                "Invalid Deposit",
                "Initial deposit cannot be negative."
            );

            return;
        }

        // Confirm Account Creation

        boolean confirmed = ConfirmationDialog.show(
            this,
            "Confirm Account Creation",
            "Create a new " + accType
                + " account for username '" + username + "'?"
        );

        if (!confirmed) {
            return;
        }

        // SQL Queries

        String insertUserSql =
            "INSERT INTO users "
            + "(username, password_hash, role, status) "
            + "VALUES (?, ?, 'CUSTOMER', 'ACTIVE')";

        String insertCustomerSql =
            "INSERT INTO customers "
            + "(user_id, full_name, email, phone, "
            + "nid_or_passport, date_of_birth, address) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String insertAccountSql =
            "INSERT INTO accounts "
            + "(customer_id, account_type, balance, status) "
            + "VALUES (?, ?, ?, 'ACTIVE')";

        String insertDepositTxSql =
            "INSERT INTO transactions "
            + "(sender_account_id, receiver_account_id, "
            + "transaction_type, amount, reference_note) "
            + "VALUES (NULL, ?, 'DEPOSIT', ?, 'Initial opening deposit')";

        // Database Transaction

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Insert User

                int newUserId;

                try (PreparedStatement ps = conn.prepareStatement(
                        insertUserSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, username);
                    ps.setString(2, password);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Failed to retrieve new user ID."
                            );
                        }

                        newUserId = keys.getInt(1);
                    }
                }

                // Insert Customer

                int newCustomerId;

                try (PreparedStatement ps = conn.prepareStatement(
                        insertCustomerSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, newUserId);
                    ps.setString(2, fullName);
                    ps.setString(3, email);
                    ps.setString(4, phone);
                    ps.setString(5, nid);
                    ps.setString(6, dob);
                    ps.setString(7, address);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Failed to retrieve new customer ID."
                            );
                        }

                        newCustomerId = keys.getInt(1);
                    }
                }

                // Insert Account

                int newAccountId;

                try (PreparedStatement ps = conn.prepareStatement(
                        insertAccountSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, newCustomerId);
                    ps.setString(2, accType);
                    ps.setBigDecimal(3, initialDeposit);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Failed to retrieve new account ID."
                            );
                        }

                        newAccountId = keys.getInt(1);
                    }
                }

                // Insert Initial Deposit Transaction

                if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {

                    try (PreparedStatement ps =
                            conn.prepareStatement(insertDepositTxSql)) {

                        ps.setInt(1, newAccountId);
                        ps.setBigDecimal(2, initialDeposit);

                        ps.executeUpdate();
                    }
                }

                // Commit Transaction

                conn.commit();

                MessageDialog.showInfo(
                    this,
                    "Account Created",
                    "Your account is ready! You can now log in "
                        + "with username '" + username + "'."
                );

                // Return to Login Page

                AppWindow.goBack(this);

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
                "Could not create account: " + ex.getMessage()
            );
        }
    }

    // Scrollable implementation for the shared AppWindow.

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(
            Rectangle visibleRect,
            int orientation,
            int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(
            Rectangle visibleRect,
            int orientation,
            int direction) {
        return Math.max(visibleRect.height - 40, 20);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
