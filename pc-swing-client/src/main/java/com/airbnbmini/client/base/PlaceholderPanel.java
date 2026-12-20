package com.airbnbmini.client.base;

import com.airbnbmini.client.core.SessionManager;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.core.model.UserInfo;

import javax.swing.*;
import java.awt.*;

/**
 * Panel tam thoi cho cac man hinh se duoc lap vao o Phase 3.
 */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String title, String description, String moduleHint) {
        setLayout(new GridBagLayout());
        setBackground(ThemeManager.BG_LIGHT);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(560, 240));
        ThemeManager.styleCard(card, 16, 32, 36);

        JLabel lblTag = new JLabel(moduleHint.toUpperCase());
        lblTag.setFont(ThemeManager.font(Font.BOLD, 11));
        lblTag.setForeground(ThemeManager.ACCENT);
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 24));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='width:460px; color:#717171;'>" + description + "</div></html>");
        lblDesc.setFont(ThemeManager.font(Font.PLAIN, 14));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        UserInfo user = SessionManager.getCurrentUser();
        String sessionText = user != null
                ? "Đang đăng nhập: <b>" + user.fullName() + "</b> (" + user.email() + " — " + user.role() + ")"
                : "Chưa đăng nhập";
        JLabel lblSession = new JLabel("<html><div style='color:#222222;'>" + sessionText + "</div></html>");
        lblSession.setFont(ThemeManager.font(Font.PLAIN, 13));
        lblSession.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTag);
        card.add(Box.createVerticalStrut(6));
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(12));
        card.add(lblDesc);
        card.add(Box.createVerticalGlue());
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));
        card.add(lblSession);

        add(card);
    }
}
