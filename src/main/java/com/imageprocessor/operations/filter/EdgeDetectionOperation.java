package com.imageprocessor.operations.filter;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Detects edges using the Sobel operator.
 * Computes gradients in X and Y directions and combines them.
 */
public class EdgeDetectionOperation implements ImageOperation {

    private static final int[][] SOBEL_X = {
            {-1, 0, 1},
            {-2, 0, 2},
            {-1, 0, 1}
    };

    private static final int[][] SOBEL_Y = {
            {-1, -2, -1},
            { 0,  0,  0},
            { 1,  2,  1}
    };

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double gxR = 0, gxG = 0, gxB = 0;
                double gyR = 0, gyG = 0, gyB = 0;

                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        int px = Math.max(0, Math.min(width - 1, x + kx));
                        int py = Math.max(0, Math.min(height - 1, y + ky));

                        Pixel p = source.getPixel(px, py);
                        int sx = SOBEL_X[ky + 1][kx + 1];
                        int sy = SOBEL_Y[ky + 1][kx + 1];

                        gxR += p.getR() * sx;
                        gxG += p.getG() * sx;
                        gxB += p.getB() * sx;

                        gyR += p.getR() * sy;
                        gyG += p.getG() * sy;
                        gyB += p.getB() * sy;
                    }
                }

                int r = (int) Math.min(255, Math.sqrt(gxR * gxR + gyR * gyR));
                int g = (int) Math.min(255, Math.sqrt(gxG * gxG + gyG * gyG));
                int b = (int) Math.min(255, Math.sqrt(gxB * gxB + gyB * gyB));

                Pixel original = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(r, g, b, original.getA()));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Edge Detection (Sobel)";
    }
}
