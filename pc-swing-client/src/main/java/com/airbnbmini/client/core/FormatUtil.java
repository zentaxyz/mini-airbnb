package com.airbnbmini.client.core;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Dinh dang tien VND, ngay thang va nhan tieng Viet cho cac trang thai / loai phong.
 */
public final class FormatUtil {

    private static final NumberFormat VND_FORMAT = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FormatUtil() {}

    public static String vnd(BigDecimal amount) {
        if (amount == null) {
            return "0 ₫";
        }
        return VND_FORMAT.format(amount) + " ₫";
    }

    public static String date(LocalDate date) {
        return date != null ? date.format(DATE_FMT) : "";
    }

    public static String stars(int rating) {
        int clamped = Math.max(0, Math.min(5, rating));
        return "★".repeat(clamped) + "☆".repeat(5 - clamped);
    }

    public static String ratingBadge(double avg, long count) {
        if (count <= 0) {
            return "Mới";
        }
        return String.format(Locale.US, "★ %.1f (%d)", avg, count);
    }

    public static String roomTypeLabel(String type) {
        if (type == null) return "";
        return switch (type) {
            case "PRIVATE_ROOM" -> "Phòng riêng";
            case "APARTMENT" -> "Căn hộ";
            case "HOMESTAY" -> "Homestay";
            case "VILLA" -> "Biệt thự";
            default -> type;
        };
    }

    public static String roomStatusLabel(String status) {
        if (status == null) return "";
        return switch (status) {
            case "PENDING" -> "Chờ duyệt";
            case "APPROVED" -> "Đang hiển thị";
            case "REJECTED" -> "Đã gỡ / Từ chối";
            case "HIDDEN" -> "Đang ẩn";
            default -> status;
        };
    }

    public static String bookingStatusLabel(String status) {
        if (status == null) return "";
        return switch (status) {
            case "PENDING" -> "Chờ chủ nhà duyệt";
            case "CONFIRMED" -> "Đã xác nhận";
            case "REJECTED" -> "Bị từ chối";
            case "CANCELLED" -> "Đã hủy";
            case "COMPLETED" -> "Hoàn thành";
            default -> status;
        };
    }

    /**
     * CellRenderer to mau chu trang thai trong JTable (de nhin hon chu den).
     */
    public static DefaultTableCellRenderer statusCellRenderer(boolean isBooking) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String raw = value != null ? value.toString() : "";
                setText(isBooking ? bookingStatusLabel(raw) : roomStatusLabel(raw));
                setFont(ThemeManager.font(Font.BOLD, 12));
                if (!isSelected) {
                    setForeground(switch (raw) {
                        case "APPROVED", "CONFIRMED", "COMPLETED" -> Color.decode("#008A05");
                        case "PENDING" -> Color.decode("#B45309");
                        case "REJECTED", "CANCELLED" -> Color.decode("#C13515");
                        default -> Color.decode("#6B7280");
                    });
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
    }
}
