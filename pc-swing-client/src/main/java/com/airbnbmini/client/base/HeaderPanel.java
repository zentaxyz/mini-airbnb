package com.airbnbmini.client.base;

import com.airbnbmini.client.auth.AuthApiService;
import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.ImageLoader;
import com.airbnbmini.client.core.Navigator;
import com.airbnbmini.client.core.SessionManager;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.core.UploadHelper;
import com.airbnbmini.client.core.model.UserInfo;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Thanh dieu huong phia tren: tu dong doi menu theo vai tro (GUEST / HOST / ADMIN).
 * Tach rieng thanh JPanel de tai su dung tren toan bo ung dung.
 */
public class HeaderPanel extends JPanel {

    public record NavItem(String key, String label) {}

    private final AuthApiService authApi = new AuthApiService();
    private final JPanel navContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final JLabel lblRoleBadge = new JLabel();
    private final JLabel lblAvatar = new JLabel();
    private final JLabel lblUserName = new JLabel();
    private final JButton btnLogout = new JButton("Đăng xuất");

    private Consumer<String> onNavigate;
    private String firstKey;

    public HeaderPanel() {
        setupLayout();
        applyTheme();
        refreshUserInfo();
    }

    private void setupLayout() {
        setLayout(new BorderLayout(16, 0));
        setPreferredSize(new Dimension(0, 68));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#EBEBEB")),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)
        ));

        // Trai: Logo thuong hieu
        JLabel lblBrand = new JLabel("● airbnb mini");
        lblBrand.setFont(ThemeManager.font(Font.BOLD, 21));
        lblBrand.setForeground(ThemeManager.ACCENT);
        lblBrand.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblBrand.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (firstKey != null && onNavigate != null) {
                    onNavigate.accept(firstKey);
                }
            }
        });
        add(lblBrand, BorderLayout.WEST);

        // Giua: Cac nut menu dong theo role
        navContainer.setOpaque(false);
        JPanel navWrapper = new JPanel(new GridBagLayout());
        navWrapper.setOpaque(false);
        navWrapper.add(navContainer);
        add(navWrapper, BorderLayout.CENTER);

        // Phai: Badge vai tro + avatar (bam de doi anh) + ten nguoi dung + nut dang xuat
        lblAvatar.setPreferredSize(new Dimension(34, 34));
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(Color.decode("#F0F0F0"));
        lblAvatar.putClientProperty("FlatLaf.style", "arc: 999;");
        lblAvatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblAvatar.setToolTipText("Bấm để đổi ảnh đại diện");
        lblAvatar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                changeAvatar();
            }
        });

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(lblRoleBadge);
        rightPanel.add(lblAvatar);
        rightPanel.add(lblUserName);
        rightPanel.add(btnLogout);

        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.add(rightPanel);
        add(rightWrapper, BorderLayout.EAST);

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Bạn có chắc chắn muốn đăng xuất không?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                Navigator.logout();
            }
        });
    }

    private void applyTheme() {
        setBackground(ThemeManager.BG_WHITE);
        lblUserName.setFont(ThemeManager.font(Font.BOLD, 13));
        lblUserName.setForeground(ThemeManager.TEXT_PRIMARY);
        ThemeManager.styleSecondaryButton(btnLogout);
    }

    public void setMenuItems(List<NavItem> items, Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        navContainer.removeAll();
        navButtons.clear();
        firstKey = items.isEmpty() ? null : items.get(0).key();

        for (NavItem item : items) {
            JButton btn = new JButton(item.label());
            ThemeManager.styleNavButton(btn, false);
            btn.addActionListener(e -> {
                setActiveKey(item.key());
                if (this.onNavigate != null) {
                    this.onNavigate.accept(item.key());
                }
            });
            navButtons.put(item.key(), btn);
            navContainer.add(btn);
        }

        navContainer.revalidate();
        navContainer.repaint();
    }

    public void setActiveKey(String activeKey) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            ThemeManager.styleNavButton(entry.getValue(), entry.getKey().equals(activeKey));
        }
    }

    public final void refreshUserInfo() {
        UserInfo user = SessionManager.getCurrentUser();
        if (user != null) {
            lblUserName.setText(user.fullName());
            ThemeManager.styleRoleBadge(lblRoleBadge, user.role());
            ImageLoader.loadCircle(lblAvatar, user.avatarUrl(), 34);
        } else {
            lblUserName.setText("Khách");
            ThemeManager.styleRoleBadge(lblRoleBadge, "GUEST");
            ImageLoader.loadCircle(lblAvatar, null, 34);
        }
    }

    private void changeAvatar() {
        if (!SessionManager.isLoggedIn()) return;
        UploadHelper.chooseAndUploadImage(this, null, uploadedUrl -> AsyncHelper.run(
                () -> authApi.updateAvatar(uploadedUrl),
                updatedUser -> {
                    SessionManager.setSession(SessionManager.getToken(), updatedUser);
                    ImageLoader.loadCircle(lblAvatar, updatedUser.avatarUrl(), 34);
                    ThemeManager.showInfo(this, "Đã cập nhật ảnh đại diện thành công!");
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        ));
    }
}
