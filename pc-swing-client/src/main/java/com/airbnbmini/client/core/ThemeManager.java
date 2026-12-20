package com.airbnbmini.client.core;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

/**
 * Bang mau & ham trang tri FlatLaf theo phong cach Airbnb hien dai.
 * Ca 5 thanh vien goi lai cac ham nay de giao dien dong bo 100%, khong bi cu ky.
 */
public final class ThemeManager {

    // Bang mau chuan Airbnb Mini
    public static final Color BG_WHITE = Color.decode("#FFFFFF");
    public static final Color BG_LIGHT = Color.decode("#F7F7F7");
    public static final Color TEXT_PRIMARY = Color.decode("#222222");
    public static final Color TEXT_MUTED = Color.decode("#717171");
    public static final Color BORDER_LIGHT = Color.decode("#DDDDDD");
    public static final Color ACCENT = Color.decode("#FF5A5F");
    public static final Color ACCENT_HOVER = Color.decode("#E0484D");
    public static final Color SUCCESS = Color.decode("#008A05");
    public static final Color WARNING = Color.decode("#C13515");
    public static final Color BADGE_GUEST_BG = Color.decode("#EAF4FF");
    public static final Color BADGE_GUEST_FG = Color.decode("#0B57D0");
    public static final Color BADGE_HOST_BG = Color.decode("#FFF1F2");
    public static final Color BADGE_HOST_FG = Color.decode("#D92D53");
    public static final Color BADGE_ADMIN_BG = Color.decode("#F3E8FF");
    public static final Color BADGE_ADMIN_FG = Color.decode("#7E22CE");

    public static final String FONT_FAMILY = "Segoe UI";

    private ThemeManager() {}

    public static void setup() {
        UIManager.put("defaultFont", font(Font.PLAIN, 14));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.borderColor", BORDER_LIGHT);
        UIManager.put("TextField.margin", new Insets(8, 12, 8, 12));
        UIManager.put("PasswordField.margin", new Insets(8, 12, 8, 12));
        UIManager.put("ComboBox.padding", new Insets(6, 10, 6, 10));
        UIManager.put("Panel.background", BG_WHITE);
        UIManager.put("OptionPane.background", BG_WHITE);

        FlatLightLaf.setup();
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(font(Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #FF5A5F;"
                        + "hoverBackground: #E0484D;"
                        + "pressedBackground: #C83E43;"
                        + "disabledBackground: #F5B5B7;"
                        + "foreground: #FFFFFF;"
                        + "borderWidth: 0;"
                        + "focusWidth: 0;"
                        + "arc: 12;"
                        + "margin: 10,18,10,18;");
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setFont(font(Font.BOLD, 13));
        btn.setForeground(TEXT_PRIMARY);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF;"
                        + "hoverBackground: #F7F7F7;"
                        + "pressedBackground: #EBEBEB;"
                        + "borderColor: #DDDDDD;"
                        + "borderWidth: 1;"
                        + "focusWidth: 0;"
                        + "arc: 12;"
                        + "margin: 8,16,8,16;");
    }

    public static void styleNavButton(JButton btn, boolean active) {
        btn.setFont(font(active ? Font.BOLD : Font.PLAIN, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (active) {
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "background: #FFF1F2;"
                            + "hoverBackground: #FFE4E6;"
                            + "foreground: #FF5A5F;"
                            + "borderWidth: 0;"
                            + "focusWidth: 0;"
                            + "arc: 999;"
                            + "margin: 8,16,8,16;");
        } else {
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "background: #FFFFFF;"
                            + "hoverBackground: #F7F7F7;"
                            + "foreground: #222222;"
                            + "borderWidth: 0;"
                            + "focusWidth: 0;"
                            + "arc: 999;"
                            + "margin: 8,16,8,16;");
        }
    }

    public static void styleLinkButton(JButton btn) {
        btn.setFont(font(Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: null;"
                        + "hoverBackground: null;"
                        + "foreground: #FF5A5F;"
                        + "borderWidth: 0;"
                        + "focusWidth: 0;"
                        + "margin: 0,4,0,4;");
    }

    public static void styleInput(JTextField field, String placeholder) {
        field.setFont(font(Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 44));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12;"
                        + "background: #FFFFFF;"
                        + "borderColor: #DDDDDD;"
                        + "focusedBorderColor: #222222;"
                        + "showClearButton: true;");
    }

    public static void stylePassword(JPasswordField field, String placeholder) {
        field.setFont(font(Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 44));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12;"
                        + "background: #FFFFFF;"
                        + "borderColor: #DDDDDD;"
                        + "focusedBorderColor: #222222;"
                        + "showRevealButton: true;");
    }

    public static void styleCard(JPanel panel, int arc) {
        styleCard(panel, arc, 16, 16);
    }

    public static void styleCard(JPanel panel, int arc, int padVertical, int padHorizontal) {
        panel.setBackground(BG_WHITE);
        panel.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF;"
                        + "arc: " + arc + ";"
                        + "border: " + padVertical + "," + padHorizontal + ","
                        + padVertical + "," + padHorizontal + ",#E6E6E6,1," + arc + ";");
    }

    public static void styleRoleBadge(JLabel label, String role) {
        String bg = "#F3F4F6";
        String fg = "#374151";
        String text = role != null ? role : "";
        if ("GUEST".equals(role)) {
            bg = "#EAF4FF";
            fg = "#0B57D0";
            text = "Khách thuê";
        } else if ("HOST".equals(role)) {
            bg = "#FFF1F2";
            fg = "#D92D53";
            text = "Chủ nhà";
        } else if ("ADMIN".equals(role)) {
            bg = "#F3E8FF";
            fg = "#7E22CE";
            text = "Quản trị viên";
        }
        label.setText(text);
        label.setFont(font(Font.BOLD, 12));
        label.putClientProperty(FlatClientProperties.STYLE,
                "background: " + bg + ";"
                        + "foreground: " + fg + ";"
                        + "arc: 999;");
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
    }

    public static void styleSuccessButton(JButton btn) {
        btn.setFont(font(Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #008A05;"
                        + "hoverBackground: #006E04;"
                        + "foreground: #FFFFFF;"
                        + "borderWidth: 0;"
                        + "focusWidth: 0;"
                        + "arc: 10;"
                        + "margin: 8,16,8,16;");
    }

    public static void styleDangerButton(JButton btn) {
        btn.setFont(font(Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF;"
                        + "hoverBackground: #FEF2F2;"
                        + "foreground: #C13515;"
                        + "borderColor: #FCA5A5;"
                        + "borderWidth: 1;"
                        + "focusWidth: 0;"
                        + "arc: 10;"
                        + "margin: 8,16,8,16;");
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(font(Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(Color.decode("#F0F0F0"));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(BG_WHITE);
        table.setSelectionBackground(Color.decode("#FFF1F2"));
        table.setSelectionForeground(TEXT_PRIMARY);
        if (table.getTableHeader() != null) {
            table.getTableHeader().setFont(font(Font.BOLD, 13));
            table.getTableHeader().setBackground(Color.decode("#FAFAFA"));
            table.getTableHeader().setForeground(TEXT_MUTED);
            table.getTableHeader().setPreferredSize(new Dimension(0, 42));
            table.getTableHeader().setReorderingAllowed(false);
        }
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
}
