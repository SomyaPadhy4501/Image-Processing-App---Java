package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Adjusts the brightness of an image by adding a delta to each channel.
 * Positive values brighten, negative values darken.
 */
public class BrightnessOperation implements ImageOperation {

    private final int delta;

    /**
     * @param delta The brightness adjustment value (-255 to 255)
     */
    public BrightnessOperation(int delta) {
        this.delta = Math.max(-255, Math.min(255, delta));
    }

    public int getDelta() {
        return delta;
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        p.getR() + delta,
                        p.getG() + delta,
                        p.getB() + delta,
                        p.getA()
                ));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Brightness (" + (delta >= 0 ? "+" : "") + delta + ")";
    }
}
