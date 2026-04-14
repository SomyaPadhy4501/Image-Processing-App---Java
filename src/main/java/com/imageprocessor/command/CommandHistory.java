package com.imageprocessor.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Manages command execution history for undo/redo functionality.
 * Maintains two stacks: one for undo and one for redo.
 */
public class CommandHistory {

    private final Deque<ImageCommand> undoStack = new ArrayDeque<>();
    private final Deque<ImageCommand> redoStack = new ArrayDeque<>();
    private final int maxHistorySize;

    /**
     * Creates a CommandHistory with the specified maximum size.
     *
     * @param maxHistorySize Maximum number of commands to retain (0 = unlimited)
     */
    public CommandHistory(int maxHistorySize) {
        this.maxHistorySize = maxHistorySize;
    }

    /**
     * Creates a CommandHistory with unlimited history.
     */
    public CommandHistory() {
        this(0);
    }

    /**
     * Executes a command and adds it to the undo stack.
     * Clears the redo stack (new action invalidates redo history).
     *
     * @param command The command to execute
     */
    public void executeCommand(ImageCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }

        command.execute();
        undoStack.push(command);
        redoStack.clear();

        // Enforce max history size
        if (maxHistorySize > 0 && undoStack.size() > maxHistorySize) {
            // Remove the oldest command (bottom of the stack)
            ((ArrayDeque<ImageCommand>) undoStack).removeLast();
        }
    }

    /**
     * Undoes the most recent command.
     *
     * @return true if an undo was performed, false if nothing to undo
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }

        ImageCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    /**
     * Redoes the most recently undone command.
     *
     * @return true if a redo was performed, false if nothing to redo
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }

        ImageCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return true;
    }

    /**
     * Returns true if there are commands that can be undone.
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Returns true if there are commands that can be redone.
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Returns the number of commands in the undo stack.
     */
    public int getUndoSize() {
        return undoStack.size();
    }

    /**
     * Returns the number of commands in the redo stack.
     */
    public int getRedoSize() {
        return redoStack.size();
    }

    /**
     * Clears all history (both undo and redo).
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    /**
     * Returns the description of the most recent undoable command, or null if none.
     */
    public String getUndoDescription() {
        return undoStack.isEmpty() ? null : undoStack.peek().getDescription();
    }

    /**
     * Returns the description of the most recent redoable command, or null if none.
     */
    public String getRedoDescription() {
        return redoStack.isEmpty() ? null : redoStack.peek().getDescription();
    }
}
