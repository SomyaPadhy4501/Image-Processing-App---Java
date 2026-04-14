package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Adjusts image contrast using a factor and midpoint.
 * Formula: newValue = factor * (oldValue - 128) + 128
 * Factor > 1.0 increases contrast, < 1.0 decreases it.
 */
public class ContrastOperation implements ImageOperation {

    private final double factor;

    /**
     * @param factor The contrast factor (0.0 to 3.0 typical range)
     */
    public ContrastOperation(double factor) {
        this.factor = Math.max(0.0, factor);
    }

    public double getFactor() {
        return factor;
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                int newR = (int) Math.round(factor * (p.getR() - 128) + 128);
                int newG = (int) Math.round(factor * (p.getG() - 128) + 128);
                int newB = (int) Math.round(factor * (p.getB() - 128) + 128);

                result.setPixel(x, y, new Pixel(newR, newG, newB, p.getA()));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Contrast (%.2f)", factor);
    }
}
