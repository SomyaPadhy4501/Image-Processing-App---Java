package com.imageprocessor.factory;

/**
 * Enum defining all supported image processing operation types with metadata.
 */
public enum OperationType {

    // Color operations
    GRAYSCALE("Grayscale", "Color", false),
    SEPIA("Sepia", "Color", false),
    BRIGHTNESS("Brightness", "Color", true),
    CONTRAST("Contrast", "Color", true),
    INVERT("Invert", "Color", false),
    CHANNEL_RED("Channel Isolation (Red)", "Color", false),
    CHANNEL_GREEN("Channel Isolation (Green)", "Color", false),
    CHANNEL_BLUE("Channel Isolation (Blue)", "Color", false),
    HUE_SHIFT("Hue Shift", "Color", true),
    SATURATION("Saturation", "Color", true),

    // Filter operations
    GAUSSIAN_BLUR("Gaussian Blur", "Filter", true),
    SHARPEN("Sharpen", "Filter", false),
    EDGE_DETECTION("Edge Detection (Sobel)", "Filter", false),
    EMBOSS("Emboss", "Filter", false),
    BOX_BLUR("Box Blur", "Filter", true),
    MEDIAN_FILTER("Median Filter", "Filter", true),

    // Transform operations
    ROTATE_CW("Rotate 90° CW", "Transform", false),
    ROTATE_CCW("Rotate 90° CCW", "Transform", false),
    HORIZONTAL_FLIP("Horizontal Flip", "Transform", false),
    VERTICAL_FLIP("Vertical Flip", "Transform", false),
    CROP("Crop", "Transform", true),
    RESIZE("Resize", "Transform", true),

    // Advanced operations
    HISTOGRAM_EQUALIZATION("Histogram Equalization", "Advanced", false),
    POSTERIZE("Posterize", "Advanced", true),
    DITHER("Dither (Floyd-Steinberg)", "Advanced", false),
    VIGNETTE("Vignette", "Advanced", true);

    private final String displayName;
    private final String category;
    private final boolean requiresParameters;

    OperationType(String displayName, String category, boolean requiresParameters) {
        this.displayName = displayName;
        this.category = category;
        this.requiresParameters = requiresParameters;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCategory() {
        return category;
    }

    public boolean requiresParameters() {
        return requiresParameters;
    }

    /**
     * Finds an OperationType by its display name (case-insensitive).
     *
     * @param name The display name to search for
     * @return The matching OperationType, or null if not found
     */
    public static OperationType fromName(String name) {
        if (name == null) return null;
        for (OperationType type : values()) {
            if (type.displayName.equalsIgnoreCase(name) || type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
