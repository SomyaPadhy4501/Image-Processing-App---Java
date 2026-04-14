package com.imageprocessor.builder;

import com.imageprocessor.factory.FilterFactory;
import com.imageprocessor.factory.OperationType;
import com.imageprocessor.operations.ImageOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builder for constructing complex image transformation pipelines.
 * Provides a fluent API for chaining operations before building.
 */
public class TransformationBuilder {

    private final List<ImageOperation> operations = new ArrayList<>();

    /**
     * Adds a generic operation by type.
     */
    public TransformationBuilder addOperation(OperationType type, Map<String, Object> params) {
        operations.add(FilterFactory.createOperation(type, params));
        return this;
    }

    /**
     * Adds a generic operation by type with no parameters.
     */
    public TransformationBuilder addOperation(OperationType type) {
        operations.add(FilterFactory.createOperation(type));
        return this;
    }

    // ---- Convenience methods for common operations ----

    public TransformationBuilder addGrayscale() {
        return addOperation(OperationType.GRAYSCALE);
    }

    public TransformationBuilder addSepia() {
        return addOperation(OperationType.SEPIA);
    }

    public TransformationBuilder addBrightness(int delta) {
        return addOperation(OperationType.BRIGHTNESS, Map.of("delta", delta));
    }

    public TransformationBuilder addContrast(double factor) {
        return addOperation(OperationType.CONTRAST, Map.of("factor", factor));
    }

    public TransformationBuilder addInvert() {
        return addOperation(OperationType.INVERT);
    }

    public TransformationBuilder addHueShift(double degrees) {
        return addOperation(OperationType.HUE_SHIFT, Map.of("degrees", degrees));
    }

    public TransformationBuilder addSaturation(double factor) {
        return addOperation(OperationType.SATURATION, Map.of("factor", factor));
    }

    public TransformationBuilder addGaussianBlur(int kernelSize) {
        return addOperation(OperationType.GAUSSIAN_BLUR, Map.of("kernelSize", kernelSize));
    }

    public TransformationBuilder addSharpen() {
        return addOperation(OperationType.SHARPEN);
    }

    public TransformationBuilder addEdgeDetection() {
        return addOperation(OperationType.EDGE_DETECTION);
    }

    public TransformationBuilder addEmboss() {
        return addOperation(OperationType.EMBOSS);
    }

    public TransformationBuilder addBoxBlur(int size) {
        return addOperation(OperationType.BOX_BLUR, Map.of("size", size));
    }

    public TransformationBuilder addMedianFilter(int size) {
        return addOperation(OperationType.MEDIAN_FILTER, Map.of("size", size));
    }

    public TransformationBuilder addRotateCW() {
        return addOperation(OperationType.ROTATE_CW);
    }

    public TransformationBuilder addRotateCCW() {
        return addOperation(OperationType.ROTATE_CCW);
    }

    public TransformationBuilder addHorizontalFlip() {
        return addOperation(OperationType.HORIZONTAL_FLIP);
    }

    public TransformationBuilder addVerticalFlip() {
        return addOperation(OperationType.VERTICAL_FLIP);
    }

    public TransformationBuilder addResize(int width, int height) {
        return addOperation(OperationType.RESIZE, Map.of("width", width, "height", height));
    }

    public TransformationBuilder addCrop(int x, int y, int width, int height) {
        return addOperation(OperationType.CROP, Map.of("x", x, "y", y, "width", width, "height", height));
    }

    public TransformationBuilder addHistogramEqualization() {
        return addOperation(OperationType.HISTOGRAM_EQUALIZATION);
    }

    public TransformationBuilder addPosterize(int levels) {
        return addOperation(OperationType.POSTERIZE, Map.of("levels", levels));
    }

    public TransformationBuilder addDither() {
        return addOperation(OperationType.DITHER);
    }

    public TransformationBuilder addVignette(double intensity) {
        return addOperation(OperationType.VIGNETTE, Map.of("intensity", intensity));
    }

    /**
     * Builds and returns a TransformationPipeline with all added operations.
     */
    public TransformationPipeline build() {
        return new TransformationPipeline(new ArrayList<>(operations));
    }

    /**
     * Returns the current number of operations added.
     */
    public int size() {
        return operations.size();
    }

    /**
     * Clears all added operations.
     */
    public TransformationBuilder clear() {
        operations.clear();
        return this;
    }
}
