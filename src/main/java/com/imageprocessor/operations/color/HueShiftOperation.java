package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Shifts the hue of every pixel by a specified number of degrees.
 * Converts RGB → HSL, shifts hue, converts back to RGB.
 */
public class HueShiftOperation implements ImageOperation {

    private final double degrees;

    /**
     * @param degrees The hue shift in degrees (can be negative, wraps around 360)
     */
    public HueShiftOperation(double degrees) {
        this.degrees = degrees;
    }

    public double getDegrees() {
        return degrees;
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

                double newHue = (hsl[0] + degrees) % 360;
                if (newHue < 0) newHue += 360;

                Pixel shifted = Pixel.fromHSL(newHue, hsl[1], hsl[2], p.getA());
                result.setPixel(x, y, shifted);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Hue Shift (%.1f°)", degrees);
    }
}
