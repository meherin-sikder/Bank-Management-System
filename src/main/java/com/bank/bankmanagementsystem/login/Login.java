
package com.bank.bankmanagementsystem.login;

import com.bank.bankmanagementsystem.admin.AdminDashboard;
import com.bank.bankmanagementsystem.customer.CustomerDashboard;
import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.MessageDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;
import com.bank.bankmanagementsystem.model.User;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

public class Login extends JPanel implements Scrollable {

    private final Authentication authentication = new Authentication();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton createAccountButton;

    public Login() {
        initComponents();
    }

    private void initComponents() {

        setLayout(new GridBagLayout());

        JPanel root = new JPanel(new GridBagLayout());
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        );

        JPanel card = new JPanel(new GridBagLayout());
        PurpleTheme.styleCardPanel(card);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titleLabel = new JLabel(
            "Purple Bank Login",
            SwingConstants.CENTER
        );

        PurpleTheme.styleTitleLabel(titleLabel);
        card.add(titleLabel, gbc);

        gbc.gridy++;

        JLabel subtitleLabel = new JLabel(
            "Sign in to continue",
            SwingConstants.CENTER
        );

        subtitleLabel.setFont(PurpleTheme.INPUT_FONT);
        subtitleLabel.setForeground(PurpleTheme.TEXT_MUTED);

        card.add(subtitleLabel, gbc);

        gbc.gridy++;

        JLabel userLabel = new JLabel("Username");
        PurpleTheme.styleLabel(userLabel);
        card.add(userLabel, gbc);

        gbc.gridy++;

        usernameField = new JTextField(20);
        PurpleTheme.styleTextField(usernameField);
        card.add(usernameField, gbc);

        gbc.gridy++;

        JLabel passLabel = new JLabel("Password");
        PurpleTheme.styleLabel(passLabel);
        card.add(passLabel, gbc);

        gbc.gridy++;

        passwordField = new JPasswordField(20);
        PurpleTheme.stylePasswordField(passwordField);
        card.add(passwordField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(12, 0, 4, 0);

        loginButton = new JButton("Login");
        PurpleTheme.stylePrimaryButton(loginButton);

        loginButton.addActionListener(e -> handleLogin());

        card.add(loginButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 4, 0);

        createAccountButton = new JButton("Create a New Account");
        PurpleTheme.styleSecondaryButton(createAccountButton);

        createAccountButton.addActionListener(e -> {

            RegisterAccount reg = new RegisterAccount();

            AppWindow.showView(
                this,
                "Create a New Account",
                reg,
                640,
                680
            );
        });

        card.add(createAccountButton, gbc);

        // Keep the login card centered in the available window.

        GridBagConstraints rootGbc = new GridBagConstraints();

        rootGbc.gridx = 0;
        rootGbc.gridy = 0;
        rootGbc.weightx = 1;
        rootGbc.weighty = 1;
        rootGbc.anchor = GridBagConstraints.CENTER;

        root.add(card, rootGbc);

        // Allow the background to fill the shared desktop window.

        GridBagConstraints mainGbc = new GridBagConstraints();

        mainGbc.gridx = 0;
        mainGbc.gridy = 0;
        mainGbc.weightx = 1;
        mainGbc.weighty = 1;
        mainGbc.fill = GridBagConstraints.BOTH;

        add(root, mainGbc);
    }

    private void handleLogin() {

        String username = usernameField.getText().trim();

        String password = new String(
            passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            MessageDialog.showError(
                this,
                "Missing Input",
                "Please enter both username and password."
            );

            return;
        }

        try {

            User user = authentication.login(username, password);

            if (user == null) {

                MessageDialog.showError(
                    this,
                    "Login Failed",
                    "Invalid username or password, or account is inactive."
                );

                return;
            }

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {

                AdminDashboard adminDash = new AdminDashboard(user);

                AppWindow.showView(
                    this,
                    "Bank Management System - Admin Dashboard",
                    adminDash.getContentPane(),
                    960,
                    620
                );

                adminDash.dispose();

            } else {

                CustomerDashboard custDash = new CustomerDashboard(user);

                AppWindow.showView(
                    this,
                    "Bank Management System - Customer Dashboard",
                    custDash.getContentPane(),
                    960,
                    640
                );

                custDash.dispose();
            }

        } catch (SQLException ex) {

            MessageDialog.showError(
                this,
                "Database Error",
                "Could not connect to database: " + ex.getMessage()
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
            java.awt.Rectangle visibleRect,
            int orientation,
            int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(
            java.awt.Rectangle visibleRect,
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
        return true;
    }
}
