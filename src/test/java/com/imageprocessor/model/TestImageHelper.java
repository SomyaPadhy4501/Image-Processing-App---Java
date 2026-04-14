package com.imageprocessor.model;

import java.awt.image.BufferedImage;

/**
 * Utility methods for creating test images.
 */
public class TestImageHelper {

    /**
     * Creates a solid-color test image.
     */
    public static ImageModel createSolidImage(int width, int height, int r, int g, int b) {
        ImageModel model = new ImageModel(width, height);
        Pixel pixel = new Pixel(r, g, b);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                model.setPixel(x, y, pixel);
            }
        }
        return model;
    }

    /**
     * Creates a gradient test image (left=black, right=white).
     */
    public static ImageModel createGradientImage(int width, int height) {
        ImageModel model = new ImageModel(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int value = (int) (255.0 * x / (width - 1));
                model.setPixel(x, y, new Pixel(value, value, value));
            }
        }
        return model;
    }

    /**
     * Creates a checkerboard pattern.
     */
    public static ImageModel createCheckerboard(int width, int height, int tileSize) {
        ImageModel model = new ImageModel(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean white = ((x / tileSize) + (y / tileSize)) % 2 == 0;
                model.setPixel(x, y, new Pixel(white ? 255 : 0, white ? 255 : 0, white ? 255 : 0));
            }
        }
        return model;
    }

    /**
     * Creates a colorful test image with distinct RGB regions.
     */
    public static ImageModel createColorTestImage(int width, int height) {
        ImageModel model = new ImageModel(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = (x * 255) / Math.max(1, width - 1);
                int g = (y * 255) / Math.max(1, height - 1);
                int b = 128;
                model.setPixel(x, y, new Pixel(r, g, b));
            }
        }
        return model;
    }

    /**
     * Creates a 1x1 image with a specific color.
     */
    public static ImageModel createSinglePixel(int r, int g, int b) {
        return createSolidImage(1, 1, r, g, b);
    }

    /**
     * Creates a 3x3 image with known pixel values for testing operations.
     */
    public static ImageModel create3x3TestImage() {
        ImageModel model = new ImageModel(3, 3);
        int[][] values = {
                {10, 20, 30}, {40, 50, 60}, {70, 80, 90},
                {100, 110, 120}, {130, 140, 150}, {160, 170, 180},
                {190, 200, 210}, {220, 230, 240}, {250, 245, 235}
        };
        int idx = 0;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                model.setPixel(x, y, new Pixel(values[idx][0], values[idx][1], values[idx][2]));
                idx++;
            }
        }
        return model;
    }
}
