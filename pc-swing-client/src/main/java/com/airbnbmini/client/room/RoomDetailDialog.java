package com.airbnbmini.client.room;

import com.airbnbmini.client.booking.BookingApiService;
import com.airbnbmini.client.core.*;
import com.airbnbmini.client.core.model.UserInfo;
import com.airbnbmini.client.review.ReviewApiService;
import com.airbnbmini.client.review.model.ReviewItem;
import com.airbnbmini.client.room.model.RoomDetail;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Hop thoai xem chi tiet phong + gallery anh + form dat phong (cho GUEST).
 */
public class RoomDetailDialog extends JDialog {

    private final RoomApiService roomApi = new RoomApiService();
    private final BookingApiService bookingApi = new BookingApiService();
    private final ReviewApiService reviewApi = new ReviewApiService();
    private final Long roomId;
    private final Runnable onBookedCallback;

    private final JPanel bodyHost = new JPanel(new BorderLayout());
    private int currentImageIndex = 0;
    private int selectedRating = 5;

    public RoomDetailDialog(Window owner, Long roomId, Runnable onBookedCallback) {
        super(owner, "Chi tiết phòng — Airbnb Mini", ModalityType.APPLICATION_MODAL);
        this.roomId = roomId;
        this.onBookedCallback = onBookedCallback;

        setSize(920, 650);
        setMinimumSize(new Dimension(780, 560));
        setLocationRelativeTo(owner);

        bodyHost.setBackground(ThemeManager.BG_WHITE);
        JLabel loading = new JLabel("Đang tải thông tin phòng...", SwingConstants.CENTER);
        loading.setFont(ThemeManager.font(Font.PLAIN, 15));
        loading.setForeground(ThemeManager.TEXT_MUTED);
        bodyHost.add(loading, BorderLayout.CENTER);
        setContentPane(bodyHost);

        loadDetail();
    }

    private void loadDetail() {
        AsyncHelper.run(
                () -> roomApi.getRoomDetail(roomId),
                this::renderDetail,
                ex -> {
                    ThemeManager.showError(this, ex.getMessage());
                    dispose();
                }
        );
    }

    private void renderDetail(RoomDetail room) {
        setTitle(room.title() + " — Airbnb Mini");

        JPanel container = new JPanel(new BorderLayout(24, 18));
        container.setBackground(ThemeManager.BG_WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Tieu de phia tren
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel lblTitle = new JLabel("<html><div style='width:820px;'>" + escape(room.title()) + "</div></html>");
        lblTitle.setFont(ThemeManager.font(Font.BOLD, 24));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        String ratingText = FormatUtil.ratingBadge(room.averageRating(), room.reviewCount());
        JLabel lblAddress = new JLabel(
                ratingText + "  ·  " + FormatUtil.roomTypeLabel(room.roomType()) + "  ·  " + room.address());
        lblAddress.setFont(ThemeManager.font(Font.PLAIN, 14));
        lblAddress.setForeground(ThemeManager.TEXT_MUTED);
        lblAddress.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(lblTitle);
        top.add(Box.createVerticalStrut(4));
        top.add(lblAddress);
        container.add(top, BorderLayout.NORTH);

        // Cot trai: Anh + mo ta + tien ich
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        left.add(buildGallery(room.images()));
        left.add(Box.createVerticalStrut(16));

        String hostPhone = (room.hostPhone() != null && !room.hostPhone().isBlank()) ? " · SĐT: " + room.hostPhone() : "";
        JLabel lblHost = new JLabel("Chủ nhà: " + room.hostName() + hostPhone);
        lblHost.setFont(ThemeManager.font(Font.BOLD, 15));
        lblHost.setForeground(ThemeManager.TEXT_PRIMARY);
        lblHost.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSpecs = new JLabel(
                "Tối đa " + room.maxGuests() + " khách  ·  "
                        + room.bedrooms() + " phòng ngủ  ·  "
                        + room.bathrooms() + " phòng tắm");
        lblSpecs.setFont(ThemeManager.font(Font.PLAIN, 14));
        lblSpecs.setForeground(ThemeManager.TEXT_MUTED);
        lblSpecs.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(lblHost);
        left.add(Box.createVerticalStrut(4));
        left.add(lblSpecs);
        left.add(Box.createVerticalStrut(14));
        left.add(createDivider());
        left.add(Box.createVerticalStrut(14));

        JLabel lblDescHead = new JLabel("Giới thiệu về chỗ ở");
        lblDescHead.setFont(ThemeManager.font(Font.BOLD, 16));
        lblDescHead.setAlignmentX(Component.LEFT_ALIGNMENT);

        String descText = (room.description() != null && !room.description().isBlank())
                ? room.description() : "Chưa có mô tả chi tiết.";
        JLabel lblDesc = new JLabel("<html><div style='width:490px; line-height:1.45;'>"
                + escape(descText).replace("\n", "<br>") + "</div></html>");
        lblDesc.setFont(ThemeManager.font(Font.PLAIN, 14));
        lblDesc.setForeground(ThemeManager.TEXT_PRIMARY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(lblDescHead);
        left.add(Box.createVerticalStrut(8));
        left.add(lblDesc);
        left.add(Box.createVerticalStrut(16));

        if (room.amenities() != null && !room.amenities().isEmpty()) {
            JLabel lblAmenHead = new JLabel("Tiện ích nổi bật");
            lblAmenHead.setFont(ThemeManager.font(Font.BOLD, 16));
            lblAmenHead.setAlignmentX(Component.LEFT_ALIGNMENT);
            left.add(lblAmenHead);
            left.add(Box.createVerticalStrut(8));

            JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            chips.setOpaque(false);
            chips.setAlignmentX(Component.LEFT_ALIGNMENT);
            chips.setMaximumSize(new Dimension(520, 200));
            for (String amenity : room.amenities()) {
                JLabel chip = new JLabel("✓ " + amenity);
                chip.setFont(ThemeManager.font(Font.PLAIN, 13));
                chip.setForeground(ThemeManager.TEXT_PRIMARY);
                chip.setOpaque(true);
                chip.putClientProperty("FlatLaf.style", "background: #F7F7F7; arc: 999;");
                chip.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                chips.add(chip);
            }
            left.add(chips);
        }

        // Phan danh gia & bai review
        left.add(Box.createVerticalStrut(18));
        left.add(createDivider());
        left.add(Box.createVerticalStrut(16));
        left.add(buildReviewsSection(room));

        // Cot phai: Card dat phong
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.setPreferredSize(new Dimension(300, 0));
        rightWrapper.add(buildBookingCard(room), BorderLayout.NORTH);

        container.add(left, BorderLayout.CENTER);
        container.add(rightWrapper, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(container);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        bodyHost.removeAll();
        bodyHost.add(scroll, BorderLayout.CENTER);
        bodyHost.revalidate();
        bodyHost.repaint();
    }

    private JPanel buildReviewsSection(RoomDetail room) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        String heading = room.reviewCount() > 0
                ? String.format("Đánh giá · ★ %.1f (%d bài review)", room.averageRating(), room.reviewCount())
                : "Đánh giá & nhận xét (chưa có bài review)";
        JLabel lblHead = new JLabel(heading);
        lblHead.setFont(ThemeManager.font(Font.BOLD, 16));
        lblHead.setForeground(ThemeManager.TEXT_PRIMARY);
        lblHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(lblHead);
        section.add(Box.createVerticalStrut(10));

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable reloadReviews = () -> AsyncHelper.run(
                () -> reviewApi.listByRoom(room.id()),
                reviews -> renderReviewList(listPanel, lblHead, reviews, () -> {
                    loadDetail();
                    if (onBookedCallback != null) onBookedCallback.run();
                }),
                ex -> {
                    listPanel.removeAll();
                    listPanel.add(new JLabel("Không tải được đánh giá."));
                    listPanel.revalidate();
                    listPanel.repaint();
                }
        );

        if (SessionManager.hasRole("GUEST")) {
            section.add(buildReviewForm(room.id(), () -> {
                loadDetail();
                if (onBookedCallback != null) onBookedCallback.run();
            }));
            section.add(Box.createVerticalStrut(14));
        }

        section.add(listPanel);
        reloadReviews.run();
        return section;
    }

    private JPanel buildReviewForm(Long targetRoomId, Runnable onSubmitted) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(520, 210));
        ThemeManager.styleCard(form, 12, 14, 16);

        JPanel starsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        starsRow.setOpaque(false);
        starsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblPick = new JLabel("Chọn số sao: ");
        lblPick.setFont(ThemeManager.font(Font.BOLD, 13));
        starsRow.add(lblPick);

        selectedRating = 5;
        JButton[] starButtons = new JButton[5];
        Runnable paintStars = () -> {
            for (int i = 0; i < 5; i++) {
                boolean filled = i < selectedRating;
                starButtons[i].setText(filled ? "★" : "☆");
                starButtons[i].setForeground(filled ? Color.decode("#F59E0B") : ThemeManager.TEXT_MUTED);
            }
        };
        for (int i = 0; i < 5; i++) {
            final int starVal = i + 1;
            JButton sb = new JButton("★");
            sb.setFont(ThemeManager.font(Font.BOLD, 20));
            sb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            sb.putClientProperty("FlatLaf.style",
                    "background: null; hoverBackground: #F7F7F7; borderWidth: 0; focusWidth: 0; margin: 0,4,0,4;");
            sb.addActionListener(e -> {
                selectedRating = starVal;
                paintStars.run();
            });
            starButtons[i] = sb;
            starsRow.add(sb);
        }
        paintStars.run();

        JTextArea txtComment = new JTextArea(3, 20);
        txtComment.setLineWrap(true);
        txtComment.setWrapStyleWord(true);
        txtComment.setFont(ThemeManager.font(Font.PLAIN, 13));
        txtComment.putClientProperty("FlatLaf.placeholderText", "Chia sẻ trải nghiệm ở của bạn (tối thiểu 5 ký tự)...");
        JScrollPane commentScroll = new JScrollPane(txtComment);
        commentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        commentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblHint = new JLabel("Chỉ khách đã có đơn xác nhận/hoàn thành mới gửi được.");
        lblHint.setFont(ThemeManager.font(Font.PLAIN, 11));
        lblHint.setForeground(ThemeManager.TEXT_MUTED);
        JButton btnSubmit = new JButton("Gửi đánh giá");
        ThemeManager.stylePrimaryButton(btnSubmit);
        footer.add(lblHint, BorderLayout.CENTER);
        footer.add(btnSubmit, BorderLayout.EAST);

        btnSubmit.addActionListener(e -> {
            String comment = txtComment.getText().trim();
            if (comment.length() < 5) {
                ThemeManager.showError(this, "Nhận xét phải có ít nhất 5 ký tự.");
                return;
            }
            btnSubmit.setEnabled(false);
            btnSubmit.setText("Đang gửi...");
            AsyncHelper.run(
                    () -> reviewApi.createReview(targetRoomId, selectedRating, comment),
                    created -> {
                        ThemeManager.showInfo(this, "Cảm ơn bạn đã gửi đánh giá!");
                        if (onSubmitted != null) onSubmitted.run();
                    },
                    ex -> {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText("Gửi đánh giá");
                        ThemeManager.showError(this, ex.getMessage());
                    }
            );
        });

        form.add(starsRow);
        form.add(Box.createVerticalStrut(6));
        form.add(commentScroll);
        form.add(Box.createVerticalStrut(8));
        form.add(footer);
        return form;
    }

    private void renderReviewList(JPanel listPanel, JLabel lblHead, List<ReviewItem> reviews, Runnable onDeleted) {
        listPanel.removeAll();
        if (reviews.isEmpty()) {
            JLabel empty = new JLabel("Chưa có bài đánh giá nào cho phòng này.");
            empty.setFont(ThemeManager.font(Font.ITALIC, 13));
            empty.setForeground(ThemeManager.TEXT_MUTED);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            double avg = reviews.stream().mapToInt(ReviewItem::rating).average().orElse(0.0);
            lblHead.setText(String.format("Đánh giá · ★ %.1f (%d bài review)", avg, reviews.size()));
            UserInfo me = SessionManager.getCurrentUser();

            for (ReviewItem rv : reviews) {
                JPanel item = new JPanel(new BorderLayout(10, 6));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setMaximumSize(new Dimension(520, 200));
                ThemeManager.styleCard(item, 12, 12, 14);

                JLabel lblAv = new JLabel();
                lblAv.setPreferredSize(new Dimension(36, 36));
                ImageLoader.loadCircle(lblAv, rv.userAvatarUrl(), 36);

                JPanel topLine = new JPanel(new BorderLayout(8, 0));
                topLine.setOpaque(false);
                String dateStr = rv.createdAt() != null ? FormatUtil.date(rv.createdAt().toLocalDate()) : "";
                JLabel lblAuthor = new JLabel(
                        "<html><b>" + escape(rv.userName()) + "</b>  "
                                + "<span style='color:#F59E0B;'>" + FormatUtil.stars(rv.rating()) + "</span>  "
                                + "<span style='color:#717171; font-size:11px;'>" + dateStr + "</span></html>");
                topLine.add(lblAuthor, BorderLayout.CENTER);

                boolean canDelete = me != null && (me.id().equals(rv.userId()) || "ADMIN".equals(me.role()));
                if (canDelete) {
                    JButton btnDel = new JButton("Xóa");
                    ThemeManager.styleLinkButton(btnDel);
                    btnDel.setFont(ThemeManager.font(Font.BOLD, 12));
                    btnDel.addActionListener(e -> {
                        int ok = JOptionPane.showConfirmDialog(this, "Xóa bài đánh giá này?",
                                "Xác nhận", JOptionPane.YES_NO_OPTION);
                        if (ok != JOptionPane.YES_OPTION) return;
                        AsyncHelper.run(
                                () -> { reviewApi.deleteReview(rv.id()); return null; },
                                unused -> { if (onDeleted != null) onDeleted.run(); },
                                ex -> ThemeManager.showError(this, ex.getMessage())
                        );
                    });
                    topLine.add(btnDel, BorderLayout.EAST);
                }

                JLabel lblComment = new JLabel("<html><div style='width:420px;'>"
                        + escape(rv.comment()).replace("\n", "<br>") + "</div></html>");
                lblComment.setFont(ThemeManager.font(Font.PLAIN, 13));
                lblComment.setForeground(ThemeManager.TEXT_PRIMARY);

                JPanel textCol = new JPanel(new BorderLayout(0, 4));
                textCol.setOpaque(false);
                textCol.add(topLine, BorderLayout.NORTH);
                textCol.add(lblComment, BorderLayout.CENTER);

                item.add(lblAv, BorderLayout.WEST);
                item.add(textCol, BorderLayout.CENTER);

                listPanel.add(item);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildGallery(List<String> images) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(520, 320));

        JLabel lblPhoto = new JLabel();
        lblPhoto.setOpaque(true);
        lblPhoto.setBackground(Color.decode("#F0F0F0"));
        String firstUrl = (images != null && !images.isEmpty()) ? images.get(0) : null;
        ImageLoader.loadRounded(lblPhoto, firstUrl, 510, 275, 14);
        panel.add(lblPhoto, BorderLayout.CENTER);

        if (images != null && images.size() > 1) {
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            controls.setOpaque(false);
            JButton btnPrev = new JButton("◀ Ảnh trước");
            JButton btnNext = new JButton("Ảnh sau ▶");
            JLabel lblCount = new JLabel("1 / " + images.size());
            lblCount.setFont(ThemeManager.font(Font.BOLD, 12));
            lblCount.setForeground(ThemeManager.TEXT_MUTED);
            ThemeManager.styleSecondaryButton(btnPrev);
            ThemeManager.styleSecondaryButton(btnNext);

            btnPrev.addActionListener(e -> {
                currentImageIndex = (currentImageIndex - 1 + images.size()) % images.size();
                lblCount.setText((currentImageIndex + 1) + " / " + images.size());
                ImageLoader.loadRounded(lblPhoto, images.get(currentImageIndex), 510, 275, 14);
            });
            btnNext.addActionListener(e -> {
                currentImageIndex = (currentImageIndex + 1) % images.size();
                lblCount.setText((currentImageIndex + 1) + " / " + images.size());
                ImageLoader.loadRounded(lblPhoto, images.get(currentImageIndex), 510, 275, 14);
            });

            controls.add(btnPrev);
            controls.add(lblCount);
            controls.add(btnNext);
            panel.add(controls, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel buildBookingCard(RoomDetail room) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        ThemeManager.styleCard(card, 16, 20, 20);

        JLabel lblPrice = new JLabel(
                "<html><span style='font-size:18px; font-weight:bold;'>" + FormatUtil.vnd(room.pricePerNight())
                        + "</span> <span style='color:#717171;'>/ đêm</span></html>");
        lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPrice);
        card.add(Box.createVerticalStrut(14));

        if (!SessionManager.hasRole("GUEST")) {
            JLabel lblInfo = new JLabel("<html><div style='width:240px; color:#717171;'>"
                    + "Trạng thái: <b>" + FormatUtil.roomStatusLabel(room.status()) + "</b><br><br>"
                    + "Chỉ tài khoản <b>Khách thuê (GUEST)</b> mới có thể đặt phòng.</div></html>");
            lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblInfo);
            card.add(Box.createVerticalStrut(14));
            JButton btnClose = new JButton("Đóng");
            btnClose.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnClose.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            ThemeManager.styleSecondaryButton(btnClose);
            btnClose.addActionListener(e -> dispose());
            card.add(btnClose);
            return card;
        }

        Date defaultIn = datePlusDays(1);
        Date defaultOut = datePlusDays(3);

        JSpinner spCheckIn = createDateSpinner(defaultIn);
        JSpinner spCheckOut = createDateSpinner(defaultOut);
        JSpinner spGuests = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, room.maxGuests()), 1));
        spGuests.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        spGuests.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNote = new JTextField();
        ThemeManager.styleInput(txtNote, "VD: Nhận phòng lúc 14h");
        txtNote.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSummary = new JLabel();
        lblSummary.setFont(ThemeManager.font(Font.BOLD, 14));
        lblSummary.setForeground(ThemeManager.TEXT_PRIMARY);
        lblSummary.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblError = new JLabel(" ");
        lblError.setFont(ThemeManager.font(Font.PLAIN, 12));
        lblError.setForeground(ThemeManager.WARNING);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable updateTotal = () -> {
            LocalDate in = toLocalDate((Date) spCheckIn.getValue());
            LocalDate out = toLocalDate((Date) spCheckOut.getValue());
            long nights = ChronoUnit.DAYS.between(in, out);
            if (nights <= 0) {
                lblSummary.setText("<html><span style='color:#C13515;'>Ngày trả phải sau ngày nhận</span></html>");
            } else {
                BigDecimal total = room.pricePerNight().multiply(BigDecimal.valueOf(nights));
                lblSummary.setText("<html>" + nights + " đêm × " + FormatUtil.vnd(room.pricePerNight())
                        + "<br>Tổng: <span style='color:#FF5A5F; font-size:15px;'>" + FormatUtil.vnd(total)
                        + "</span></html>");
            }
        };
        spCheckIn.addChangeListener(e -> updateTotal.run());
        spCheckOut.addChangeListener(e -> updateTotal.run());
        updateTotal.run();

        JButton btnBook = new JButton("Đặt phòng ngay");
        btnBook.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBook.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        ThemeManager.stylePrimaryButton(btnBook);

        btnBook.addActionListener(e -> {
            lblError.setText(" ");
            LocalDate in = toLocalDate((Date) spCheckIn.getValue());
            LocalDate out = toLocalDate((Date) spCheckOut.getValue());
            int guests = (Integer) spGuests.getValue();

            if (in.isBefore(LocalDate.now())) {
                lblError.setText("Ngày nhận phải từ hôm nay trở đi.");
                return;
            }
            if (!out.isAfter(in)) {
                lblError.setText("Ngày trả phải sau ngày nhận.");
                return;
            }

            btnBook.setEnabled(false);
            btnBook.setText("Đang gửi yêu cầu...");
            AsyncHelper.run(
                    () -> bookingApi.createBooking(room.id(), in, out, guests, txtNote.getText()),
                    booking -> {
                        ThemeManager.showInfo(this,
                                "Đặt phòng thành công! Mã đơn #" + booking.id()
                                        + "\nTổng tiền: " + FormatUtil.vnd(booking.totalPrice())
                                        + "\nTrạng thái: Chờ chủ nhà duyệt.");
                        if (onBookedCallback != null) {
                            onBookedCallback.run();
                        }
                        dispose();
                    },
                    ex -> {
                        btnBook.setEnabled(true);
                        btnBook.setText("Đặt phòng ngay");
                        lblError.setText("<html><div style='width:240px;'>" + escape(ex.getMessage()) + "</div></html>");
                    }
            );
        });

        card.add(fieldLabel("Ngày nhận phòng"));
        card.add(Box.createVerticalStrut(4));
        card.add(spCheckIn);
        card.add(Box.createVerticalStrut(10));
        card.add(fieldLabel("Ngày trả phòng"));
        card.add(Box.createVerticalStrut(4));
        card.add(spCheckOut);
        card.add(Box.createVerticalStrut(10));
        card.add(fieldLabel("Số khách (tối đa " + room.maxGuests() + ")"));
        card.add(Box.createVerticalStrut(4));
        card.add(spGuests);
        card.add(Box.createVerticalStrut(10));
        card.add(fieldLabel("Ghi chú cho chủ nhà"));
        card.add(Box.createVerticalStrut(4));
        card.add(txtNote);
        card.add(Box.createVerticalStrut(14));
        card.add(createDivider());
        card.add(Box.createVerticalStrut(12));
        card.add(lblSummary);
        card.add(Box.createVerticalStrut(8));
        card.add(lblError);
        card.add(Box.createVerticalStrut(10));
        card.add(btnBook);

        return card;
    }

    private JSpinner createDateSpinner(Date initial) {
        SpinnerDateModel model = new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        spinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        return spinner;
    }

    private Date datePlusDays(int days) {
        return Date.from(LocalDate.now().plusDays(days).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(ThemeManager.font(Font.BOLD, 12));
        l.setForeground(ThemeManager.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(Color.decode("#EBEBEB"));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
