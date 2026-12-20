package com.airbnbmini.client.auth;

import com.airbnbmini.client.core.*;
import com.airbnbmini.client.core.model.AuthResult;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

/**
 * Controller xu ly nghiep vu Dang nhap & Dang ky (tach biet khoi View de de keo tha NetBeans).
 */
public class AuthController {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(0|\\+84)[0-9]{9,10}$");

    private final AuthApiService authService = new AuthApiService();

    public void handleLogin(Component parent, String email, String password, JButton submitBtn, JLabel errorLabel) {
        errorLabel.setText(" ");
        String cleanEmail = email != null ? email.trim() : "";

        if (cleanEmail.isEmpty() || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            errorLabel.setText("Vui lòng nhập email hợp lệ.");
            return;
        }
        if (password == null || password.isEmpty()) {
            errorLabel.setText("Vui lòng nhập mật khẩu.");
            return;
        }

        String originalText = submitBtn.getText();
        submitBtn.setEnabled(false);
        submitBtn.setText("Đang đăng nhập...");

        AsyncHelper.run(
                () -> authService.login(cleanEmail, password),
                (AuthResult result) -> {
                    SessionManager.setSession(result.token(), result.user());
                    Navigator.openMain();
                },
                (Exception ex) -> {
                    submitBtn.setEnabled(true);
                    submitBtn.setText(originalText);
                    if (ex instanceof ApiClientException apiEx && apiEx.getStatus() > 0) {
                        errorLabel.setText(apiEx.getMessage());
                    } else {
                        ThemeManager.showError(parent, ex.getMessage());
                    }
                }
        );
    }

    public void handleRegister(
            Component parent,
            String fullName,
            String email,
            String phone,
            String password,
            String confirmPassword,
            String role,
            JButton submitBtn,
            JLabel errorLabel
    ) {
        errorLabel.setText(" ");
        String cleanName = fullName != null ? fullName.trim() : "";
        String cleanEmail = email != null ? email.trim() : "";
        String cleanPhone = phone != null ? phone.trim() : "";

        if (cleanName.length() < 2) {
            errorLabel.setText("Họ tên phải có ít nhất 2 ký tự.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            errorLabel.setText("Email không đúng định dạng.");
            return;
        }
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            errorLabel.setText("Số điện thoại Việt Nam không hợp lệ (VD: 0901234567).");
            return;
        }
        if (password == null || password.length() < 6) {
            errorLabel.setText("Mật khẩu phải có ít nhất 6 ký tự.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Mật khẩu nhập lại không khớp.");
            return;
        }

        String originalText = submitBtn.getText();
        submitBtn.setEnabled(false);
        submitBtn.setText("Đang tạo tài khoản...");

        AsyncHelper.run(
                () -> authService.register(cleanName, cleanEmail, cleanPhone, password, role),
                (AuthResult result) -> {
                    SessionManager.setSession(result.token(), result.user());
                    ThemeManager.showInfo(parent, "Đăng ký thành công! Chào mừng " + result.user().fullName() + ".");
                    Navigator.openMain();
                },
                (Exception ex) -> {
                    submitBtn.setEnabled(true);
                    submitBtn.setText(originalText);
                    if (ex instanceof ApiClientException apiEx && apiEx.getStatus() > 0) {
                        errorLabel.setText(apiEx.getMessage());
                    } else {
                        ThemeManager.showError(parent, ex.getMessage());
                    }
                }
        );
    }
}
