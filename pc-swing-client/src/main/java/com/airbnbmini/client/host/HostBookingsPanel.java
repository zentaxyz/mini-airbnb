package com.airbnbmini.client.host;

import com.airbnbmini.client.booking.model.BookingItem;
import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Duyet / Tu choi don khach dat phong cua Chu nha (HOST).
 */
public class HostBookingsPanel extends JPanel {

    private final HostApiService hostApi = new HostApiService();
    private List<BookingItem> bookings = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Mã đơn", "Phòng", "Khách thuê", "SĐT", "Nhận", "Trả", "Khách", "Tổng tiền", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnConfirm = new JButton("✓ Duyệt đơn");
    private final JButton btnReject = new JButton("✕ Từ chối");

    public HostBookingsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        ThemeManager.styleCard(card, 16, 20, 24);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitle = new JLabel("Đơn khách đặt phòng");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 20));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ThemeManager.styleSecondaryButton(btnRefresh);
        ThemeManager.styleDangerButton(btnReject);
        ThemeManager.styleSuccessButton(btnConfirm);
        actions.add(btnRefresh);
        actions.add(btnReject);
        actions.add(btnConfirm);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        ThemeManager.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(8).setCellRenderer(FormatUtil.statusCellRenderer(true));
        table.getColumnModel().getColumn(8).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#EBEBEB")));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadBookings());
        btnConfirm.addActionListener(e -> processSelected(true));
        btnReject.addActionListener(e -> processSelected(false));

        loadBookings();
    }

    public final void loadBookings() {
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                hostApi::getIncomingBookings,
                list -> {
                    btnRefresh.setEnabled(true);
                    this.bookings = list;
                    tableModel.setRowCount(0);
                    for (BookingItem b : list) {
                        tableModel.addRow(new Object[]{
                                "#" + b.id(),
                                b.roomTitle(),
                                b.guestName(),
                                b.guestPhone() != null ? b.guestPhone() : "",
                                FormatUtil.date(b.checkIn()),
                                FormatUtil.date(b.checkOut()),
                                b.numGuests(),
                                FormatUtil.vnd(b.totalPrice()),
                                b.status()
                        });
                    }
                },
                ex -> {
                    btnRefresh.setEnabled(true);
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private void processSelected(boolean approve) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= bookings.size()) {
            ThemeManager.showInfo(this, "Vui lòng chọn 1 đơn đặt phòng trong bảng.");
            return;
        }
        BookingItem b = bookings.get(row);
        if (!"PENDING".equals(b.status())) {
            ThemeManager.showInfo(this, "Chỉ có thể xử lý đơn đang ở trạng thái chờ duyệt.");
            return;
        }
        String actionText = approve ? "duyệt" : "từ chối";
        int ok = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn " + actionText + " đơn #" + b.id() + " của " + b.guestName() + "?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) return;

        AsyncHelper.run(
                () -> approve ? hostApi.confirmBooking(b.id()) : hostApi.rejectBooking(b.id()),
                updated -> {
                    ThemeManager.showInfo(this, "Đã " + actionText + " đơn #" + updated.id() + " thành công.");
                    loadBookings();
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }
}
