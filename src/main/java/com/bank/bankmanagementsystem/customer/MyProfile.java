
package com.bank.bankmanagementsystem.customer;

import com.bank.bankmanagementsystem.database.DatabaseConnection;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.ConfirmationDialog;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;

import java.awt.BorderLayout;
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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class MyProfile extends JFrame {

    private final int userId;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField nidField;
    private JTextField dobField;
    private JTextField addressField;

    private JPanel root;

    public MyProfile(int userId) {
        this.userId = userId;
        initComponents();
        loadProfile();
    }

    private void initComponents() {

        setTitle("My Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        root = new JPanel(new BorderLayout(0, 10));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        // Header with Back button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        PurpleTheme.styleTitleLabel(title);

        JButton backBtn = new JButton("← Back to Dashboard");
        PurpleTheme.styleSecondaryButton(backBtn);

        backBtn.addActionListener(e -> AppWindow.goBack(root));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Profile form card
        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;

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

        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);

        // Save button
        JButton saveBtn = new JButton("Save Profile");
        PurpleTheme.stylePrimaryButton(saveBtn);

        saveBtn.addActionListener(e -> saveProfile());

        root.add(scrollPane, BorderLayout.CENTER);
        root.add(saveBtn, BorderLayout.SOUTH);

        setContentPane(root);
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

    private void loadProfile() {

        String sql =
            "SELECT u.username, u.password_hash, c.full_name, c.email, c.phone, "
            + "c.nid_or_passport, c.date_of_birth, c.address "
            + "FROM users u "
            + "LEFT JOIN customers c ON c.user_id = u.user_id "
            + "WHERE u.user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    usernameField.setText(
                        rs.getString("username") != null
                            ? rs.getString("username") : ""
                    );

                    passwordField.setText(
                        rs.getString("password_hash") != null
                            ? rs.getString("password_hash") : ""
                    );

                    fullNameField.setText(
                        rs.getString("full_name") != null
                            ? rs.getString("full_name") : ""
                    );

                    emailField.setText(
                        rs.getString("email") != null
                            ? rs.getString("email") : ""
                    );

                    phoneField.setText(
                        rs.getString("phone") != null
                            ? rs.getString("phone") : ""
                    );

                    nidField.setText(
                        rs.getString("nid_or_passport") != null
                            ? rs.getString("nid_or_passport") : ""
                    );

                    dobField.setText(
                        rs.getString("date_of_birth") != null
                            ? rs.getString("date_of_birth") : ""
                    );

                    addressField.setText(
                        rs.getString("address") != null
                            ? rs.getString("address") : ""
                    );
                }
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not load profile: " + ex.getMessage()
            );
        }
    }

    private void saveProfile() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String nid = nidField.getText().trim();
        String dob = dobField.getText().trim();
        String address = addressField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()
                || email.isEmpty() || phone.isEmpty() || nid.isEmpty()) {

            MessageDialog.showError(
                this,
                "Missing Fields",
                "Username, Password, Full Name, Email, Phone, "
                + "and NID / Passport are required."
            );

            return;
        }

        boolean confirmed = ConfirmationDialog.show(
            this,
            "Confirm Update",
            "Save changes to your profile?"
        );

        if (!confirmed) {
            return;
        }

        String updateUserSql =
            "UPDATE users SET username = ?, password_hash = ? "
            + "WHERE user_id = ?";

        String updateCustomerSql =
            "UPDATE customers SET full_name = ?, email = ?, phone = ?, "
            + "nid_or_passport = ?, date_of_birth = NULLIF(?, ''), "
            + "address = NULLIF(?, '') WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement ps =
                        conn.prepareStatement(updateUserSql)) {

                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.setInt(3, userId);

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(updateCustomerSql)) {

                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, phone);
                    ps.setString(4, nid);
                    ps.setString(5, dob);
                    ps.setString(6, address);
                    ps.setInt(7, userId);

                    ps.executeUpdate();
                }

                conn.commit();

                loadProfile();

                MessageDialog.showInfo(
                    this,
                    "Saved",
                    "Profile updated successfully."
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
                "Could not update profile: " + ex.getMessage()
            );
        }
    }
}
