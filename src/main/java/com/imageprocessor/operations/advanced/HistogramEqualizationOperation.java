package com.imageprocessor.operations.advanced;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Performs histogram equalization to improve image contrast.
 * Equalizes each RGB channel independently by mapping the cumulative
 * distribution function to a uniform distribution.
 */
public class HistogramEqualizationOperation implements ImageOperation {

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int totalPixels = width * height;

        // Build histograms for each channel
        int[] histR = new int[256];
        int[] histG = new int[256];
        int[] histB = new int[256];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                histR[p.getR()]++;
                histG[p.getG()]++;
                histB[p.getB()]++;
            }
        }

        // Compute cumulative distribution functions
        int[] cdfR = computeCDF(histR, totalPixels);
        int[] cdfG = computeCDF(histG, totalPixels);
        int[] cdfB = computeCDF(histB, totalPixels);

        // Apply equalization
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        cdfR[p.getR()],
                        cdfG[p.getG()],
                        cdfB[p.getB()],
                        p.getA()
                ));
            }
        }

        return result;
    }

    /**
     * Computes the cumulative distribution function and maps it to [0, 255].
     */
    private int[] computeCDF(int[] histogram, int totalPixels) {
        int[] cdf = new int[256];
        int[] cumulative = new int[256];

        cumulative[0] = histogram[0];
        for (int i = 1; i < 256; i++) {
            cumulative[i] = cumulative[i - 1] + histogram[i];
        }

        // Find minimum non-zero CDF value
        int cdfMin = 0;
        for (int i = 0; i < 256; i++) {
            if (cumulative[i] > 0) {
                cdfMin = cumulative[i];
                break;
            }
        }

        // Map to [0, 255]
        for (int i = 0; i < 256; i++) {
            if (totalPixels - cdfMin == 0) {
                cdf[i] = i;
            } else {
                cdf[i] = Math.max(0, Math.min(255,
                        (int) Math.round(((double) (cumulative[i] - cdfMin) / (totalPixels - cdfMin)) * 255)));
            }
        }

        return cdf;
    }

    @Override
    public String getName() {
        return "Histogram Equalization";
    }
}
