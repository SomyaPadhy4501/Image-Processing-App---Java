package com.imageprocessor.operations.filter;

import com.imageprocessor.operations.ConvolutionOperation;

/**
 * Applies Gaussian blur to an image using a configurable kernel.
 * Uses a 2D Gaussian distribution to generate kernel weights.
 */
public class GaussianBlurOperation extends ConvolutionOperation {

    private final int kernelSize;
    private final double sigma;
    private final double[][] kernel;

    /**
     * @param kernelSize The kernel size (must be odd, minimum 3)
     * @param sigma      The standard deviation of the Gaussian distribution
     */
    public GaussianBlurOperation(int kernelSize, double sigma) {
        if (kernelSize < 3 || kernelSize % 2 == 0) {
            throw new IllegalArgumentException("Kernel size must be odd and >= 3: " + kernelSize);
        }
        if (sigma <= 0) {
            throw new IllegalArgumentException("Sigma must be positive: " + sigma);
        }
        this.kernelSize = kernelSize;
        this.sigma = sigma;
        this.kernel = generateGaussianKernel();
    }

    /**
     * Creates a Gaussian blur with default sigma (kernelSize / 6.0).
     */
    public GaussianBlurOperation(int kernelSize) {
        this(kernelSize, kernelSize / 6.0);
    }

    /**
     * Creates a default 3x3 Gaussian blur.
     */
    public GaussianBlurOperation() {
        this(3, 1.0);
    }

    private double[][] generateGaussianKernel() {
        double[][] k = new double[kernelSize][kernelSize];
        int offset = kernelSize / 2;
        double sum = 0;

        for (int y = 0; y < kernelSize; y++) {
            for (int x = 0; x < kernelSize; x++) {
                int dx = x - offset;
                int dy = y - offset;
                k[y][x] = Math.exp(-(dx * dx + dy * dy) / (2 * sigma * sigma));
                sum += k[y][x];
            }
        }

        // Normalize
        for (int y = 0; y < kernelSize; y++) {
            for (int x = 0; x < kernelSize; x++) {
                k[y][x] /= sum;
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
        return String.format("Gaussian Blur (%dx%d, σ=%.2f)", kernelSize, kernelSize, sigma);
    }
}
