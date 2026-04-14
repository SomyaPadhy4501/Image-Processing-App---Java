package com.imageprocessor.builder;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.operations.ImageOperation;

import java.util.Collections;
import java.util.List;

/**
 * Executes a sequence of image operations in order.
 * Built by TransformationBuilder, this encapsulates a complete
 * processing pipeline that can be applied to an image.
 */
public class TransformationPipeline {

    private final List<ImageOperation> operations;

    /**
     * Creates a pipeline with the given operations.
     *
     * @param operations The ordered list of operations to execute
     */
    public TransformationPipeline(List<ImageOperation> operations) {
        this.operations = Collections.unmodifiableList(operations);
    }

    /**
     * Applies all operations in sequence to the source image.
     *
     * @param source The source image
     * @return The final processed image after all operations
     */
    public ImageModel apply(ImageModel source) {
        ImageModel current = source;
        for (ImageOperation operation : operations) {
            current = operation.apply(current);
        }
        return current;
    }

    /**
     * Returns the number of operations in this pipeline.
     */
    public int size() {
        return operations.size();
    }

    /**
     * Returns an unmodifiable list of the operations in this pipeline.
     */
    public List<ImageOperation> getOperations() {
        return operations;
    }

    /**
     * Returns true if this pipeline has no operations.
     */
    public boolean isEmpty() {
        return operations.isEmpty();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Pipeline[");
        for (int i = 0; i < operations.size(); i++) {
            if (i > 0) sb.append(" → ");
            sb.append(operations.get(i).getName());
        }
        sb.append("]");
        return sb.toString();
    }
}
