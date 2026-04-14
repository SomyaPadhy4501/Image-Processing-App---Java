package com.imageprocessor.operations.advanced;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Applies Floyd-Steinberg dithering to the image.
 * Reduces the image to black and white using error diffusion to maintain
 * the appearance of continuous tones.
 */
public class DitherOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();

        // Work with a float array to accumulate error
        double[][] gray = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                gray[y][x] = source.getPixel(x, y).toGray();
            }
        }

        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double oldPixel = gray[y][x];
                int newPixel = oldPixel < 128 ? 0 : 255;
                double error = oldPixel - newPixel;

                Pixel original = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(newPixel, newPixel, newPixel, original.getA()));

                // Diffuse error to neighbors (Floyd-Steinberg coefficients)
                if (x + 1 < width) {
                    gray[y][x + 1] += error * 7.0 / 16.0;
                }
                if (y + 1 < height) {
                    if (x - 1 >= 0) {
                        gray[y + 1][x - 1] += error * 3.0 / 16.0;
                    }
                    gray[y + 1][x] += error * 5.0 / 16.0;
                    if (x + 1 < width) {
                        gray[y + 1][x + 1] += error * 1.0 / 16.0;
                    }
                }
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Dither (Floyd-Steinberg)";
    }
}
