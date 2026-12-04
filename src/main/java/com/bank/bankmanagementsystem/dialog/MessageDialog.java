package com.bank.bankmanagementsystem.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MessageDialog {

    public static void showInfo(Component parent, String title, String message) {
        show(parent, title, message, false);
    }

    public static void showError(Component parent, String title, String message) {
        show(parent, title, message, true);
    }

    private static void show(Component parent, String title, String message, boolean isError) {
        Frame owner = parent != null ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 16));
        PurpleTheme.styleBackgroundPanel(root);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(PurpleTheme.HEADING_FONT);
        titleLabel.setForeground(isError ? PurpleTheme.ERROR_RED : PurpleTheme.PRIMARY_PURPLE);

        JLabel msgLabel = new JLabel("<html><body style='width: 280px;'>" + message + "</body></html>");
        PurpleTheme.styleLabel(msgLabel);

        JPanel textPanel = new JPanel(new BorderLayout(0, 8));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(msgLabel, BorderLayout.CENTER);

        JButton okButton = new JButton("OK");
        PurpleTheme.stylePrimaryButton(okButton);
        okButton.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(okButton);

        root.add(textPanel, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(360, 160));
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}