package com.ecocycle.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Shared colors, fonts, and small factory helpers so every screen looks
 * consistent without repeating styling code everywhere.
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(0x2E, 0x7D, 0x32);   // green
    public static final Color PRIMARY_DARK = new Color(0x1B, 0x5E, 0x20);
    public static final Color ACCENT = new Color(0x81, 0xC7, 0x84);
    public static final Color BACKGROUND = new Color(0xF4, 0xF7, 0xF4);
    public static final Color SIDEBAR = new Color(0x1B, 0x5E, 0x20);
    public static final Color TEXT_LIGHT = Color.WHITE;
    public static final Color DANGER = new Color(0xC6, 0x28, 0x28);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 13);

    private UITheme() {
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BUTTON);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY_DARK);
        b.setFont(FONT_BUTTON);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(PRIMARY, 1));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(DANGER);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BUTTON);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADING);
        l.setForeground(PRIMARY_DARK);
        return l;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(FONT_LABEL);
        table.setSelectionBackground(ACCENT);
        table.getTableHeader().setFont(FONT_BUTTON);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
    }
}
