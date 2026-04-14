package com.imageprocessor.operations.advanced;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Applies a vignette effect — radial darkening from center to edges.
 * The intensity parameter controls how strong the darkening is.
 */
public class VignetteOperation implements ImageOperation {

    private final double intensity;

    /**
     * @param intensity The vignette strength (0.0 = none, 1.0 = strong)
     */
    public VignetteOperation(double intensity) {
        this.intensity = Math.max(0.0, Math.min(2.0, intensity));
    }

    /**
     * Creates a vignette with default intensity of 0.5.
     */
    public VignetteOperation() {
        this(0.5);
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double maxDist = Math.sqrt(centerX * centerX + centerY * centerY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double dx = x - centerX;
                double dy = y - centerY;
                double dist = Math.sqrt(dx * dx + dy * dy);
                double normalizedDist = dist / maxDist;

                // Smooth vignette falloff using cosine
                double factor = 1.0 - intensity * normalizedDist * normalizedDist;
                factor = Math.max(0.0, factor);

                Pixel p = source.getPixel(x, y);
                result.setPixel(x, y, new Pixel(
                        (int) Math.round(p.getR() * factor),
                        (int) Math.round(p.getG() * factor),
                        (int) Math.round(p.getB() * factor),
                        p.getA()
                ));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return String.format("Vignette (%.2f)", intensity);
    }
}
