package com.imageprocessor.controller;

import com.imageprocessor.factory.OperationType;
import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import com.imageprocessor.operations.color.GrayscaleOperation;
import com.imageprocessor.operations.color.InvertOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageControllerTest {

    private ImageController controller;

    @BeforeEach
    void setUp() {
        controller = new ImageController();
    }

    @Test
    void testInitialState() {
        assertFalse(controller.hasImage());
        assertNull(controller.getModel());
        assertFalse(controller.canUndo());
        assertFalse(controller.canRedo());
    }

    @Test
    void testLoadImage(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(10, 10, 128, 128, 128);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);

        controller.loadImage(file);
        assertTrue(controller.hasImage());
        assertEquals(10, controller.getModel().getWidth());
    }

    @Test
    void testLoadClearsHistory(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(10, 10, 128, 128, 128);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);

        controller.loadImage(file);
        controller.applyOperation(new GrayscaleOperation());
        assertTrue(controller.canUndo());

        controller.loadImage(file);
        assertFalse(controller.canUndo());
    }

    @Test
    void testSaveImage(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(10, 10, 128, 128, 128);
        File loadFile = tempDir.resolve("input.png").toFile();
        img.saveToFile(loadFile);

        controller.loadImage(loadFile);
        File saveFile = tempDir.resolve("output.png").toFile();
        controller.saveImage(saveFile);
        assertTrue(saveFile.exists());
    }

    @Test
    void testSaveWithoutImageThrows() {
        assertThrows(IllegalStateException.class,
                () -> controller.saveImage(new File("test.png")));
    }

    @Test
    void testApplyOperation(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 150, 200);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        controller.applyOperation(new GrayscaleOperation());
        Pixel p = controller.getModel().getPixel(0, 0);
        assertEquals(p.getR(), p.getG());
    }

    @Test
    void testApplyOperationByType(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        controller.applyOperation(OperationType.INVERT, null);
        assertEquals(155, controller.getModel().getPixel(0, 0).getR());
    }

    @Test
    void testApplyWithoutImageThrows() {
        assertThrows(IllegalStateException.class,
                () -> controller.applyOperation(new GrayscaleOperation()));
    }

    @Test
    void testUndo(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        Pixel before = controller.getModel().getPixel(0, 0);
        controller.applyOperation(new InvertOperation());
        assertTrue(controller.canUndo());
        controller.undo();
        assertEquals(before, controller.getModel().getPixel(0, 0));
    }

    @Test
    void testRedo(@TempDir Path tempDir) throws IOException {
        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        controller.applyOperation(new InvertOperation());
        Pixel afterOp = controller.getModel().getPixel(0, 0);
        controller.undo();
        assertTrue(controller.canRedo());
        controller.redo();
        assertEquals(afterOp, controller.getModel().getPixel(0, 0));
    }

    @Test
    void testCallback(@TempDir Path tempDir) throws IOException {
        boolean[] called = {false};
        controller.setOnImageChanged(() -> called[0] = true);

        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        assertTrue(called[0]);
    }

    @Test
    void testHistoryCallback(@TempDir Path tempDir) throws IOException {
        boolean[] called = {false};
        controller.setOnHistoryChanged(() -> called[0] = true);

        ImageModel img = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        File file = tempDir.resolve("test.png").toFile();
        img.saveToFile(file);
        controller.loadImage(file);

        assertTrue(called[0]);
    }
}
