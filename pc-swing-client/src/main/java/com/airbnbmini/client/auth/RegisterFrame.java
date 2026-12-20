package com.airbnbmini.client.auth;

import com.airbnbmini.client.core.Navigator;
import com.airbnbmini.client.core.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Man hinh Dang ky tai khoan (GUEST / HOST). Logic nam trong AuthController.
 */
public class RegisterFrame extends JFrame {

    private final AuthController controller = new AuthController();

    private final JTextField txtFullName = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtConfirm = new JPasswordField();
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{
            "Khách thuê (GUEST)",
            "Chủ nhà (HOST)"
    });
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnRegister = new JButton("Tạo tài khoản");
    private final JButton btnGoLogin = new JButton("Đăng nhập");

    public RegisterFrame() {
        setupLayout();
        applyTheme();
        bindEvents();
    }

    private void setupLayout() {
        setTitle("Đăng ký — Airbnb Mini");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 700);
        setResizable(true);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ThemeManager.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(440, 670));
        ThemeManager.styleCard(card, 18, 26, 34);

        JLabel lblBrand = new JLabel("● airbnb mini");
        lblBrand.setFont(ThemeManager.font(Font.BOLD, 20));
        lblBrand.setForeground(ThemeManager.ACCENT);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Tạo tài khoản mới");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblError.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblError.setForeground(ThemeManager.WARNING);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        loginRow.setOpaque(false);
        loginRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lblHaveAcc = new JLabel("Đã có tài khoản?");
        lblHaveAcc.setFont(ThemeManager.font(Font.PLAIN, 13));
        lblHaveAcc.setForeground(ThemeManager.TEXT_MUTED);
        loginRow.add(lblHaveAcc);
        loginRow.add(btnGoLogin);

        card.add(lblBrand);
        card.add(Box.createVerticalStrut(6));
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(16));
        addField(card, "Họ và tên", txtFullName);
        addField(card, "Email", txtEmail);
        addField(card, "Số điện thoại", txtPhone);
        addField(card, "Mật khẩu", txtPassword);
        addField(card, "Nhập lại mật khẩu", txtConfirm);

        JLabel lblRole = new JLabel("Bạn muốn sử dụng với vai trò");
        lblRole.setFont(ThemeManager.font(Font.BOLD, 13));
        lblRole.setForeground(ThemeManager.TEXT_PRIMARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(lblRole);
        card.add(Box.createVerticalStrut(5));
        card.add(cboRole);

        card.add(Box.createVerticalStrut(10));
        card.add(lblError);
        card.add(Box.createVerticalStrut(10));
        card.add(btnRegister);
        card.add(Box.createVerticalStrut(12));
        card.add(loginRow);

        root.add(card);
    }

    private void addField(JPanel card, String labelText, JComponent input) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(ThemeManager.font(Font.BOLD, 13));
        lbl.setForeground(ThemeManager.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        card.add(lbl);
        card.add(Box.createVerticalStrut(4));
        card.add(input);
        card.add(Box.createVerticalStrut(11));
    }

    private void applyTheme() {
        ThemeManager.styleInput(txtFullName, "Nguyễn Văn A");
        ThemeManager.styleInput(txtEmail, "ten@example.com");
        ThemeManager.styleInput(txtPhone, "0901234567");
        ThemeManager.stylePassword(txtPassword, "Tối thiểu 6 ký tự");
        ThemeManager.stylePassword(txtConfirm, "Nhập lại mật khẩu");
        ThemeManager.stylePrimaryButton(btnRegister);
        ThemeManager.styleLinkButton(btnGoLogin);
    }

    private void bindEvents() {
        getRootPane().setDefaultButton(btnRegister);
        btnRegister.addActionListener(e -> {
            String role = cboRole.getSelectedIndex() == 1 ? "HOST" : "GUEST";
            controller.handleRegister(
                    this,
                    txtFullName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText(),
                    new String(txtPassword.getPassword()),
                    new String(txtConfirm.getPassword()),
                    role,
                    btnRegister,
                    lblError
            );
        });
        btnGoLogin.addActionListener(e -> Navigator.openLogin());
    }
}
