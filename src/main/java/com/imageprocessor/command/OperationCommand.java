package com.imageprocessor.command;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Concrete command that wraps an ImageOperation.
 * Stores a snapshot of the image for undo support.
 */
public class OperationCommand implements ImageCommand {

    private final ImageModel model;
    private final ImageOperation operation;
    private ImageModel snapshot;

    /**
     * @param model     The image model to apply the operation to
     * @param operation The operation to execute
     */
    public OperationCommand(ImageModel model, ImageOperation operation) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }
        if (operation == null) {
            throw new IllegalArgumentException("Operation cannot be null");
        }
        this.model = model;
        this.operation = operation;
    }

    @Override
    public void execute() {
        // Save snapshot for undo
        this.snapshot = model.deepCopy();

        // Apply the operation and update the model
        ImageModel result = operation.apply(model);
        model.setFrom(result);
    }

    @Override
    public void undo() {
        if (snapshot == null) {
            throw new IllegalStateException("Cannot undo: command has not been executed");
        }
        model.setFrom(snapshot);
    }

    @Override
    public String getDescription() {
        return operation.getName();
    }

    /**
     * Returns the operation wrapped by this command.
     */
    public ImageOperation getOperation() {
        return operation;
    }
}
