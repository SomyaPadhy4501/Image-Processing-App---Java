package com.imageprocessor.operations.advanced;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Reduces the number of distinct intensity levels in the image (posterization).
 * Maps each channel value to one of a limited number of output levels.
 */
public class PosterizeOperation implements ImageOperation {

    private final int levels;

    /**
     * @param levels The number of output intensity levels (2-256)
     */
    public PosterizeOperation(int levels) {
        if (levels < 2 || levels > 256) {
            throw new IllegalArgumentException("Levels must be between 2 and 256: " + levels);
        }
        this.levels = levels;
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
                        posterize(p.getR()),
                        posterize(p.getG()),
                        posterize(p.getB()),
                        p.getA()
                ));
            }
        }

        return result;
    }

    private int posterize(int value) {
        double step = 256.0 / levels;
        int bucket = (int) (value / step);
        return Math.min(255, (int) (bucket * step + step / 2));
    }

    @Override
    public String getName() {
        return String.format("Posterize (%d levels)", levels);
    }
}
