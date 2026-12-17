package com.team22.laundry.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Small shared look-and-feel helpers so the four screens stay visually consistent. */
public final class UiTheme {
    public static final Color TEAL = new Color(0x1f, 0x6f, 0x5c);
    public static final Color TEAL_LIGHT = new Color(0xea, 0xf3, 0xf1);
    public static final Color DANGER = new Color(0xc0, 0x39, 0x2b);
    public static final Font FONT_NORMAL = new Font("Dialog", Font.PLAIN, 15);
    public static final Font FONT_BOLD = new Font("Dialog", Font.BOLD, 15);
    public static final Font FONT_TITLE = new Font("Dialog", Font.BOLD, 20);

    private UiTheme() {
    }

    /** Applies RTL orientation + base font to any top-level window, recursively. */
    public static void applyRtl(Component c) {
        c.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        c.setFont(FONT_NORMAL);
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                applyRtl(child);
            }
        }
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(TEAL);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        return b;
    }

    public static JButton plainButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_NORMAL);
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        return b;
    }

    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_TITLE);
        l.setForeground(TEAL);
        return l;
    }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEAL);
        return l;
    }

    public static JLabel messageLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(FONT_NORMAL);
        return l;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "خطأ", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "تم", JOptionPane.INFORMATION_MESSAGE);
    }

    public static JPanel paddedPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        return p;
    }
}
