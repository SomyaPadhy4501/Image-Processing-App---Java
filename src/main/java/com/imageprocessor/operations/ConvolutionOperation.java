package com.imageprocessor.operations;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;

/**
 * Base class for operations that apply a kernel convolution to an image.
 * Subclasses provide the kernel; this class handles the convolution math.
 */
public abstract class ConvolutionOperation implements ImageOperation {

    /**
     * Returns the convolution kernel (must be square with odd dimensions).
     */
    protected abstract double[][] getKernel();

    @Override
    public ImageModel apply(ImageModel source) {
        double[][] kernel = getKernel();
        int kernelSize = kernel.length;
        int offset = kernelSize / 2;

        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double rSum = 0, gSum = 0, bSum = 0;

                for (int ky = 0; ky < kernelSize; ky++) {
                    for (int kx = 0; kx < kernelSize; kx++) {
                        int px = Math.max(0, Math.min(width - 1, x + kx - offset));
                        int py = Math.max(0, Math.min(height - 1, y + ky - offset));

                        Pixel p = source.getPixel(px, py);
                        double weight = kernel[ky][kx];

                        rSum += p.getR() * weight;
                        gSum += p.getG() * weight;
                        bSum += p.getB() * weight;
                    }
                }

                Pixel original = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        (int) Math.round(rSum),
                        (int) Math.round(gSum),
                        (int) Math.round(bSum),
                        original.getA()
                ));
            }
        }

        return result;
    }
}
