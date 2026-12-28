package com.vetclinic.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Shared color palette, fonts, and component styling helpers for the Swing GUI.
 */
public final class UITheme {

    // Palette - calm veterinary teal & slate
    public static final Color PRIMARY = new Color(15, 118, 110);        // Deep teal
    public static final Color PRIMARY_DARK = new Color(17, 94, 89);     // Hover / header dark
    public static final Color PRIMARY_LIGHT = new Color(204, 251, 241); // Soft teal tint
    public static final Color ACCENT = new Color(37, 99, 235);          // Royal blue
    public static final Color DANGER = new Color(185, 28, 28);          // Crimson red
    public static final Color WARNING = new Color(180, 83, 9);          // Amber
    public static final Color SUCCESS = new Color(21, 128, 61);         // Emerald green

    public static final Color BG_APP = new Color(241, 245, 249);        // Cool light gray
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_ROW_ALT = new Color(248, 250, 252);
    public static final Color BG_SELECT = new Color(204, 251, 241);
    public static final Color BORDER_COLOR = new Color(203, 213, 225);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 11);

    private UITheme() {
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing L&F
        }
        UIManager.put("TabbedPane.font", FONT_BUTTON);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(12, 14, 12, 14)
        );
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(5, 8, 5, 8)
        );
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setUI(new BasicButtonUI());
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                new EmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = createButton(text, Color.WHITE, TEXT_PRIMARY);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE);
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setBorder(createInputBorder());
        return field;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(BG_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(PRIMARY_DARK);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        // Ensure custom header colors render cleanly on Windows L&F
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_DARK);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_LABEL);
                lbl.setHorizontalAlignment(LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, PRIMARY),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer striped = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                if (c instanceof JLabel lbl) {
                    lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, striped);
        table.setDefaultRenderer(Integer.class, striped);
    }

    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();
                lbl.setHorizontalAlignment(CENTER);
                lbl.setFont(FONT_BADGE);
                lbl.setOpaque(true);
                if (!isSelected) {
                    switch (status) {
                        case "Completed" -> {
                            lbl.setBackground(new Color(220, 252, 231));
                            lbl.setForeground(new Color(22, 101, 52));
                        }
                        case "In Progress" -> {
                            lbl.setBackground(new Color(254, 243, 199));
                            lbl.setForeground(new Color(146, 64, 14));
                        }
                        case "Scheduled" -> {
                            lbl.setBackground(new Color(219, 234, 254));
                            lbl.setForeground(new Color(30, 64, 175));
                        }
                        case "Cancelled" -> {
                            lbl.setBackground(new Color(254, 226, 226));
                            lbl.setForeground(new Color(153, 27, 27));
                        }
                        default -> {
                            lbl.setBackground(row % 2 == 0 ? Color.WHITE : BG_ROW_ALT);
                            lbl.setForeground(TEXT_PRIMARY);
                        }
                    }
                }
                lbl.setBorder(new EmptyBorder(2, 6, 2, 6));
                return lbl;
            }
        };
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
