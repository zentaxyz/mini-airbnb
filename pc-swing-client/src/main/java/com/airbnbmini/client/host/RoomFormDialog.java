package com.airbnbmini.client.host;

import com.airbnbmini.client.core.AsyncHelper;
import com.airbnbmini.client.core.ImageLoader;
import com.airbnbmini.client.core.ThemeManager;
import com.airbnbmini.client.core.UploadHelper;
import com.airbnbmini.client.room.model.RoomDetail;
import com.airbnbmini.client.room.model.RoomFormPayload;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Hop thoai Them moi hoac Sua phong cho Chu nha (HOST).
 */
public class RoomFormDialog extends JDialog {

    private static final String[] TYPE_CODES = {"APARTMENT", "PRIVATE_ROOM", "HOMESTAY", "VILLA"};
    private static final String[] TYPE_LABELS = {"Căn hộ", "Phòng riêng", "Homestay", "Biệt thự"};

    private final HostApiService hostApi = new HostApiService();
    private final Long editingRoomId;
    private final Runnable onSaved;

    private final JTextField txtTitle = new JTextField();
    private final JComboBox<String> cboType = new JComboBox<>(TYPE_LABELS);
    private final JTextField txtCity = new JTextField();
    private final JTextField txtDistrict = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JTextField txtPrice = new JTextField();
    private final JSpinner spGuests = new JSpinner(new SpinnerNumberModel(2, 1, 50, 1));
    private final JSpinner spBeds = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));
    private final JSpinner spBaths = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JTextField txtAmenities = new JTextField();
    private final JTextField txtThumbnail = new JTextField();
    private final JButton btnUploadThumb = new JButton("Chọn ảnh...");
    private final JLabel lblThumbPreview = new JLabel();
    private final DefaultListModel<String> galleryModel = new DefaultListModel<>();
    private final JList<String> galleryList = new JList<>(galleryModel);
    private final JButton btnAddGallery = new JButton("+ Tải thêm ảnh");
    private final JButton btnRemoveGallery = new JButton("Xóa ảnh chọn");
    private final JTextArea txtDescription = new JTextArea(4, 20);
    private final JButton btnSave = new JButton("Lưu phòng");
    private final JButton btnCancel = new JButton("Hủy");

    public RoomFormDialog(Window owner, RoomDetail existing, Runnable onSaved) {
        super(owner, existing == null ? "Thêm phòng mới" : "Chỉnh sửa phòng #" + existing.id(),
                ModalityType.APPLICATION_MODAL);
        this.editingRoomId = existing != null ? existing.id() : null;
        this.onSaved = onSaved;

        setSize(580, 680);
        setLocationRelativeTo(owner);

        buildUI();
        if (existing != null) {
            fillExisting(existing);
        }
    }

    private void buildUI() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(ThemeManager.BG_WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        ThemeManager.styleInput(txtTitle, "VD: Studio ấm cúng gần Hồ Gươm");
        ThemeManager.styleInput(txtCity, "VD: Hà Nội, Đà Nẵng, TP. Hồ Chí Minh");
        ThemeManager.styleInput(txtDistrict, "VD: Hoàn Kiếm");
        ThemeManager.styleInput(txtAddress, "VD: 24 Hàng Trống, Hoàn Kiếm, Hà Nội");
        ThemeManager.styleInput(txtPrice, "VD: 650000");
        ThemeManager.styleInput(txtAmenities, "VD: Wifi,Điều hòa,Bếp nhỏ,Máy giặt");
        ThemeManager.styleInput(txtThumbnail, "https://picsum.photos/seed/myroom/800/600");

        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setFont(ThemeManager.font(Font.PLAIN, 14));
        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        addRow(form, "Tiêu đề phòng *", txtTitle);

        JPanel rowCityType = new JPanel(new GridLayout(1, 2, 12, 0));
        rowCityType.setOpaque(false);
        rowCityType.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowCityType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        rowCityType.add(wrapField("Loại phòng *", cboType));
        rowCityType.add(wrapField("Thành phố *", txtCity));
        form.add(rowCityType);
        form.add(Box.createVerticalStrut(10));

        JPanel rowDistPrice = new JPanel(new GridLayout(1, 2, 12, 0));
        rowDistPrice.setOpaque(false);
        rowDistPrice.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowDistPrice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        rowDistPrice.add(wrapField("Quận / Huyện", txtDistrict));
        rowDistPrice.add(wrapField("Giá mỗi đêm (VNĐ) *", txtPrice));
        form.add(rowDistPrice);
        form.add(Box.createVerticalStrut(10));

        addRow(form, "Địa chỉ chi tiết *", txtAddress);

        JPanel rowSpecs = new JPanel(new GridLayout(1, 3, 12, 0));
        rowSpecs.setOpaque(false);
        rowSpecs.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowSpecs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowSpecs.add(wrapField("Khách tối đa", spGuests));
        rowSpecs.add(wrapField("Phòng ngủ", spBeds));
        rowSpecs.add(wrapField("Phòng tắm", spBaths));
        form.add(rowSpecs);
        form.add(Box.createVerticalStrut(10));

        addRow(form, "Tiện ích (cách nhau bởi dấu phẩy)", txtAmenities);

        // Anh dai dien + nut upload tu may + xem truoc
        JLabel lblThumb = new JLabel("Ảnh đại diện (dán URL hoặc tải từ máy)");
        lblThumb.setFont(ThemeManager.font(Font.BOLD, 12));
        lblThumb.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel thumbRow = new JPanel(new BorderLayout(8, 0));
        thumbRow.setOpaque(false);
        thumbRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        thumbRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        ThemeManager.styleSecondaryButton(btnUploadThumb);
        lblThumbPreview.setPreferredSize(new Dimension(64, 42));
        lblThumbPreview.setOpaque(true);
        lblThumbPreview.setBackground(Color.decode("#F0F0F0"));
        thumbRow.add(lblThumbPreview, BorderLayout.WEST);
        thumbRow.add(txtThumbnail, BorderLayout.CENTER);
        thumbRow.add(btnUploadThumb, BorderLayout.EAST);

        btnUploadThumb.addActionListener(e -> UploadHelper.chooseAndUploadImage(this, btnUploadThumb, url -> {
            txtThumbnail.setText(url);
            ImageLoader.loadRounded(lblThumbPreview, url, 64, 42, 8);
            if (!galleryModel.contains(url)) {
                galleryModel.add(0, url);
            }
        }));
        txtThumbnail.addActionListener(e -> ImageLoader.loadRounded(lblThumbPreview, txtThumbnail.getText(), 64, 42, 8));

        form.add(lblThumb);
        form.add(Box.createVerticalStrut(4));
        form.add(thumbRow);
        form.add(Box.createVerticalStrut(10));

        // Thu vien anh chi tiet (gallery)
        JPanel galHead = new JPanel(new BorderLayout());
        galHead.setOpaque(false);
        galHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        galHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lblGal = new JLabel("Thư viện ảnh chi tiết (gallery)");
        lblGal.setFont(ThemeManager.font(Font.BOLD, 12));
        JPanel galBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        galBtns.setOpaque(false);
        ThemeManager.styleSecondaryButton(btnAddGallery);
        ThemeManager.styleDangerButton(btnRemoveGallery);
        galBtns.add(btnAddGallery);
        galBtns.add(btnRemoveGallery);
        galHead.add(lblGal, BorderLayout.WEST);
        galHead.add(galBtns, BorderLayout.EAST);

        galleryList.setVisibleRowCount(3);
        galleryList.setFont(ThemeManager.font(Font.PLAIN, 12));
        JScrollPane galScroll = new JScrollPane(galleryList);
        galScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        galScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        btnAddGallery.addActionListener(e -> UploadHelper.chooseAndUploadImage(this, btnAddGallery, url -> {
            galleryModel.addElement(url);
            if (txtThumbnail.getText().isBlank()) {
                txtThumbnail.setText(url);
                ImageLoader.loadRounded(lblThumbPreview, url, 64, 42, 8);
            }
        }));
        btnRemoveGallery.addActionListener(e -> {
            int idx = galleryList.getSelectedIndex();
            if (idx >= 0) galleryModel.remove(idx);
        });

        form.add(galHead);
        form.add(Box.createVerticalStrut(4));
        form.add(galScroll);
        form.add(Box.createVerticalStrut(10));

        JLabel lblDesc = new JLabel("Mô tả chi tiết");
        lblDesc.setFont(ThemeManager.font(Font.BOLD, 12));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblDesc);
        form.add(Box.createVerticalStrut(4));
        form.add(descScroll);
        form.add(Box.createVerticalStrut(16));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        ThemeManager.styleSecondaryButton(btnCancel);
        ThemeManager.stylePrimaryButton(btnSave);
        buttons.add(btnCancel);
        buttons.add(btnSave);
        form.add(buttons);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> submit());

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);
    }

    private void fillExisting(RoomDetail r) {
        txtTitle.setText(r.title());
        for (int i = 0; i < TYPE_CODES.length; i++) {
            if (TYPE_CODES[i].equals(r.roomType())) {
                cboType.setSelectedIndex(i);
                break;
            }
        }
        txtCity.setText(r.city());
        txtDistrict.setText(r.district() != null ? r.district() : "");
        txtAddress.setText(r.address());
        txtPrice.setText(r.pricePerNight() != null ? r.pricePerNight().toPlainString() : "");
        spGuests.setValue(r.maxGuests());
        spBeds.setValue(r.bedrooms());
        spBaths.setValue(r.bathrooms());
        txtAmenities.setText(r.amenities() != null ? String.join(", ", r.amenities()) : "");
        txtThumbnail.setText(r.thumbnailUrl() != null ? r.thumbnailUrl() : "");
        ImageLoader.loadRounded(lblThumbPreview, r.thumbnailUrl(), 64, 42, 8);
        galleryModel.clear();
        if (r.images() != null) {
            for (String url : r.images()) {
                galleryModel.addElement(url);
            }
        }
        txtDescription.setText(r.description() != null ? r.description() : "");
    }

    private void submit() {
        String title = txtTitle.getText().trim();
        String city = txtCity.getText().trim();
        String address = txtAddress.getText().trim();
        if (title.length() < 5 || city.isEmpty() || address.isEmpty()) {
            ThemeManager.showError(this, "Vui lòng nhập đầy đủ Tiêu đề (≥ 5 ký tự), Thành phố và Địa chỉ.");
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(txtPrice.getText().replaceAll("[.,\\s]", ""));
            if (price.compareTo(new BigDecimal("50000")) < 0) {
                ThemeManager.showError(this, "Giá mỗi đêm tối thiểu là 50.000 VNĐ.");
                return;
            }
        } catch (NumberFormatException ex) {
            ThemeManager.showError(this, "Giá mỗi đêm phải là số hợp lệ.");
            return;
        }

        List<String> galleryUrls = new ArrayList<>();
        for (int i = 0; i < galleryModel.size(); i++) {
            galleryUrls.add(galleryModel.get(i));
        }
        String thumb = txtThumbnail.getText().trim();
        if (thumb.isEmpty() && !galleryUrls.isEmpty()) {
            thumb = galleryUrls.get(0);
        }

        RoomFormPayload payload = new RoomFormPayload(
                title,
                txtDescription.getText().trim(),
                TYPE_CODES[cboType.getSelectedIndex()],
                city,
                txtDistrict.getText().trim(),
                address,
                price,
                (Integer) spGuests.getValue(),
                (Integer) spBeds.getValue(),
                (Integer) spBaths.getValue(),
                txtAmenities.getText().trim(),
                thumb,
                galleryUrls
        );

        btnSave.setEnabled(false);
        btnSave.setText("Đang lưu...");
        AsyncHelper.run(
                () -> editingRoomId == null
                        ? hostApi.createRoom(payload)
                        : hostApi.updateRoom(editingRoomId, payload),
                saved -> {
                    ThemeManager.showInfo(this, editingRoomId == null
                            ? "Đã đăng phòng mới thành công! Phòng đang chờ Admin duyệt."
                            : "Đã cập nhật phòng #" + saved.id() + " thành công.");
                    if (onSaved != null) onSaved.run();
                    dispose();
                },
                ex -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Lưu phòng");
                    ThemeManager.showError(this, ex.getMessage());
                }
        );
    }

    private void addRow(JPanel form, String label, JComponent field) {
        JLabel l = new JLabel(label);
        l.setFont(ThemeManager.font(Font.BOLD, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        form.add(l);
        form.add(Box.createVerticalStrut(4));
        form.add(field);
        form.add(Box.createVerticalStrut(10));
    }

    private JPanel wrapField(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(ThemeManager.font(Font.BOLD, 12));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }
}
