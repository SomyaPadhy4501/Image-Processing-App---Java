package com.imageprocessor.operations.filter;

import com.imageprocessor.operations.ConvolutionOperation;

/**
 * Sharpens an image using a standard 3x3 sharpening kernel.
 */
public class SharpenOperation extends ConvolutionOperation {

    private static final double[][] SHARPEN_KERNEL = {
            { 0, -1,  0},
            {-1,  5, -1},
            { 0, -1,  0}
    };

    @Override
    protected double[][] getKernel() {
        return SHARPEN_KERNEL;
    }

    @Override
    public String getName() {
        return "Sharpen";
    }
}
