package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Adjusts the saturation of an image.
 * Factor > 1.0 increases saturation, 0.0 makes grayscale, < 1.0 desaturates.
 */
public class SaturationOperation implements ImageOperation {

    private final double factor;

    /**
     * @param factor The saturation multiplier (0.0 = grayscale, 1.0 = no change, 2.0 = double)
     */
    public SaturationOperation(double factor) {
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
                double[] hsl = p.toHSL();

                double newSat = Math.min(1.0, hsl[1] * factor);

                Pixel adjusted = Pixel.fromHSL(hsl[0], newSat, hsl[2], p.getA());
                result.setPixel(x, y, adjusted);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Saturation (%.2f)", factor);
    }
}
