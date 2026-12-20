package com.airbnbmini.client.core;

import com.airbnbmini.client.auth.LoginFrame;
import com.airbnbmini.client.auth.RegisterFrame;
import com.airbnbmini.client.base.BaseFrame;

import javax.swing.*;

/**
 * Quan ly chuyen man hinh (dong cua so cu truoc khi mo cua so moi de tiet kiem RAM).
 */
public final class Navigator {

    private static JFrame currentFrame;

    private Navigator() {}

    public static void openLogin() {
        switchTo(new LoginFrame());
    }

    public static void openRegister() {
        switchTo(new RegisterFrame());
    }

    public static void openMain() {
        switchTo(new BaseFrame());
    }

    public static void logout() {
        SessionManager.clear();
        openLogin();
    }

    private static void switchTo(JFrame nextFrame) {
        if (currentFrame != null) {
            currentFrame.dispose();
        }
        currentFrame = nextFrame;
        currentFrame.setVisible(true);
    }
}
