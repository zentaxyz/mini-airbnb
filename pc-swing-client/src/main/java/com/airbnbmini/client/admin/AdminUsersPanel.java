package com.airbnbmini.client.admin;

import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.core.model.UserInfo;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Quan ly & khoa/mo khoa tai khoan danh cho Admin.
 */
public class AdminUsersPanel extends JPanel {

    private final AdminApiService adminApi = new AdminApiService();
    private List<UserInfo> users = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Họ và tên", "Email", "Số điện thoại", "Vai trò", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnToggle = new JButton("Khóa / Mở khóa");

    public AdminUsersPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        ThemeManager.styleCard(card, 16, 20, 24);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý tài khoản người dùng");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 20));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ThemeManager.styleSecondaryButton(btnRefresh);
        ThemeManager.styleDangerButton(btnToggle);
        actions.add(btnRefresh);
        actions.add(btnToggle);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        ThemeManager.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(230);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                boolean active = Boolean.TRUE.equals(value);
                setText(active ? "Đang hoạt động" : "Đã bị khóa");
                setFont(ThemeManager.font(Font.BOLD, 12));
                if (!isSelected) {
                    setForeground(active ? Color.decode("#008A05") : Color.decode("#C13515"));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#EBEBEB")));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadUsers());
        btnToggle.addActionListener(e -> toggleSelected());

        loadUsers();
    }

    public final void loadUsers() {
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                adminApi::listUsers,
                list -> {
                    btnRefresh.setEnabled(true);
                    this.users = list;
                    tableModel.setRowCount(0);
                    for (UserInfo u : list) {
                        tableModel.addRow(new Object[]{
                                "#" + u.id(),
                                u.fullName(),
                                u.email(),
                                u.phone() != null ? u.phone() : "",
                                u.role(),
                                u.active()
                        });
                    }
                },
                ex -> {
                    btnRefresh.setEnabled(true);
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private void toggleSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= users.size()) {
            ThemeManager.showInfo(this, "Vui lòng chọn 1 tài khoản trong bảng.");
            return;
        }
        UserInfo u = users.get(row);
        String action = u.active() ? "khóa" : "mở khóa";
        int ok = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn " + action + " tài khoản " + u.email() + "?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) return;

        AsyncHelper.run(
                () -> adminApi.toggleUserActive(u.id()),
                updated -> {
                    ThemeManager.showInfo(this, "Đã " + action + " tài khoản " + updated.email() + ".");
                    loadUsers();
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }
}
