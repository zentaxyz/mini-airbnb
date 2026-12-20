package com.airbnbmini.client.core;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tai anh tu URL o luong nen (kem cache trong RAM) va crop giua + bo goc mem mai.
 */
public final class ImageLoader {

    private static final int MAX_CACHE_ENTRIES = 60;
    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "img-loader");
        t.setDaemon(true);
        return t;
    });

    private ImageLoader() {}

    public static void loadCircle(JLabel target, String url, int size) {
        loadRounded(target, url, size, size, size);
    }

    public static void loadRounded(JLabel target, String url, int width, int height, int arc) {
        target.setHorizontalAlignment(SwingConstants.CENTER);
        target.setVerticalAlignment(SwingConstants.CENTER);
        target.setPreferredSize(new Dimension(width, height));

        if (url == null || url.isBlank()) {
            target.setIcon(null);
            target.setText(width <= 48 ? "👤" : "Chưa có ảnh");
            return;
        }

        String resolvedUrl = ApiClient.getInstance().resolveUrl(url);
        String cacheKey = resolvedUrl + "|" + width + "x" + height + "|" + arc;
        ImageIcon cached = CACHE.get(cacheKey);
        if (cached != null) {
            target.setText(null);
            target.setIcon(cached);
            return;
        }

        target.putClientProperty("loadingUrl", cacheKey);
        target.setIcon(null);
        target.setText(width <= 48 ? "…" : "Đang tải ảnh...");

        POOL.submit(() -> {
            try {
                BufferedImage original = ImageIO.read(URI.create(resolvedUrl).toURL());
                if (original == null) {
                    showFallback(target, cacheKey, "Không tải được ảnh");
                    return;
                }
                BufferedImage processed = centerCropAndRound(original, width, height, arc);
                ImageIcon icon = new ImageIcon(processed);
                if (CACHE.size() >= MAX_CACHE_ENTRIES) {
                    CACHE.clear();
                }
                CACHE.put(cacheKey, icon);

                SwingUtilities.invokeLater(() -> {
                    if (cacheKey.equals(target.getClientProperty("loadingUrl"))) {
                        target.setText(null);
                        target.setIcon(icon);
                    }
                });
            } catch (Exception e) {
                showFallback(target, cacheKey, "Không tải được ảnh");
            }
        });
    }

    private static void showFallback(JLabel target, String cacheKey, String message) {
        SwingUtilities.invokeLater(() -> {
            if (cacheKey.equals(target.getClientProperty("loadingUrl"))) {
                target.setIcon(null);
                target.setText(message);
            }
        });
    }

    private static BufferedImage centerCropAndRound(BufferedImage src, int targetW, int targetH, int arc) {
        double srcRatio = (double) src.getWidth() / src.getHeight();
        double targetRatio = (double) targetW / targetH;
        int cropW = src.getWidth();
        int cropH = src.getHeight();
        int cropX = 0;
        int cropY = 0;

        if (srcRatio > targetRatio) {
            cropW = (int) Math.round(src.getHeight() * targetRatio);
            cropX = (src.getWidth() - cropW) / 2;
        } else {
            cropH = (int) Math.round(src.getWidth() / targetRatio);
            cropY = (src.getHeight() - cropH) / 2;
        }

        BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new RoundRectangle2D.Float(0, 0, targetW, targetH, arc, arc));
        g2.drawImage(src, 0, 0, targetW, targetH, cropX, cropY, cropX + cropW, cropY + cropH, null);
        g2.dispose();
        return out;
    }
}
