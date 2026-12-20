package com.airbnbmini.client.auth;

import com.airbnbmini.client.core.Navigator;
import com.airbnbmini.client.core.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Man hinh Dang nhap phong cach Airbnb (MVC: logic & API nam trong AuthController).
 */
public class LoginFrame extends JFrame {

    private final AuthController controller = new AuthController();

    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnLogin = new JButton("Đăng nhập");
    private final JButton btnGoRegister = new JButton("Đăng ký ngay");

    public LoginFrame() {
        setupLayout();
        applyTheme();
        bindEvents();
    }

    private void setupLayout() {
        setTitle("Đăng nhập — Airbnb Mini");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ThemeManager.BG_LIGHT);
        setContentPane(root);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 500));
        ThemeManager.styleCard(card, 18, 30, 34);

        JLabel lblBrand = new JLabel("● airbnb mini");
        lblBrand.setFont(ThemeManager.font(Font.BOLD, 22));
        lblBrand.setForeground(ThemeManager.ACCENT);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Chào mừng quay lại");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 24));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Đăng nhập để đặt phòng hoặc quản lý chỗ ở của bạn");
        lblSub.setFont(ThemeManager.font(Font.PLAIN, 13));
        lblSub.setForeground(ThemeManager.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEmail = createFieldLabel("Email");
        JLabel lblPass = createFieldLabel("Mật khẩu");

        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        lblError.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblError.setForeground(ThemeManager.WARNING);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registerRow.setOpaque(false);
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lblNoAcc = new JLabel("Chưa có tài khoản?");
        lblNoAcc.setFont(ThemeManager.font(Font.PLAIN, 13));
        lblNoAcc.setForeground(ThemeManager.TEXT_MUTED);
        registerRow.add(lblNoAcc);
        registerRow.add(btnGoRegister);

        // Goi y dien nhanh email demo (khong hardcode mat khau trong client)
        JPanel demoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        demoRow.setOpaque(false);
        demoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JLabel lblDemo = new JLabel("Điền nhanh email:");
        lblDemo.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblDemo.setForeground(ThemeManager.TEXT_MUTED);
        demoRow.add(lblDemo);
        demoRow.add(createDemoChip("Guest", "guest1@airbnbmini.local"));
        demoRow.add(createDemoChip("Host", "host.hn@airbnbmini.local"));
        demoRow.add(createDemoChip("Admin", "admin@airbnbmini.local"));

        card.add(lblBrand);
        card.add(Box.createVerticalStrut(10));
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(24));
        card.add(lblEmail);
        card.add(Box.createVerticalStrut(6));
        card.add(txtEmail);
        card.add(Box.createVerticalStrut(16));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(10));
        card.add(lblError);
        card.add(Box.createVerticalStrut(12));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(18));
        card.add(registerRow);
        card.add(Box.createVerticalGlue());
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(10));
        card.add(demoRow);

        root.add(card);
    }

    private void applyTheme() {
        ThemeManager.styleInput(txtEmail, "ten@example.com");
        ThemeManager.stylePassword(txtPassword, "Nhập mật khẩu của bạn");
        ThemeManager.stylePrimaryButton(btnLogin);
        ThemeManager.styleLinkButton(btnGoRegister);
    }

    private void bindEvents() {
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> controller.handleLogin(
                this,
                txtEmail.getText(),
                new String(txtPassword.getPassword()),
                btnLogin,
                lblError
        ));
        btnGoRegister.addActionListener(e -> Navigator.openRegister());
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeManager.font(Font.BOLD, 13));
        lbl.setForeground(ThemeManager.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createDemoChip(String label, String email) {
        JButton chip = new JButton(label);
        chip.setFont(ThemeManager.font(Font.PLAIN, 11));
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.putClientProperty("FlatLaf.style",
                "background: #F7F7F7; hoverBackground: #EBEBEB; borderColor: #DDDDDD; arc: 999; margin: 3,10,3,10;");
        chip.addActionListener(e -> {
            txtEmail.setText(email);
            txtPassword.requestFocusInWindow();
        });
        return chip;
    }
}
