package com.airbnbmini.client.room;

import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.room.model.RoomItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.util.List;

/**
 * Man hinh Kham pha phong (Khach thue): thanh tim kiem/loc + luoi the RoomCardPanel.
 */
public class HomePanel extends JPanel {

    private final RoomApiService roomApi = new RoomApiService();

    private final JTextField txtKeyword = new JTextField(14);
    private final JComboBox<String> cboCity = new JComboBox<>(new String[]{"Tất cả thành phố"});
    private final JComboBox<String> cboType = new JComboBox<>(new String[]{
            "Tất cả loại", "Phòng riêng", "Căn hộ", "Homestay", "Biệt thự"
    });
    private final JTextField txtMinPrice = new JTextField(8);
    private final JTextField txtMaxPrice = new JTextField(8);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnReset = new JButton("Đặt lại");

    private final JLabel lblStatus = new JLabel("Đang tải danh sách phòng...");
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
    private final JPanel gridHost = new JPanel(new BorderLayout());

    public HomePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(ThemeManager.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        add(buildFilterBar(), BorderLayout.NORTH);
        add(buildGridArea(), BorderLayout.CENTER);

        loadCities();
        loadRooms();
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        ThemeManager.styleCard(bar, 16, 10, 14);

        ThemeManager.styleInput(txtKeyword, "Tìm tên phòng, quận...");
        ThemeManager.styleInput(txtMinPrice, "Giá từ (VNĐ)");
        ThemeManager.styleInput(txtMaxPrice, "Giá đến (VNĐ)");
        txtKeyword.setPreferredSize(new Dimension(200, 40));
        txtMinPrice.setPreferredSize(new Dimension(120, 40));
        txtMaxPrice.setPreferredSize(new Dimension(120, 40));
        cboCity.setPreferredSize(new Dimension(155, 40));
        cboType.setPreferredSize(new Dimension(130, 40));

        ThemeManager.stylePrimaryButton(btnSearch);
        ThemeManager.styleSecondaryButton(btnReset);

        btnSearch.addActionListener(e -> loadRooms());
        txtKeyword.addActionListener(e -> loadRooms());
        btnReset.addActionListener(e -> {
            txtKeyword.setText("");
            cboCity.setSelectedIndex(0);
            cboType.setSelectedIndex(0);
            txtMinPrice.setText("");
            txtMaxPrice.setText("");
            loadRooms();
        });

        bar.add(txtKeyword);
        bar.add(cboCity);
        bar.add(cboType);
        bar.add(txtMinPrice);
        bar.add(txtMaxPrice);
        bar.add(btnSearch);
        bar.add(btnReset);

        return bar;
    }

    private JPanel buildGridArea() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);

        lblStatus.setFont(ThemeManager.font(Font.BOLD, 14));
        lblStatus.setForeground(ThemeManager.TEXT_MUTED);
        wrapper.add(lblStatus, BorderLayout.NORTH);

        gridPanel.setOpaque(false);
        gridHost.setOpaque(false);
        gridHost.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridHost);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(ThemeManager.BG_LIGHT);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        // Tu dong doi so cot (2 / 3 / 4) theo chieu rong cua so
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = scroll.getViewport().getWidth();
                int cols = w >= 1320 ? 4 : (w >= 920 ? 3 : 2);
                GridLayout gl = (GridLayout) gridPanel.getLayout();
                if (gl.getColumns() != cols) {
                    gl.setColumns(cols);
                    gridPanel.revalidate();
                }
            }
        });

        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private void loadCities() {
        AsyncHelper.run(
                roomApi::getCities,
                cities -> {
                    cboCity.removeAllItems();
                    cboCity.addItem("Tất cả thành phố");
                    for (String c : cities) {
                        cboCity.addItem(c);
                    }
                },
                ignored -> {}
        );
    }

    public final void loadRooms() {
        String keyword = txtKeyword.getText();
        String city = cboCity.getSelectedIndex() > 0 ? (String) cboCity.getSelectedItem() : null;
        String roomType = switch (cboType.getSelectedIndex()) {
            case 1 -> "PRIVATE_ROOM";
            case 2 -> "APARTMENT";
            case 3 -> "HOMESTAY";
            case 4 -> "VILLA";
            default -> null;
        };

        BigDecimal minPrice;
        BigDecimal maxPrice;
        try {
            minPrice = parsePrice(txtMinPrice.getText());
            maxPrice = parsePrice(txtMaxPrice.getText());
        } catch (NumberFormatException ex) {
            ThemeManager.showError(this, "Giá lọc phải là số nguyên (VD: 500000).");
            return;
        }

        lblStatus.setText("Đang tìm phòng...");
        btnSearch.setEnabled(false);

        AsyncHelper.run(
                () -> roomApi.searchRooms(city, keyword, roomType, minPrice, maxPrice, null),
                rooms -> {
                    btnSearch.setEnabled(true);
                    renderRooms(rooms);
                },
                ex -> {
                    btnSearch.setEnabled(true);
                    lblStatus.setText("Không tải được danh sách phòng.");
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private void renderRooms(List<RoomItem> rooms) {
        gridPanel.removeAll();
        if (rooms.isEmpty()) {
            lblStatus.setText("Không tìm thấy phòng phù hợp.");
        } else {
            lblStatus.setText("Tìm thấy " + rooms.size() + " chỗ ở sẵn sàng đặt");
            for (RoomItem room : rooms) {
                RoomCardPanel card = new RoomCardPanel(room, clicked -> {
                    Window owner = SwingUtilities.getWindowAncestor(this);
                    new RoomDetailDialog(owner, clicked.id(), this::loadRooms).setVisible(true);
                });
                gridPanel.add(card);
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private BigDecimal parsePrice(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String digits = raw.replaceAll("[.,\\s]", "");
        return new BigDecimal(digits);
    }
}
