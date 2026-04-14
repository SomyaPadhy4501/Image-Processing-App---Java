package com.imageprocessor.operations.filter;

import com.imageprocessor.operations.ConvolutionOperation;

/**
 * Applies a box blur (uniform average) to the image.
 * Each pixel becomes the average of its neighbors within the kernel.
 */
public class BoxBlurOperation extends ConvolutionOperation {

    private final int size;
    private final double[][] kernel;

    /**
     * @param size The kernel size (must be odd, minimum 3)
     */
    public BoxBlurOperation(int size) {
        if (size < 3 || size % 2 == 0) {
            throw new IllegalArgumentException("Size must be odd and >= 3: " + size);
        }
        this.size = size;
        this.kernel = generateBoxKernel();
    }

    /**
     * Creates a default 3x3 box blur.
     */
    public BoxBlurOperation() {
        this(3);
    }

    private double[][] generateBoxKernel() {
        double[][] k = new double[size][size];
        double value = 1.0 / (size * size);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                k[y][x] = value;
            }
        }
        return k;
    }

    @Override
    protected double[][] getKernel() {
        return kernel;
    }

    @Override
    public String getName() {
        return String.format("Box Blur (%dx%d)", size, size);
    }
}
