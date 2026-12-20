package com.airbnbmini.client.core;

import com.airbnbmini.client.core.model.UploadResult;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

/**
 * Mo hop thoai chon anh tu may tinh (JPG/PNG/WEBP, toi da 5MB) va tai len Backend.
 */
public final class UploadHelper {

    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private UploadHelper() {}

    public static void chooseAndUploadImage(Component parent, JButton triggerBtn, Consumer<String> onUploaded) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn ảnh (JPG, PNG — tối đa 5MB)");
        chooser.setFileFilter(new FileNameExtensionFilter("Ảnh (JPG, PNG)", "jpg", "jpeg", "png"));
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file == null || !file.isFile()) {
            return;
        }
        if (file.length() > MAX_BYTES) {
            ThemeManager.showError(parent, "Ảnh vượt quá dung lượng tối đa 5MB.");
            return;
        }

        String oldText = triggerBtn != null ? triggerBtn.getText() : null;
        if (triggerBtn != null) {
            triggerBtn.setEnabled(false);
            triggerBtn.setText("Đang tải ảnh...");
        }

        AsyncHelper.run(
                () -> ApiClient.getInstance().postMultipart("/api/uploads/image", "file", file, UploadResult.class),
                result -> {
                    if (triggerBtn != null) {
                        triggerBtn.setEnabled(true);
                        triggerBtn.setText(oldText);
                    }
                    if (onUploaded != null) {
                        onUploaded.accept(result.url());
                    }
                },
                ex -> {
                    if (triggerBtn != null) {
                        triggerBtn.setEnabled(true);
                        triggerBtn.setText(oldText);
                    }
                    ThemeManager.showError(parent, ex.getMessage());
                }
        );
    }
}
