package com.imageprocessor.operations.filter;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

import java.util.Arrays;

/**
 * Applies a median filter to the image, replacing each pixel with
 * the median value of its neighborhood. Effective for salt-and-pepper noise removal.
 */
public class MedianFilterOperation implements ImageOperation {

    private final int size;

    /**
     * @param size The neighborhood size (must be odd, minimum 3)
     */
    public MedianFilterOperation(int size) {
        if (size < 3 || size % 2 == 0) {
            throw new IllegalArgumentException("Size must be odd and >= 3: " + size);
        }
        this.size = size;
    }

    /**
     * Creates a default 3x3 median filter.
     */
    public MedianFilterOperation() {
        this(3);
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int offset = size / 2;
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int count = size * size;
                int[] rValues = new int[count];
                int[] gValues = new int[count];
                int[] bValues = new int[count];
                int idx = 0;

                for (int ky = -offset; ky <= offset; ky++) {
                    for (int kx = -offset; kx <= offset; kx++) {
                        int px = Math.max(0, Math.min(width - 1, x + kx));
                        int py = Math.max(0, Math.min(height - 1, y + ky));

                        Pixel p = source.getPixel(px, py);
                        rValues[idx] = p.getR();
                        gValues[idx] = p.getG();
                        bValues[idx] = p.getB();
                        idx++;
                    }
                }

                Arrays.sort(rValues);
                Arrays.sort(gValues);
                Arrays.sort(bValues);

                int median = count / 2;
                Pixel original = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        rValues[median],
                        gValues[median],
                        bValues[median],
                        original.getA()
                ));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Median Filter (%dx%d)", size, size);
    }
}
