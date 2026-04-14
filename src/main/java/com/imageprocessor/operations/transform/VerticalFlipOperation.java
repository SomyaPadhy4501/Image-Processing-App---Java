package com.imageprocessor.operations.transform;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Flips the image vertically (mirrors top-to-bottom).
 */
public class VerticalFlipOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                result.setPixel(x, height - 1 - y, p);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Vertical Flip";
    }
}
