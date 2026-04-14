package com.imageprocessor.command;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import com.imageprocessor.operations.ImageOperation;
import com.imageprocessor.operations.color.GrayscaleOperation;
import com.imageprocessor.operations.color.InvertOperation;
import com.imageprocessor.operations.color.BrightnessOperation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperationCommandTest {

    @Test
    void testExecute() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        OperationCommand cmd = new OperationCommand(model, new GrayscaleOperation());
        cmd.execute();
        // Should be grayscale now
        Pixel p = model.getPixel(0, 0);
        assertEquals(p.getR(), p.getG());
        assertEquals(p.getG(), p.getB());
    }

    @Test
    void testUndo() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        Pixel original = model.getPixel(0, 0);
        OperationCommand cmd = new OperationCommand(model, new GrayscaleOperation());
        cmd.execute();
        cmd.undo();
        assertEquals(original, model.getPixel(0, 0));
    }

    @Test
    void testUndoBeforeExecuteThrows() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        OperationCommand cmd = new OperationCommand(model, new GrayscaleOperation());
        assertThrows(IllegalStateException.class, cmd::undo);
    }

    @Test
    void testNullModel() {
        assertThrows(IllegalArgumentException.class,
                () -> new OperationCommand(null, new GrayscaleOperation()));
    }

    @Test
    void testNullOperation() {
        ImageModel model = new ImageModel(3, 3);
        assertThrows(IllegalArgumentException.class,
                () -> new OperationCommand(model, null));
    }

    @Test
    void testGetDescription() {
        OperationCommand cmd = new OperationCommand(new ImageModel(3, 3), new GrayscaleOperation());
        assertEquals("Grayscale", cmd.getDescription());
    }

    @Test
    void testGetOperation() {
        GrayscaleOperation op = new GrayscaleOperation();
        OperationCommand cmd = new OperationCommand(new ImageModel(3, 3), op);
        assertSame(op, cmd.getOperation());
    }

    @Test
    void testWithMockedOperation(@Mock ImageOperation mockOp) {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        ImageModel result = TestImageHelper.createSolidImage(3, 3, 200, 200, 200);
        when(mockOp.apply(any())).thenReturn(result);

        OperationCommand cmd = new OperationCommand(model, mockOp);
        cmd.execute();

        verify(mockOp).apply(any());
    }
}

class CommandHistoryTest {

    @Test
    void testEmpty() {
        CommandHistory history = new CommandHistory();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
        assertEquals(0, history.getUndoSize());
    }

    @Test
    void testExecuteAndUndo() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        history.executeCommand(new OperationCommand(model, new InvertOperation()));
        assertTrue(history.canUndo());
        assertEquals(1, history.getUndoSize());

        history.undo();
        assertFalse(history.canUndo());
        assertTrue(history.canRedo());
    }

    @Test
    void testRedo() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        history.executeCommand(new OperationCommand(model, new InvertOperation()));
        history.undo();
        assertTrue(history.canRedo());
        history.redo();
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void testRedoClearedOnNewAction() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        history.executeCommand(new OperationCommand(model, new InvertOperation()));
        history.undo();
        assertTrue(history.canRedo());

        // New action clears redo
        history.executeCommand(new OperationCommand(model, new GrayscaleOperation()));
        assertFalse(history.canRedo());
    }

    @Test
    void testMultipleUndoRedo() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();

        history.executeCommand(new OperationCommand(model, new InvertOperation()));
        history.executeCommand(new OperationCommand(model, new GrayscaleOperation()));
        history.executeCommand(new OperationCommand(model, new BrightnessOperation(50)));
        assertEquals(3, history.getUndoSize());

        history.undo();
        history.undo();
        assertEquals(1, history.getUndoSize());
        assertEquals(2, history.getRedoSize());
    }

    @Test
    void testClear() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        history.executeCommand(new OperationCommand(model, new InvertOperation()));
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void testUndoEmptyReturnsFalse() {
        CommandHistory history = new CommandHistory();
        assertFalse(history.undo());
    }

    @Test
    void testRedoEmptyReturnsFalse() {
        CommandHistory history = new CommandHistory();
        assertFalse(history.redo());
    }

    @Test
    void testNullCommand() {
        CommandHistory history = new CommandHistory();
        assertThrows(IllegalArgumentException.class, () -> history.executeCommand(null));
    }

    @Test
    void testMaxHistorySize() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory(3);

        for (int i = 0; i < 5; i++) {
            history.executeCommand(new OperationCommand(model, new InvertOperation()));
        }

        assertEquals(3, history.getUndoSize());
    }

    @Test
    void testGetUndoDescription() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        assertNull(history.getUndoDescription());

        history.executeCommand(new OperationCommand(model, new GrayscaleOperation()));
        assertEquals("Grayscale", history.getUndoDescription());
    }

    @Test
    void testGetRedoDescription() {
        ImageModel model = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        CommandHistory history = new CommandHistory();
        assertNull(history.getRedoDescription());

        history.executeCommand(new OperationCommand(model, new GrayscaleOperation()));
        history.undo();
        assertEquals("Grayscale", history.getRedoDescription());
    }
}
