package com.airbnbmini.client;

import com.airbnbmini.client.core.Navigator;
import com.airbnbmini.client.core.ThemeManager;

import javax.swing.*;

/**
 * Diem khoi chay ung dung PC Java Swing.
 */
public class MainApp {

    public static void main(String[] args) {
        // Kich hoat FlatLaf truoc khi tao bat ky cua so Swing nao
        ThemeManager.setup();

        SwingUtilities.invokeLater(Navigator::openLogin);
    }
}
