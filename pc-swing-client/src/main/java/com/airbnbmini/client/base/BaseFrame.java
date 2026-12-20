package com.airbnbmini.client.base;

import com.airbnbmini.client.admin.AdminRoomsPanel;
import com.airbnbmini.client.admin.AdminStatsPanel;
import com.airbnbmini.client.admin.AdminUsersPanel;
import com.airbnbmini.client.booking.MyBookingsPanel;
import com.airbnbmini.client.core.SessionManager;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.core.model.UserInfo;
import com.airbnbmini.client.host.HostBookingsPanel;
import com.airbnbmini.client.host.HostRoomsPanel;
import com.airbnbmini.client.room.HomePanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Khung giao dien goc sau khi dang nhap (Base Form).
 * Gom HeaderPanel o phia tren va vung noi dung dong o giua (contentHost).
 */
public class BaseFrame extends JFrame {

    private final HeaderPanel headerPanel = new HeaderPanel();
    private final JPanel contentHost = new JPanel(new BorderLayout());

    public BaseFrame() {
        setupWindow();
        setupNavigationByRole();
    }

    private void setupWindow() {
        setTitle("Airbnb Mini — Ứng dụng đặt phòng");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contentHost.setBackground(ThemeManager.BG_LIGHT);
        add(headerPanel, BorderLayout.NORTH);
        add(contentHost, BorderLayout.CENTER);
    }

    private void setupNavigationByRole() {
        UserInfo user = SessionManager.getCurrentUser();
        String role = user != null ? user.role() : "GUEST";

        List<HeaderPanel.NavItem> items;
        if ("ADMIN".equals(role)) {
            items = List.of(
                    new HeaderPanel.NavItem("admin_stats", "Thống kê"),
                    new HeaderPanel.NavItem("admin_rooms", "Duyệt phòng"),
                    new HeaderPanel.NavItem("admin_users", "Tài khoản")
            );
        } else if ("HOST".equals(role)) {
            items = List.of(
                    new HeaderPanel.NavItem("host_rooms", "Phòng của tôi"),
                    new HeaderPanel.NavItem("host_bookings", "Đơn khách đặt")
            );
        } else {
            items = List.of(
                    new HeaderPanel.NavItem("guest_explore", "Khám phá phòng"),
                    new HeaderPanel.NavItem("guest_bookings", "Lịch sử đặt phòng")
            );
        }

        headerPanel.setMenuItems(items, this::openScreen);
        if (!items.isEmpty()) {
            String initialKey = items.get(0).key();
            headerPanel.setActiveKey(initialKey);
            openScreen(initialKey);
        }
    }

    /**
     * Chuyen panel hien thi ben trong BaseFrame theo nut menu duoc bam.
     */
    public void openScreen(String key) {
        headerPanel.setActiveKey(key);
        JPanel nextPanel = switch (key) {
            case "guest_explore" -> new HomePanel();
            case "guest_bookings" -> new MyBookingsPanel();
            case "host_rooms" -> new HostRoomsPanel();
            case "host_bookings" -> new HostBookingsPanel();
            case "admin_stats" -> new AdminStatsPanel();
            case "admin_rooms" -> new AdminRoomsPanel();
            case "admin_users" -> new AdminUsersPanel();
            default -> new PlaceholderPanel("Airbnb Mini", "Chào mừng bạn quay lại!", "Airbnb Mini");
        };
        setContentPanel(nextPanel);
    }

    public void setContentPanel(JPanel panel) {
        contentHost.removeAll();
        contentHost.add(panel, BorderLayout.CENTER);
        contentHost.revalidate();
        contentHost.repaint();
    }
}
