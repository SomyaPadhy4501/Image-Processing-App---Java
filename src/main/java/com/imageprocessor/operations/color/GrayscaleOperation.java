package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Converts an image to grayscale using weighted luminance.
 * Formula: Y = 0.299*R + 0.587*G + 0.114*B
 */
public class GrayscaleOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                int gray = p.toGray();
                result.setPixel(x, y, new Pixel(gray, gray, gray, p.getA()));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Grayscale";
    }
}
