package com.airbnbmini.client.booking;

import com.airbnbmini.client.booking.model.BookingItem;
import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.room.RoomDetailDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Lich su dat phong & huy don cua Khach thue (GUEST).
 */
public class MyBookingsPanel extends JPanel {

    private final BookingApiService bookingApi = new BookingApiService();
    private List<BookingItem> bookings = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Mã đơn", "Phòng", "Thành phố", "Nhận phòng", "Trả phòng", "Số đêm", "Khách", "Tổng tiền", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnViewRoom = new JButton("Xem phòng");
    private final JButton btnCancel = new JButton("Hủy đơn đã chọn");

    public MyBookingsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        ThemeManager.styleCard(card, 16, 20, 24);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitle = new JLabel("Lịch sử đặt phòng của tôi");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 20));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ThemeManager.styleSecondaryButton(btnRefresh);
        ThemeManager.styleSecondaryButton(btnViewRoom);
        ThemeManager.styleDangerButton(btnCancel);
        actions.add(btnRefresh);
        actions.add(btnViewRoom);
        actions.add(btnCancel);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        ThemeManager.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(8).setCellRenderer(FormatUtil.statusCellRenderer(true));
        table.getColumnModel().getColumn(8).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#EBEBEB")));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadBookings());
        btnViewRoom.addActionListener(e -> openSelectedRoom());
        btnCancel.addActionListener(e -> cancelSelectedBooking());

        loadBookings();
    }

    public final void loadBookings() {
        btnRefresh.setEnabled(false);
        AsyncHelper.run(
                bookingApi::getMyBookings,
                list -> {
                    btnRefresh.setEnabled(true);
                    this.bookings = list;
                    tableModel.setRowCount(0);
                    for (BookingItem b : list) {
                        tableModel.addRow(new Object[]{
                                "#" + b.id(),
                                b.roomTitle(),
                                b.roomCity(),
                                FormatUtil.date(b.checkIn()),
                                FormatUtil.date(b.checkOut()),
                                b.nights(),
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

    private BookingItem getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= bookings.size()) {
            ThemeManager.showInfo(this, "Vui lòng chọn 1 đơn đặt phòng trong bảng.");
            return null;
        }
        return bookings.get(row);
    }

    private void openSelectedRoom() {
        BookingItem b = getSelected();
        if (b != null) {
            new RoomDetailDialog(SwingUtilities.getWindowAncestor(this), b.roomId(), this::loadBookings).setVisible(true);
        }
    }

    private void cancelSelectedBooking() {
        BookingItem b = getSelected();
        if (b == null) return;
        if (!"PENDING".equals(b.status()) && !"CONFIRMED".equals(b.status())) {
            ThemeManager.showInfo(this, "Chỉ có thể hủy đơn đang chờ duyệt hoặc đã xác nhận.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn hủy đơn #" + b.id() + " (" + b.roomTitle() + ")?",
                "Xác nhận hủy đơn",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) return;

        AsyncHelper.run(
                () -> bookingApi.cancelBooking(b.id()),
                updated -> {
                    ThemeManager.showInfo(this, "Đã hủy đơn #" + updated.id() + " thành công.");
                    loadBookings();
                },
                ex -> ThemeManager.showError(this, ex.getMessage())
        );
    }
}
