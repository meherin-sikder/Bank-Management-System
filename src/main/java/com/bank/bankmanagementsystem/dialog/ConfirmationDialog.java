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

public class ConfirmationDialog {

    public static boolean show(Component parent, String title, String message) {
        final boolean[] confirmed = {false};

        Frame owner = parent != null ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 16));
        PurpleTheme.styleBackgroundPanel(root);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titleLabel = new JLabel(title);
        PurpleTheme.styleHeadingLabel(titleLabel);

        JLabel msgLabel = new JLabel("<html><body style='width: 290px;'>" + message + "</body></html>");
        PurpleTheme.styleLabel(msgLabel);

        JPanel textPanel = new JPanel(new BorderLayout(0, 8));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(msgLabel, BorderLayout.CENTER);

        JButton cancelButton = new JButton("Cancel");
        PurpleTheme.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> {
            confirmed[0] = false;
            dialog.dispose();
        });

        JButton yesButton = new JButton("Confirm");
        PurpleTheme.stylePrimaryButton(yesButton);
        yesButton.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(cancelButton);
        btnPanel.add(yesButton);

        root.add(textPanel, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(370, 170));
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return confirmed[0];
    }
}