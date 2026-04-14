package com.imageprocessor.operations.filter;

import com.imageprocessor.operations.ConvolutionOperation;

/**
 * Applies a directional emboss effect to the image.
 * Creates a 3D raised appearance by emphasizing light/dark transitions.
 */
public class EmbossOperation extends ConvolutionOperation {

    private static final double[][] EMBOSS_KERNEL = {
            {-2, -1, 0},
            {-1,  1, 1},
            { 0,  1, 2}
    };

    @Override
    protected double[][] getKernel() {
        return EMBOSS_KERNEL;
    }

    @Override
    public String getName() {
        return "Emboss";
    }
}
