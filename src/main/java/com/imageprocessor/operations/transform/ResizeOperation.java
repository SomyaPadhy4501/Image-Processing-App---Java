package com.imageprocessor.operations.transform;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Resizes an image to new dimensions using bilinear interpolation.
 */
public class ResizeOperation implements ImageOperation {

    private final int newWidth;
    private final int newHeight;

    /**
     * @param newWidth  The target width
     * @param newHeight The target height
     */
    public ResizeOperation(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int srcWidth = source.getWidth();
        int srcHeight = source.getHeight();
        ImageModel result = new ImageModel(newWidth, newHeight);

        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                // Map destination pixel to source coordinates
                double srcX = (double) x * (srcWidth - 1) / (newWidth - 1);
                double srcY = (double) y * (srcHeight - 1) / (newHeight - 1);

                // Handle edge case where newWidth or newHeight is 1
                if (newWidth == 1) srcX = 0;
                if (newHeight == 1) srcY = 0;

                // Bilinear interpolation
                int x0 = (int) Math.floor(srcX);
                int y0 = (int) Math.floor(srcY);
                int x1 = Math.min(x0 + 1, srcWidth - 1);
                int y1 = Math.min(y0 + 1, srcHeight - 1);

                double xFrac = srcX - x0;
                double yFrac = srcY - y0;

                Pixel p00 = source.getPixel(x0, y0);
                Pixel p10 = source.getPixel(x1, y0);
                Pixel p01 = source.getPixel(x0, y1);
                Pixel p11 = source.getPixel(x1, y1);

                int r = bilinear(p00.getR(), p10.getR(), p01.getR(), p11.getR(), xFrac, yFrac);
                int g = bilinear(p00.getG(), p10.getG(), p01.getG(), p11.getG(), xFrac, yFrac);
                int b = bilinear(p00.getB(), p10.getB(), p01.getB(), p11.getB(), xFrac, yFrac);
                int a = bilinear(p00.getA(), p10.getA(), p01.getA(), p11.getA(), xFrac, yFrac);

                result.setPixel(x, y, new Pixel(r, g, b, a));
            }
        }

        return result;
    }

    private int bilinear(int v00, int v10, int v01, int v11, double xFrac, double yFrac) {
        double top = v00 + (v10 - v00) * xFrac;
        double bottom = v01 + (v11 - v01) * xFrac;
        return (int) Math.round(top + (bottom - top) * yFrac);
    }

    @Override
    public String getName() {
        return String.format("Resize (%dx%d)", newWidth, newHeight);
    }
}
