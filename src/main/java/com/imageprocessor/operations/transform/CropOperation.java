package com.imageprocessor.operations.transform;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Crops an image to a specified rectangular region.
 */
public class CropOperation implements ImageOperation {

    private final int startX;
    private final int startY;
    private final int cropWidth;
    private final int cropHeight;

    /**
     * @param startX     The x-coordinate of the top-left corner
     * @param startY     The y-coordinate of the top-left corner
     * @param cropWidth  The width of the crop region
     * @param cropHeight The height of the crop region
     */
    public CropOperation(int startX, int startY, int cropWidth, int cropHeight) {
        if (cropWidth <= 0 || cropHeight <= 0) {
            throw new IllegalArgumentException("Crop dimensions must be positive");
        }
        if (startX < 0 || startY < 0) {
            throw new IllegalArgumentException("Start coordinates must be non-negative");
        }
        this.startX = startX;
        this.startY = startY;
        this.cropWidth = cropWidth;
        this.cropHeight = cropHeight;
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int maxX = Math.min(startX + cropWidth, source.getWidth());
        int maxY = Math.min(startY + cropHeight, source.getHeight());
        int actualWidth = maxX - startX;
        int actualHeight = maxY - startY;

        if (actualWidth <= 0 || actualHeight <= 0) {
            throw new IllegalArgumentException(
                    "Crop region is outside the image bounds");
        }

        ImageModel result = new ImageModel(actualWidth, actualHeight);

        for (int y = 0; y < actualHeight; y++) {
            for (int x = 0; x < actualWidth; x++) {
                Pixel p = source.getPixel(startX + x, startY + y);
                result.setPixel(x, y, p);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Crop (%d,%d %dx%d)", startX, startY, cropWidth, cropHeight);
    }
}
