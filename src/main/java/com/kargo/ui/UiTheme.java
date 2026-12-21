package com.kargo.ui;

import javax.swing.*;
import java.awt.*;

final class UiTheme {
    static final Color NAVY = new Color(24, 51, 71);
    static final Color BG = new Color(242, 245, 247);
    static final Color WHITE = Color.WHITE;
    static final Color INK = new Color(37, 53, 65);
    static final Color MUTED = new Color(103, 118, 128);
    static final Color LINE = new Color(218, 225, 230);
    static final Color GREEN = new Color(45, 128, 87);
    static final Color AMBER = new Color(169, 102, 28);
    static final Color RED = new Color(186, 65, 65);
    static final Color BLUE = new Color(42, 91, 126);

    private UiTheme() {}

    static JPanel surface(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createLineBorder(LINE));
        return p;
    }

    static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(style, (float) size));
        l.setForeground(color);
        return l;
    }

    static JLabel title(String text) {
        return label(text, 15, Font.BOLD, INK);
    }

    static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setBackground(NAVY);
        b.setForeground(WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setFocusPainted(false);
        return b;
    }

    static Color loadColor(int size, int capacity) {
        if (size <= 0) return MUTED;
        if (size >= capacity) return RED;
        if (size >= capacity * 0.8) return AMBER;
        return GREEN;
    }
}
