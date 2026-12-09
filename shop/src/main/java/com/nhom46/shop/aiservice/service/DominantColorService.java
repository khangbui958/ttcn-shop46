package com.nhom46.shop.aiservice.service;

import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class DominantColorService {

    private static final double MAX_RGB_DISTANCE = Math.sqrt(3.0 * 255.0 * 255.0);

    private static final Map<String, int[]> NAMED_COLORS = Map.ofEntries(
            Map.entry("đen", new int[]{25, 25, 25}),
            Map.entry("black", new int[]{25, 25, 25}),
            Map.entry("trắng", new int[]{245, 245, 245}),
            Map.entry("white", new int[]{245, 245, 245}),
            Map.entry("xám", new int[]{128, 128, 128}),
            Map.entry("gray", new int[]{128, 128, 128}),
            Map.entry("grey", new int[]{128, 128, 128}),
            Map.entry("đỏ", new int[]{200, 40, 40}),
            Map.entry("red", new int[]{200, 40, 40}),
            Map.entry("xanh dương", new int[]{35, 95, 195}),
            Map.entry("xanh da trời", new int[]{75, 145, 225}),
            Map.entry("blue", new int[]{35, 95, 195}),
            Map.entry("xanh navy", new int[]{25, 45, 95}),
            Map.entry("navy", new int[]{25, 45, 95}),
            Map.entry("xanh lá", new int[]{45, 150, 75}),
            Map.entry("xanh rêu", new int[]{75, 100, 60}),
            Map.entry("green", new int[]{45, 150, 75}),
            Map.entry("vàng", new int[]{230, 195, 45}),
            Map.entry("yellow", new int[]{230, 195, 45}),
            Map.entry("cam", new int[]{230, 120, 35}),
            Map.entry("orange", new int[]{230, 120, 35}),
            Map.entry("hồng", new int[]{225, 115, 155}),
            Map.entry("pink", new int[]{225, 115, 155}),
            Map.entry("tím", new int[]{125, 65, 165}),
            Map.entry("purple", new int[]{125, 65, 165}),
            Map.entry("nâu", new int[]{125, 80, 50}),
            Map.entry("brown", new int[]{125, 80, 50}),
            Map.entry("be", new int[]{215, 195, 165}),
            Map.entry("kem", new int[]{235, 225, 200}),
            Map.entry("beige", new int[]{215, 195, 165})
    );

    private static final Map<String, int[]> DISPLAY_PALETTE = Map.ofEntries(
            Map.entry("Đen", new int[]{25, 25, 25}),
            Map.entry("Trắng", new int[]{245, 245, 245}),
            Map.entry("Xám", new int[]{128, 128, 128}),
            Map.entry("Đỏ", new int[]{200, 40, 40}),
            Map.entry("Xanh dương", new int[]{35, 95, 195}),
            Map.entry("Xanh navy", new int[]{25, 45, 95}),
            Map.entry("Xanh lá", new int[]{45, 150, 75}),
            Map.entry("Xanh rêu", new int[]{75, 100, 60}),
            Map.entry("Vàng", new int[]{230, 195, 45}),
            Map.entry("Cam", new int[]{230, 120, 35}),
            Map.entry("Hồng", new int[]{225, 115, 155}),
            Map.entry("Tím", new int[]{125, 65, 165}),
            Map.entry("Nâu", new int[]{125, 80, 50}),
            Map.entry("Be", new int[]{215, 195, 165})
    );

    public int[] extractDominantRgb(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // Lấy vùng trung tâm (60% giữa ảnh) để giảm nhiễu nền xung quanh
        int startX = (int) (width * 0.2);
        int endX = Math.max(startX + 1, (int) (width * 0.8));
        int startY = (int) (height * 0.2);
        int endY = Math.max(startY + 1, (int) (height * 0.8));

        int stepX = Math.max(1, (endX - startX) / 80);
        int stepY = Math.max(1, (endY - startY) / 80);

        Map<Integer, int[]> bucketStats = new HashMap<>();
        Map<Integer, int[]> fallbackStats = new HashMap<>();

        for (int y = startY; y < endY; y += stepY) {
            for (int x = startX; x < endX; x += stepX) {
                int argb = image.getRGB(x, y);
                int alpha = (argb >> 24) & 0xFF;
                if (alpha < 128) {
                    continue;
                }
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                int key = ((r / 32) << 10) | ((g / 32) << 5) | (b / 32);
                accumulate(fallbackStats, key, r, g, b);

                boolean isNearWhiteBackground = r > 242 && g > 242 && b > 242;
                if (!isNearWhiteBackground) {
                    accumulate(bucketStats, key, r, g, b);
                }
            }
        }

        Map<Integer, int[]> target = bucketStats.isEmpty() ? fallbackStats : bucketStats;
        if (target.isEmpty()) {
            return new int[]{128, 128, 128};
        }

        int[] bestBucket = null;
        int maxCount = -1;
        for (int[] stats : target.values()) {
            if (stats[3] > maxCount) {
                maxCount = stats[3];
                bestBucket = stats;
            }
        }

        return new int[]{
                bestBucket[0] / bestBucket[3],
                bestBucket[1] / bestBucket[3],
                bestBucket[2] / bestBucket[3]
        };
    }

    public String toVietnameseColorName(int[] rgb) {
        String bestName = "Xám";
        double minDistance = Double.MAX_VALUE;
        for (Map.Entry<String, int[]> entry : DISPLAY_PALETTE.entrySet()) {
            double dist = euclideanDistance(rgb, entry.getValue());
            if (dist < minDistance) {
                minDistance = dist;
                bestName = entry.getKey();
            }
        }
        return bestName;
    }

    public double calculateColorMatchScore(int[] queryRgb, String productDominantColor) {
        if (queryRgb == null || productDominantColor == null || productDominantColor.isBlank()) {
            return 0.0;
        }
        int[] productRgb = parseColorToRgb(productDominantColor);
        if (productRgb == null) {
            return 0.0;
        }
        double distance = euclideanDistance(queryRgb, productRgb);
        double score = 1.0 - (distance / MAX_RGB_DISTANCE);
        return Math.round(Math.max(0.0, Math.min(1.0, score)) * 100.0) / 100.0;
    }

    public int[] parseColorToRgb(String colorValue) {
        if (colorValue == null || colorValue.isBlank()) {
            return null;
        }
        String normalized = colorValue.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("#") && normalized.length() == 7) {
            try {
                int r = Integer.parseInt(normalized.substring(1, 3), 16);
                int g = Integer.parseInt(normalized.substring(3, 5), 16);
                int b = Integer.parseInt(normalized.substring(5, 7), 16);
                return new int[]{r, g, b};
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (NAMED_COLORS.containsKey(normalized)) {
            return NAMED_COLORS.get(normalized);
        }
        for (Map.Entry<String, int[]> entry : NAMED_COLORS.entrySet()) {
            if (normalized.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private void accumulate(Map<Integer, int[]> map, int key, int r, int g, int b) {
        int[] stats = map.computeIfAbsent(key, k -> new int[4]);
        stats[0] += r;
        stats[1] += g;
        stats[2] += b;
        stats[3] += 1;
    }

    private double euclideanDistance(int[] c1, int[] c2) {
        int dr = c1[0] - c2[0];
        int dg = c1[1] - c2[1];
        int db = c1[2] - c2[2];
        return Math.sqrt(dr * dr + dg * dg + db * db);
    }
}
