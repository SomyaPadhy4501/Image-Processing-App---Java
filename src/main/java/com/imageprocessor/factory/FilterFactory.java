package com.imageprocessor.factory;

import com.imageprocessor.operations.ImageOperation;
import com.imageprocessor.operations.color.*;
import com.imageprocessor.operations.filter.*;
import com.imageprocessor.operations.transform.*;
import com.imageprocessor.operations.advanced.*;

import java.util.Map;

/**
 * Factory for creating ImageOperation instances.
 * Uses the Factory design pattern to dynamically create operations
 * based on type and parameters, decoupling creation from usage.
 */
public class FilterFactory {

    /**
     * Creates an ImageOperation based on the operation type and optional parameters.
     *
     * @param type   The type of operation to create
     * @param params Optional parameters (can be null for parameterless operations)
     * @return A new ImageOperation instance
     * @throws IllegalArgumentException if the type or parameters are invalid
     */
    public static ImageOperation createOperation(OperationType type, Map<String, Object> params) {
        if (type == null) {
            throw new IllegalArgumentException("Operation type cannot be null");
        }

        return switch (type) {
            // Color operations
            case GRAYSCALE -> new GrayscaleOperation();
            case SEPIA -> new SepiaOperation();
            case BRIGHTNESS -> new BrightnessOperation(getIntParam(params, "delta", 50));
            case CONTRAST -> new ContrastOperation(getDoubleParam(params, "factor", 1.5));
            case INVERT -> new InvertOperation();
            case CHANNEL_RED -> new ChannelIsolationOperation(ChannelIsolationOperation.Channel.RED);
            case CHANNEL_GREEN -> new ChannelIsolationOperation(ChannelIsolationOperation.Channel.GREEN);
            case CHANNEL_BLUE -> new ChannelIsolationOperation(ChannelIsolationOperation.Channel.BLUE);
            case HUE_SHIFT -> new HueShiftOperation(getDoubleParam(params, "degrees", 90.0));
            case SATURATION -> new SaturationOperation(getDoubleParam(params, "factor", 1.5));

            // Filter operations
            case GAUSSIAN_BLUR -> new GaussianBlurOperation(getIntParam(params, "kernelSize", 5));
            case SHARPEN -> new SharpenOperation();
            case EDGE_DETECTION -> new EdgeDetectionOperation();
            case EMBOSS -> new EmbossOperation();
            case BOX_BLUR -> new BoxBlurOperation(getIntParam(params, "size", 3));
            case MEDIAN_FILTER -> new MedianFilterOperation(getIntParam(params, "size", 3));

            // Transform operations
            case ROTATE_CW -> new RotateCWOperation();
            case ROTATE_CCW -> new RotateCCWOperation();
            case HORIZONTAL_FLIP -> new HorizontalFlipOperation();
            case VERTICAL_FLIP -> new VerticalFlipOperation();
            case CROP -> new CropOperation(
                    getIntParam(params, "x", 0),
                    getIntParam(params, "y", 0),
                    getIntParam(params, "width", 100),
                    getIntParam(params, "height", 100)
            );
            case RESIZE -> new ResizeOperation(
                    getIntParam(params, "width", 200),
                    getIntParam(params, "height", 200)
            );

            // Advanced operations
            case HISTOGRAM_EQUALIZATION -> new HistogramEqualizationOperation();
            case POSTERIZE -> new PosterizeOperation(getIntParam(params, "levels", 4));
            case DITHER -> new DitherOperation();
            case VIGNETTE -> new VignetteOperation(getDoubleParam(params, "intensity", 0.5));
        };
    }

    /**
     * Creates a parameterless operation.
     */
    public static ImageOperation createOperation(OperationType type) {
        return createOperation(type, null);
    }

    /**
     * Creates an operation from a string name.
     *
     * @param name   The operation name (matches OperationType enum or display name)
     * @param params Optional parameters
     * @return A new ImageOperation instance
     * @throws IllegalArgumentException if the name is unknown
     */
    public static ImageOperation createOperation(String name, Map<String, Object> params) {
        OperationType type = OperationType.fromName(name);
        if (type == null) {
            throw new IllegalArgumentException("Unknown operation: " + name);
        }
        return createOperation(type, params);
    }

    private static int getIntParam(Map<String, Object> params, String key, int defaultValue) {
        if (params == null || !params.containsKey(key)) {
            return defaultValue;
        }
        Object value = params.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private static double getDoubleParam(Map<String, Object> params, String key, double defaultValue) {
        if (params == null || !params.containsKey(key)) {
            return defaultValue;
        }
        Object value = params.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
}
