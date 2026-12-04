
package com.bank.bankmanagementsystem.customer;

import com.bank.bankmanagementsystem.dialog.AppWindow;
import com.bank.bankmanagementsystem.dialog.ConfirmationDialog;
import com.bank.bankmanagementsystem.dialog.PurpleTheme;
import com.bank.bankmanagementsystem.login.Login;
import com.bank.bankmanagementsystem.model.User;
import com.bank.bankmanagementsystem.payments.BillPayment;
import com.bank.bankmanagementsystem.transactions.AddMoney;
import com.bank.bankmanagementsystem.transactions.TransferMoney;
import com.bank.bankmanagementsystem.transactions.TransactionHistory;
import com.bank.bankmanagementsystem.transactions.WithdrawMoney;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class CustomerDashboard extends JFrame {

    private final User currentUser;

    public CustomerDashboard(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {

        setTitle("Bank Management System - Customer Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        String displayName = currentUser != null
                ? currentUser.getUsername()
                : "Customer";

        int uid = currentUser != null
                ? currentUser.getUserId()
                : 0;

        JPanel root = new JPanel(new BorderLayout(0, 22));
        PurpleTheme.styleBackgroundPanel(root);

        root.setBorder(
            BorderFactory.createEmptyBorder(24, 30, 24, 30)
        );

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        PurpleTheme.styleCardPanel(headerPanel);

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        );

        JPanel welcomePanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );
        welcomePanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel(
            "Welcome, " + displayName
        );
        PurpleTheme.styleTitleLabel(welcomeLabel);

        JLabel subtitle = new JLabel(
            "Manage your bank account and transactions"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110, 110, 125));

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(subtitle);

        JButton logoutButton = new JButton("Logout");
        PurpleTheme.styleSecondaryButton(logoutButton);

        logoutButton.addActionListener(e -> {

            boolean ok = ConfirmationDialog.show(
                this,
                "Logout",
                "Do you want to log out?"
            );

            if (ok) {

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

        // Section heading
        JPanel sectionPanel = new JPanel(new BorderLayout());
        sectionPanel.setOpaque(false);

        JLabel sectionTitle = new JLabel("Customer Services");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        sectionTitle.setForeground(PurpleTheme.PRIMARY_PURPLE);

        sectionPanel.add(sectionTitle, BorderLayout.WEST);

        // Seven service cards
        JPanel menuGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        menuGrid.setOpaque(false);

        menuGrid.add(createMenuCard(
            "My Profile",
            "View and manage your personal information.",
            "01",
            () -> openCustomerScreen("My Profile", uid)
        ));

        menuGrid.add(createMenuCard(
            "My Account",
            "View your account details and available balance.",
            "02",
            () -> openCustomerScreen("My Account", uid)
        ));

        menuGrid.add(createMenuCard(
            "Add Money",
            "Deposit money into your bank account.",
            "03",
            () -> openCustomerScreen("Add Money", uid)
        ));

        menuGrid.add(createMenuCard(
            "Withdraw Money",
            "Withdraw funds from your bank account.",
            "04",
            () -> openCustomerScreen("Withdraw Money", uid)
        ));

        menuGrid.add(createMenuCard(
            "Transfer Money",
            "Transfer funds to another bank account.",
            "05",
            () -> openCustomerScreen("Transfer Money", uid)
        ));

        menuGrid.add(createMenuCard(
            "Bill Payment",
            "Pay your bills using your bank account.",
            "06",
            () -> openCustomerScreen("Bill Payment", uid)
        ));

        menuGrid.add(createMenuCard(
            "Transaction History",
            "Review your previous transactions.",
            "07",
            () -> openCustomerScreen("Transaction History", uid)
        ));

        // Center the menu cards
        JPanel centeredMenu = new JPanel(new GridBagLayout());
        centeredMenu.setOpaque(false);

        GridBagConstraints menuGbc = new GridBagConstraints();
        menuGbc.gridx = 0;
        menuGbc.gridy = 0;
        menuGbc.weightx = 1.0;
        menuGbc.weighty = 1.0;
        menuGbc.fill = GridBagConstraints.HORIZONTAL;
        menuGbc.anchor = GridBagConstraints.NORTH;

        centeredMenu.add(menuGrid, menuGbc);

        JPanel contentPanel = new JPanel(
            new BorderLayout(0, 16)
        );
        contentPanel.setOpaque(false);

        contentPanel.add(sectionPanel, BorderLayout.NORTH);
        contentPanel.add(centeredMenu, BorderLayout.CENTER);

        // Footer - matching Admin Dashboard
        JLabel footer = new JLabel(
            "PURPLE BANK  |  CUSTOMER SERVICES",
            SwingConstants.CENTER
        );

        footer.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        footer.setForeground(PurpleTheme.TEXT_MUTED);

        // Add components to root
        root.add(headerPanel, BorderLayout.NORTH);
        root.add(contentPanel, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // Individual dashboard menu card
    private JPanel createMenuCard(
            String title,
            String description,
            String number,
            Runnable action) {

        JPanel card = new JPanel(new BorderLayout(0, 12));
        PurpleTheme.styleCardPanel(card);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 222, 238), 1
                ),
                BorderFactory.createEmptyBorder(17, 18, 17, 18)
            )
        );

        JLabel numberLabel = new JLabel("SERVICE  " + number);
        numberLabel.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );
        numberLabel.setForeground(PurpleTheme.PRIMARY_PURPLE);

        JPanel infoPanel = new JPanel(new BorderLayout(0, 7));
        infoPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );
        titleLabel.setForeground(new Color(45, 42, 60));

        JLabel descriptionLabel = new JLabel(
            "<html><div style='width:190px;'>"
            + description
            + "</div></html>"
        );

        descriptionLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(
            new Color(115, 112, 125)
        );

        infoPanel.add(titleLabel, BorderLayout.NORTH);
        infoPanel.add(descriptionLabel, BorderLayout.CENTER);

        JButton openButton = new JButton("Open  →");
        PurpleTheme.stylePrimaryButton(openButton);

        openButton.addActionListener(e -> action.run());

        card.add(numberLabel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        card.setPreferredSize(new Dimension(260, 155));

        return card;
    }

    // Open Customer Pages
    private void openCustomerScreen(String item, int uid) {

        switch (item) {

            case "My Profile" -> {

                MyProfile screen = new MyProfile(uid);

                AppWindow.showView(
                    this,
                    "My Profile",
                    screen.getContentPane(),
                    580,
                    620
                );

                screen.dispose();
            }

            case "My Account" -> {

                MyAccount screen = new MyAccount(uid);

                AppWindow.showView(
                    this,
                    "My Account",
                    screen.getContentPane(),
                    580,
                    400
                );

                screen.dispose();
            }

            case "Add Money" -> {

                AddMoney screen = new AddMoney(uid);

                AppWindow.showView(
                    this,
                    "Add Money",
                    screen.getContentPane(),
                    560,
                    440
                );

                screen.dispose();
            }

            case "Withdraw Money" -> {

                WithdrawMoney screen = new WithdrawMoney(uid);

                AppWindow.showView(
                    this,
                    "Withdraw Money",
                    screen.getContentPane(),
                    560,
                    440
                );

                screen.dispose();
            }

            case "Transfer Money" -> {

                TransferMoney screen = new TransferMoney(uid);

                AppWindow.showView(
                    this,
                    "Transfer Money",
                    screen.getContentPane(),
                    580,
                    480
                );

                screen.dispose();
            }

            case "Bill Payment" -> {

                BillPayment screen = new BillPayment(uid);

                AppWindow.showView(
                    this,
                    "Bill Payment",
                    screen.getContentPane(),
                    580,
                    500
                );

                screen.dispose();
            }

            case "Transaction History" -> {

                TransactionHistory screen =
                    new TransactionHistory(uid);

                AppWindow.showView(
                    this,
                    "Transaction History",
                    screen.getContentPane(),
                    880,
                    560
                );

                screen.dispose();
            }

            default -> {
                // No action
            }
        }
    }
}
