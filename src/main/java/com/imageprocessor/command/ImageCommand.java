package com.imageprocessor.command;

/**
 * Command interface for the Command design pattern.
 * Encapsulates an image processing action that can be executed and undone.
 */
public interface ImageCommand {

    /**
     * Executes this command.
     */
    void execute();

    /**
     * Undoes this command, restoring the previous state.
     */
    void undo();

    /**
     * Returns a human-readable description of this command.
     */
    String getDescription();
}
