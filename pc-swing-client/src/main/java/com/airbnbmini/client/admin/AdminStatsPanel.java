package com.airbnbmini.client.admin;

import com.airbnbmini.client.admin.model.AdminStats;
import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Man hinh Thong ke tong quan he thong danh cho Admin.
 */
public class AdminStatsPanel extends JPanel {

    private final AdminApiService adminApi = new AdminApiService();
    private final JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
    private final JButton btnRefresh = new JButton("Làm mới số liệu");

    public AdminStatsPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblTitle = new JLabel("Thống kê hệ thống");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        ThemeManager.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> loadStats());
        top.add(lblTitle, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);

        grid.setOpaque(false);
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(grid, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(gridWrapper, BorderLayout.CENTER);

        loadStats();
    }

    public final void loadStats() {
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                adminApi::getStats,
                stats -> {
                    btnRefresh.setEnabled(true);
                    renderStats(stats);
                },
                ex -> {
                    btnRefresh.setEnabled(true);
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private void renderStats(AdminStats s) {
        grid.removeAll();
        grid.add(createKpiCard("Tổng người dùng", String.valueOf(s.totalUsers()),
                s.totalGuests() + " khách thuê · " + s.totalHosts() + " chủ nhà", "#222222"));
        grid.add(createKpiCard("Tổng số phòng", String.valueOf(s.totalRooms()),
                s.approvedRooms() + " phòng đang hiển thị", "#222222"));
        grid.add(createKpiCard("Phòng chờ duyệt", String.valueOf(s.pendingRooms()),
                "Cần Admin kiểm tra & duyệt bài", s.pendingRooms() > 0 ? "#FF5A5F" : "#008A05"));
        grid.add(createKpiCard("Tổng đơn đặt phòng", String.valueOf(s.totalBookings()),
                s.confirmedBookings() + " đã xác nhận · " + s.pendingBookings() + " chờ duyệt", "#222222"));
        grid.add(createKpiCard("Đơn chờ chủ nhà duyệt", String.valueOf(s.pendingBookings()),
                "Đang đợi Host phản hồi", "#B45309"));
        grid.add(createKpiCard("Doanh thu xác nhận", FormatUtil.vnd(s.totalRevenue()),
                "Tính trên đơn đã xác nhận & hoàn thành", "#008A05"));
        grid.revalidate();
        grid.repaint();
    }

    private JPanel createKpiCard(String title, String value, String subtitle, String valueColorHex) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(280, 145));
        ThemeManager.styleCard(card, 16, 22, 24);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 13));
        lblTitle.setForeground(ThemeManager.TEXT_MUTED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(ThemeManager.font(Font.BOLD, 30));
        lblValue.setForeground(Color.decode(valueColorHex));
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblSub.setForeground(ThemeManager.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(10));
        card.add(lblValue);
        card.add(Box.createVerticalGlue());
        card.add(lblSub);
        return card;
    }
}
