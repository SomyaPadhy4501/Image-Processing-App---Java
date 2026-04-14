package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Applies a warm sepia tone effect to the image.
 * Uses standard sepia tone matrix transformation.
 */
public class SepiaOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                int r = p.getR();
                int g = p.getG();
                int b = p.getB();

                int newR = (int) Math.round(0.393 * r + 0.769 * g + 0.189 * b);
                int newG = (int) Math.round(0.349 * r + 0.686 * g + 0.168 * b);
                int newB = (int) Math.round(0.272 * r + 0.534 * g + 0.131 * b);

                result.setPixel(x, y, new Pixel(newR, newG, newB, p.getA()));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Sepia";
    }
}
