package com.imageprocessor.controller;

import com.imageprocessor.command.CommandHistory;
import com.imageprocessor.command.ImageCommand;
import com.imageprocessor.command.OperationCommand;
import com.imageprocessor.factory.FilterFactory;
import com.imageprocessor.factory.OperationType;
import com.imageprocessor.model.ImageModel;
import com.imageprocessor.operations.ImageOperation;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Controller in the MVC pattern. Bridges the View and Model.
 * Handles user actions, delegates to the factory for operation creation,
 * and manages undo/redo through CommandHistory.
 */
public class ImageController {

    private ImageModel model;
    private final CommandHistory history;
    private Runnable onImageChanged;
    private Runnable onHistoryChanged;

    public ImageController() {
        this.history = new CommandHistory(50);
    }

    /**
     * Sets a callback to be invoked when the image changes.
     */
    public void setOnImageChanged(Runnable callback) {
        this.onImageChanged = callback;
    }

    /**
     * Sets a callback to be invoked when undo/redo state changes.
     */
    public void setOnHistoryChanged(Runnable callback) {
        this.onHistoryChanged = callback;
    }

    /**
     * Loads an image from a file.
     */
    public void loadImage(File file) throws IOException {
        this.model = ImageModel.loadFromFile(file);
        history.clear();
        notifyImageChanged();
        notifyHistoryChanged();
    }

    /**
     * Saves the current image to a file.
     */
    public void saveImage(File file) throws IOException {
        if (model == null) {
            throw new IllegalStateException("No image loaded");
        }
        model.saveToFile(file);
    }

    /**
     * Applies an operation by type. Runs asynchronously using SwingWorker.
     */
    public void applyOperation(OperationType type, Map<String, Object> params) {
        if (model == null) {
            throw new IllegalStateException("No image loaded");
        }

        ImageOperation operation = FilterFactory.createOperation(type, params);
        applyOperation(operation);
    }

    /**
     * Applies an operation directly.
     */
    public void applyOperation(ImageOperation operation) {
        if (model == null) {
            throw new IllegalStateException("No image loaded");
        }

        ImageCommand command = new OperationCommand(model, operation);
        history.executeCommand(command);
        notifyImageChanged();
        notifyHistoryChanged();
    }

    /**
     * Applies an operation asynchronously using SwingWorker.
     * Shows a progress indicator during processing.
     */
    public void applyOperationAsync(OperationType type, Map<String, Object> params, Component parent) {
        if (model == null) {
            throw new IllegalStateException("No image loaded");
        }

        ImageOperation operation = FilterFactory.createOperation(type, params);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                ImageCommand command = new OperationCommand(model, operation);
                history.executeCommand(command);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // Check for exceptions
                    notifyImageChanged();
                    notifyHistoryChanged();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(parent,
                            "Error applying operation: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    /**
     * Undoes the last operation.
     */
    public boolean undo() {
        boolean result = history.undo();
        if (result) {
            notifyImageChanged();
            notifyHistoryChanged();
        }
        return result;
    }

    /**
     * Redoes the last undone operation.
     */
    public boolean redo() {
        boolean result = history.redo();
        if (result) {
            notifyImageChanged();
            notifyHistoryChanged();
        }
        return result;
    }

    /**
     * Returns the current image model, or null if no image is loaded.
     */
    public ImageModel getModel() {
        return model;
    }

    /**
     * Returns true if an image is currently loaded.
     */
    public boolean hasImage() {
        return model != null;
    }

    /**
     * Returns the command history.
     */
    public CommandHistory getHistory() {
        return history;
    }

    /**
     * Returns true if undo is available.
     */
    public boolean canUndo() {
        return history.canUndo();
    }

    /**
     * Returns true if redo is available.
     */
    public boolean canRedo() {
        return history.canRedo();
    }

    private void notifyImageChanged() {
        if (onImageChanged != null) {
            onImageChanged.run();
        }
    }

    private void notifyHistoryChanged() {
        if (onHistoryChanged != null) {
            onHistoryChanged.run();
        }
    }
}
