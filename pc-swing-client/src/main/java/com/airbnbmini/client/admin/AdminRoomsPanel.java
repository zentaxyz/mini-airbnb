package com.airbnbmini.client.admin;

import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.room.RoomDetailDialog;
import com.airbnbmini.client.room.model.RoomItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Duyet hoac Go bai dang phong danh cho Admin.
 */
public class AdminRoomsPanel extends JPanel {

    private static final String[] STATUS_CODES = {null, "PENDING", "APPROVED", "REJECTED", "HIDDEN"};
    private static final String[] STATUS_LABELS = {"Tất cả trạng thái", "Chờ duyệt", "Đang hiển thị", "Đã gỡ / Từ chối", "Đang ẩn"};

    private final AdminApiService adminApi = new AdminApiService();
    private List<RoomItem> rooms = new ArrayList<>();

    private final JComboBox<String> cboStatus = new JComboBox<>(STATUS_LABELS);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Tiêu đề", "Chủ nhà", "Thành phố", "Giá / đêm", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnView = new JButton("Xem chi tiết");
    private final JButton btnApprove = new JButton("✓ Duyệt bài");
    private final JButton btnReject = new JButton("✕ Gỡ / Từ chối");

    public AdminRoomsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        ThemeManager.styleCard(card, 16, 20, 24);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý & duyệt bài đăng phòng");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 20));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        cboStatus.setPreferredSize(new Dimension(160, 36));
        ThemeManager.styleSecondaryButton(btnRefresh);
        ThemeManager.styleSecondaryButton(btnView);
        ThemeManager.styleDangerButton(btnReject);
        ThemeManager.styleSuccessButton(btnApprove);
        actions.add(cboStatus);
        actions.add(btnRefresh);
        actions.add(btnView);
        actions.add(btnReject);
        actions.add(btnApprove);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        ThemeManager.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(270);
        table.getColumnModel().getColumn(5).setCellRenderer(FormatUtil.statusCellRenderer(false));
        table.getColumnModel().getColumn(5).setPreferredWidth(135);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#EBEBEB")));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        cboStatus.addActionListener(e -> loadRooms());
        btnRefresh.addActionListener(e -> loadRooms());
        btnView.addActionListener(e -> {
            RoomItem r = getSelected();
            if (r != null) {
                new RoomDetailDialog(SwingUtilities.getWindowAncestor(this), r.id(), null).setVisible(true);
            }
        });
        btnApprove.addActionListener(e -> updateRoomStatus(true));
        btnReject.addActionListener(e -> updateRoomStatus(false));

        loadRooms();
    }

    public final void loadRooms() {
        String status = STATUS_CODES[cboStatus.getSelectedIndex()];
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                () -> adminApi.listRooms(status),
                list -> {
                    btnRefresh.setEnabled(true);
                    this.rooms = list;
                    tableModel.setRowCount(0);
                    for (RoomItem r : list) {
                        tableModel.addRow(new Object[]{
                                "#" + r.id(),
                                r.title(),
                                r.hostName(),
                                r.city(),
                                FormatUtil.vnd(r.pricePerNight()),
                                r.status()
                        });
                    }
                },
                ex -> {
                    btnRefresh.setEnabled(true);
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private RoomItem getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= rooms.size()) {
            ThemeManager.showInfo(this, "Vui lòng chọn 1 phòng trong bảng.");
            return null;
        }
        return rooms.get(row);
    }

    private void updateRoomStatus(boolean approve) {
        RoomItem r = getSelected();
        if (r == null) return;
        String label = approve ? "duyệt hiển thị" : "gỡ / từ chối";
        int ok = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn " + label + " phòng #" + r.id() + " (" + r.title() + ")?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) return;

        AsyncHelper.run(
                () -> approve ? adminApi.approveRoom(r.id()) : adminApi.rejectRoom(r.id()),
                updated -> {
                    ThemeManager.showInfo(this, "Đã " + label + " phòng #" + updated.id() + ".");
                    loadRooms();
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }
}
