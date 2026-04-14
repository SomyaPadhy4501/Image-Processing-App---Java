package com.imageprocessor.operations.transform;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Rotates the image 90 degrees counter-clockwise.
 * Width and height are swapped in the result.
 */
public class RotateCCWOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(height, width);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                result.setPixel(y, width - 1 - x, p);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Rotate 90° CCW";
    }
}
