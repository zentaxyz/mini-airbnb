package com.airbnbmini.client.room;

import com.airbnbmini.client.core.FormatUtil;
import com.airbnbmini.client.core.ImageLoader;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.room.model.RoomItem;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * The phong dang Card UI phong cach Airbnb (tai su dung trong HomePanel).
 */
public class RoomCardPanel extends JPanel {

    private static final String NORMAL_STYLE =
            "background: #FFFFFF; arc: 16; border: 12,12,14,12,#E6E6E6,1,16;";
    private static final String HOVER_STYLE =
            "background: #FFFFFF; arc: 16; border: 12,12,14,12,#FF5A5F,2,16;";

    public RoomCardPanel(RoomItem room, Consumer<RoomItem> onClick) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ThemeManager.BG_WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(290, 320));
        putClientProperty(FlatClientProperties.STYLE, NORMAL_STYLE);

        // Anh dai dien bo goc
        JLabel lblImage = new JLabel();
        lblImage.setOpaque(true);
        lblImage.setBackground(Color.decode("#F0F0F0"));
        lblImage.setForeground(ThemeManager.TEXT_MUTED);
        lblImage.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblImage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblImage.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));
        ImageLoader.loadRounded(lblImage, room.thumbnailUrl(), 310, 175, 12);

        // Dong loai phong + thanh pho (trai) va sao danh gia (phai)
        JPanel metaRow = new JPanel(new BorderLayout(8, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel lblMeta = new JLabel(FormatUtil.roomTypeLabel(room.roomType()) + " · " + room.city());
        lblMeta.setFont(ThemeManager.font(Font.BOLD, 12));
        lblMeta.setForeground(ThemeManager.ACCENT);

        JLabel lblRating = new JLabel(FormatUtil.ratingBadge(room.averageRating(), room.reviewCount()));
        lblRating.setFont(ThemeManager.font(Font.BOLD, 12));
        lblRating.setForeground(room.reviewCount() > 0 ? Color.decode("#222222") : ThemeManager.TEXT_MUTED);

        metaRow.add(lblMeta, BorderLayout.WEST);
        metaRow.add(lblRating, BorderLayout.EAST);

        // Tieu de phong
        JLabel lblTitle = new JLabel(
                "<html><div style='width:240px;'>" + escapeHtml(room.title()) + "</div></html>");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 15));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Thong so
        String districtPart = (room.district() != null && !room.district().isBlank()) ? room.district() + " · " : "";
        JLabel lblSpecs = new JLabel(districtPart + room.maxGuests() + " khách · " + room.bedrooms() + " PN · " + room.bathrooms() + " PT");
        lblSpecs.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblSpecs.setForeground(ThemeManager.TEXT_MUTED);
        lblSpecs.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Gia moi dem
        JLabel lblPrice = new JLabel(
                "<html><b>" + FormatUtil.vnd(room.pricePerNight())
                        + "</b> <span style='color:#717171; font-weight:normal;'>/ đêm</span></html>");
        lblPrice.setFont(ThemeManager.font(Font.PLAIN, 15));
        lblPrice.setForeground(ThemeManager.TEXT_PRIMARY);
        lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(lblImage);
        add(Box.createVerticalStrut(10));
        add(metaRow);
        add(Box.createVerticalStrut(4));
        add(lblTitle);
        add(Box.createVerticalStrut(6));
        add(lblSpecs);
        add(Box.createVerticalGlue());
        add(Box.createVerticalStrut(8));
        add(lblPrice);

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                putClientProperty(FlatClientProperties.STYLE, HOVER_STYLE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), RoomCardPanel.this);
                if (!contains(p)) {
                    putClientProperty(FlatClientProperties.STYLE, NORMAL_STYLE);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) {
                    onClick.accept(room);
                }
            }
        };
        addMouseListener(adapter);
        for (Component child : getComponents()) {
            child.addMouseListener(adapter);
        }
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
