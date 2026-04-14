package com.imageprocessor.operations;

import com.imageprocessor.model.ImageModel;

/**
 * Interface for all image processing operations.
 * Each operation takes a source image and returns a new processed image,
 * leaving the original unmodified (immutable pattern).
 */
public interface ImageOperation {

    /**
     * Applies this operation to the source image and returns a new image.
     *
     * @param source The source image (not modified)
     * @return A new ImageModel with the operation applied
     */
    ImageModel apply(ImageModel source);

    /**
     * Returns the display name of this operation.
     */
    String getName();
}
