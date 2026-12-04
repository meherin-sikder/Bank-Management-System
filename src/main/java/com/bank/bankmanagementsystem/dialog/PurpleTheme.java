package com.bank.bankmanagementsystem.dialog;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class PurpleTheme {

    // Purple palette
    public static final Color PRIMARY_PURPLE = new Color(0x4C, 0x1D, 0x95);   // Deep royal purple
    public static final Color HOVER_PURPLE = new Color(0x5B, 0x21, 0xB6);     // Slightly lighter purple
    public static final Color ACCENT_PURPLE = new Color(0x7C, 0x3A, 0xED);    // Vibrant violet
    public static final Color BG_LAVENDER = new Color(0xF5, 0xF3, 0xFF);      // Soft lavender background
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color BORDER_PURPLE = new Color(0xDD, 0xD6, 0xFE);    // Soft violet border
    public static final Color TEXT_DARK = new Color(0x1E, 0x1B, 0x4B);        // Dark plum/charcoal text
    public static final Color TEXT_MUTED = new Color(0x5B, 0x55, 0x78);       // Muted slate-purple text
    public static final Color SUCCESS_GREEN = new Color(0x15, 0x80, 0x3D);
    public static final Color ERROR_RED = new Color(0xB9, 0x1C, 0x1C);

    // Fonts
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    public static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font INPUT_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);

    public static void styleBackgroundPanel(JPanel panel) {
        panel.setBackground(BG_LAVENDER);
    }

    public static void styleCardPanel(JPanel panel) {
        panel.setBackground(CARD_WHITE);
        Border outer = BorderFactory.createLineBorder(BORDER_PURPLE, 1);
        Border inner = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        panel.setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }

    public static void styleTitleLabel(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY_PURPLE);
    }

    public static void styleHeadingLabel(JLabel label) {
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT_DARK);
    }

    public static void styleLabel(JLabel label) {
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(INPUT_FONT);
        field.setBackground(CARD_WHITE);
        field.setForeground(TEXT_DARK);
        field.setCaretColor(ACCENT_PURPLE);
        Border outer = BorderFactory.createLineBorder(BORDER_PURPLE, 1);
        Border inner = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        field.setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }

    public static void stylePasswordField(JPasswordField field) {
        styleTextField(field);
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(PRIMARY_PURPLE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(BG_LAVENDER);
        button.setForeground(PRIMARY_PURPLE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Border outer = BorderFactory.createLineBorder(ACCENT_PURPLE, 1);
        Border inner = BorderFactory.createEmptyBorder(9, 16, 9, 16);
        button.setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }
}