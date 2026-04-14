package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Inverts all color channels of an image (negative effect).
 * Formula: newValue = 255 - oldValue
 */
public class InvertOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        255 - p.getR(),
                        255 - p.getG(),
                        255 - p.getB(),
                        p.getA()
                ));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Invert";
    }
}
