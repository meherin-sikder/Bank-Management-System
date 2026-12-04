
package com.bank.bankmanagementsystem.admin;

import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.ConfirmationDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;
import com.bank.bankmanagementsystem.login.Login;
import com.bank.bankmanagementsystem.model.User;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class AdminDashboard extends JFrame {

    private final User currentUser;

    public AdminDashboard(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {

        setTitle("Bank Management System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        String adminName = currentUser != null
                ? currentUser.getUsername()
                : "Admin";

        // Main panel
        JPanel root = new JPanel(new BorderLayout(0, 22));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(24, 30, 24, 30)
        );

        // Header card - matching Customer Dashboard
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        PurpleTheme.styleCardPanel(headerPanel);

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        );

        JPanel welcomePanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        welcomePanel.setOpaque(false);

        JLabel title = new JLabel("Admin Dashboard");
        PurpleTheme.styleTitleLabel(title);

        JLabel welcome = new JLabel(
            "Welcome back, " + adminName
        );

        welcome.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        welcome.setForeground(
            new Color(110, 110, 125)
        );

        welcomePanel.add(title);
        welcomePanel.add(welcome);

        JButton logoutButton = new JButton("Logout");
        PurpleTheme.styleSecondaryButton(logoutButton);

        logoutButton.addActionListener(e -> {

            boolean confirmed = ConfirmationDialog.show(
                this,
                "Logout",
                "Do you want to log out?"
            );

            if (confirmed) {

                Login loginScreen = new Login();

                AppWindow.showRootView(
                    this,
                    "Bank Management System - Login",
                    loginScreen,
                    520,
                    440
                );
            }
        });

        headerPanel.add(welcomePanel, BorderLayout.CENTER);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        // Dashboard content
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        JPanel menuGrid = new JPanel(
            new GridLayout(2, 2, 22, 22)
        );

        menuGrid.setOpaque(false);

        menuGrid.add(createMenuCard(
            "Manage Customers",
            "View and manage registered bank customers.",
            "CUSTOMERS"
        ));

        menuGrid.add(createMenuCard(
            "Manage Accounts",
            "View customer accounts and account balances.",
            "ACCOUNTS"
        ));

        menuGrid.add(createMenuCard(
            "Manage Transactions",
            "Monitor deposits, withdrawals and transfers.",
            "TRANSACTIONS"
        ));

        menuGrid.add(createMenuCard(
            "Payment History",
            "Review customer bill payment records.",
            "PAYMENTS"
        ));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 0, 10, 0);

        content.add(menuGrid, gbc);

        // Footer
        JLabel footer = new JLabel(
            "PURPLE BANK  |  ADMINISTRATION PANEL",
            SwingConstants.CENTER
        );

        footer.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        footer.setForeground(PurpleTheme.TEXT_MUTED);

        // Add components to root
        root.add(headerPanel, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // Admin dashboard menu card
    private JPanel createMenuCard(
            String title,
            String description,
            String action
    ) {

        JPanel card = new JPanel(
            new BorderLayout(0, 14)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 220, 235),
                    1
                ),
                BorderFactory.createEmptyBorder(
                    22, 22, 22, 22
                )
            )
        );

        JLabel iconLabel = new JLabel(
            getIconText(action)
        );

        iconLabel.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        iconLabel.setForeground(
            PurpleTheme.PRIMARY_PURPLE
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("SansSerif", Font.BOLD, 19)
        );

        titleLabel.setForeground(
            new Color(45, 38, 60)
        );

        JLabel descriptionLabel = new JLabel(
            "<html><div style='width:220px;'>"
                + description
                + "</div></html>"
        );

        descriptionLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        descriptionLabel.setForeground(
            PurpleTheme.TEXT_MUTED
        );

        JButton openButton = new JButton("Open  →");
        PurpleTheme.stylePrimaryButton(openButton);

        openButton.setPreferredSize(
            new Dimension(120, 38)
        );

        openButton.addActionListener(
            e -> openAdminScreen(title)
        );

        JPanel textPanel = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        textPanel.setOpaque(false);

        textPanel.add(titleLabel);
        textPanel.add(descriptionLabel);

        card.add(iconLabel, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        return card;
    }

    // Admin card labels
    private String getIconText(String action) {

        return switch (action) {

            case "CUSTOMERS" ->
                "CUSTOMER MANAGEMENT";

            case "ACCOUNTS" ->
                "ACCOUNT MANAGEMENT";

            case "TRANSACTIONS" ->
                "TRANSACTION MONITORING";

            case "PAYMENTS" ->
                "PAYMENT RECORDS";

            default ->
                "ADMINISTRATION";
        };
    }

    // Open admin pages
    private void openAdminScreen(String item) {

        switch (item) {

            case "Manage Customers" -> {

                ManageCustomers screen =
                    new ManageCustomers();

                AppWindow.showView(
                    this,
                    "Manage Customers",
                    screen.getContentPane(),
                    920,
                    580
                );

                screen.dispose();
            }

            case "Manage Accounts" -> {

                ManageAccounts screen =
                    new ManageAccounts();

                AppWindow.showView(
                    this,
                    "Manage Accounts",
                    screen.getContentPane(),
                    920,
                    580
                );

                screen.dispose();
            }

            case "Manage Transactions" -> {

                ManageTransactions screen =
                    new ManageTransactions();

                AppWindow.showView(
                    this,
                    "Manage Transactions",
                    screen.getContentPane(),
                    940,
                    600
                );

                screen.dispose();
            }

            case "Payment History" -> {

                PaymentHistory screen =
                    new PaymentHistory();

                AppWindow.showView(
                    this,
                    "Payment History",
                    screen.getContentPane(),
                    920,
                    580
                );

                screen.dispose();
            }
        }
    }
}
