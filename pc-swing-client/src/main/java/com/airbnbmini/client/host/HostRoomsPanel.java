package com.airbnbmini.client.host;

import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.room.RoomApiService;
import com.airbnbmini.client.room.model.RoomItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Quan ly phong cua Chu nha (HOST): Them, Sua, An/Hien.
 */
public class HostRoomsPanel extends JPanel {

    private final HostApiService hostApi = new HostApiService();
    private final RoomApiService roomApi = new RoomApiService();
    private List<RoomItem> rooms = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Tiêu đề", "Loại", "Thành phố", "Giá / đêm", "Khách", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnAdd = new JButton("+ Thêm phòng mới");
    private final JButton btnEdit = new JButton("Sửa phòng");
    private final JButton btnToggle = new JButton("Ẩn / Hiện");

    public HostRoomsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        ThemeManager.styleCard(card, 16, 20, 24);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitle = new JLabel("Phòng cho thuê của tôi");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 20));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ThemeManager.styleSecondaryButton(btnRefresh);
        ThemeManager.styleSecondaryButton(btnToggle);
        ThemeManager.styleSecondaryButton(btnEdit);
        ThemeManager.stylePrimaryButton(btnAdd);
        actions.add(btnRefresh);
        actions.add(btnToggle);
        actions.add(btnEdit);
        actions.add(btnAdd);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        ThemeManager.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(6).setCellRenderer(FormatUtil.statusCellRenderer(false));
        table.getColumnModel().getColumn(6).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#EBEBEB")));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadRooms());
        btnAdd.addActionListener(e ->
                new RoomFormDialog(SwingUtilities.getWindowAncestor(this), null, this::loadRooms).setVisible(true));
        btnEdit.addActionListener(e -> editSelected());
        btnToggle.addActionListener(e -> toggleSelected());

        loadRooms();
    }

    public final void loadRooms() {
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                hostApi::getMyRooms,
                list -> {
                    btnRefresh.setEnabled(true);
                    this.rooms = list;
                    tableModel.setRowCount(0);
                    for (RoomItem r : list) {
                        tableModel.addRow(new Object[]{
                                "#" + r.id(),
                                r.title(),
                                FormatUtil.roomTypeLabel(r.roomType()),
                                r.city(),
                                FormatUtil.vnd(r.pricePerNight()),
                                r.maxGuests(),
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

    private void editSelected() {
        RoomItem selected = getSelected();
        if (selected == null) return;
        AsyncHelper.run(
                () -> roomApi.getRoomDetail(selected.id()),
                detail -> new RoomFormDialog(
                        SwingUtilities.getWindowAncestor(this), detail, this::loadRooms).setVisible(true),
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }

    private void toggleSelected() {
        RoomItem selected = getSelected();
        if (selected == null) return;
        AsyncHelper.run(
                () -> hostApi.toggleVisibility(selected.id()),
                updated -> {
                    ThemeManager.showInfo(this,
                            "Đã chuyển trạng thái phòng #" + updated.id() + " sang: "
                                    + FormatUtil.roomStatusLabel(updated.status()));
                    loadRooms();
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }
}
