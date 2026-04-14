package com.imageprocessor.operations.transform;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RotateCWOperationTest {

    @Test
    void testDimensionsSwapped() {
        ImageModel src = new ImageModel(4, 3);
        ImageModel result = new RotateCWOperation().apply(src);
        assertEquals(3, result.getWidth());
        assertEquals(4, result.getHeight());
    }

    @Test
    void testPixelMapping() {
        ImageModel src = new ImageModel(3, 2);
        src.setPixel(0, 0, new Pixel(255, 0, 0));   // Top-left -> Top-right
        ImageModel result = new RotateCWOperation().apply(src);
        assertEquals(new Pixel(255, 0, 0), result.getPixel(1, 0));
    }

    @Test
    void testFourRotationsIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(4, 4);
        RotateCWOperation op = new RotateCWOperation();
        ImageModel result = op.apply(op.apply(op.apply(op.apply(src))));
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++)
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
    }

    @Test
    void testName() {
        assertTrue(new RotateCWOperation().getName().contains("CW"));
    }

    @Test
    void testSinglePixel() {
        ImageModel src = TestImageHelper.createSinglePixel(100, 150, 200);
        ImageModel result = new RotateCWOperation().apply(src);
        assertEquals(new Pixel(100, 150, 200), result.getPixel(0, 0));
    }
}

class RotateCCWOperationTest {

    @Test
    void testDimensionsSwapped() {
        ImageModel src = new ImageModel(4, 3);
        ImageModel result = new RotateCCWOperation().apply(src);
        assertEquals(3, result.getWidth());
        assertEquals(4, result.getHeight());
    }

    @Test
    void testFourRotationsIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(4, 4);
        RotateCCWOperation op = new RotateCCWOperation();
        ImageModel result = op.apply(op.apply(op.apply(op.apply(src))));
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++)
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
    }

    @Test
    void testCWThenCCWIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(4, 3);
        ImageModel result = new RotateCCWOperation().apply(new RotateCWOperation().apply(src));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 4; x++)
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
    }

    @Test
    void testName() {
        assertTrue(new RotateCCWOperation().getName().contains("CCW"));
    }

    @Test
    void testSinglePixel() {
        ImageModel src = TestImageHelper.createSinglePixel(100, 150, 200);
        ImageModel result = new RotateCCWOperation().apply(src);
        assertEquals(new Pixel(100, 150, 200), result.getPixel(0, 0));
    }
}

class HorizontalFlipOperationTest {

    @Test
    void testFlip() {
        ImageModel src = new ImageModel(3, 1);
        src.setPixel(0, 0, new Pixel(255, 0, 0));
        src.setPixel(2, 0, new Pixel(0, 0, 255));
        ImageModel result = new HorizontalFlipOperation().apply(src);
        assertEquals(new Pixel(0, 0, 255), result.getPixel(0, 0));
        assertEquals(new Pixel(255, 0, 0), result.getPixel(2, 0));
    }

    @Test
    void testDoubleFlipIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(4, 4);
        HorizontalFlipOperation op = new HorizontalFlipOperation();
        ImageModel result = op.apply(op.apply(src));
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++)
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = new ImageModel(5, 3);
        ImageModel result = new HorizontalFlipOperation().apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(3, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new HorizontalFlipOperation().getName().contains("Horizontal"));
    }
}

class VerticalFlipOperationTest {

    @Test
    void testFlip() {
        ImageModel src = new ImageModel(1, 3);
        src.setPixel(0, 0, new Pixel(255, 0, 0));
        src.setPixel(0, 2, new Pixel(0, 0, 255));
        ImageModel result = new VerticalFlipOperation().apply(src);
        assertEquals(new Pixel(0, 0, 255), result.getPixel(0, 0));
        assertEquals(new Pixel(255, 0, 0), result.getPixel(0, 2));
    }

    @Test
    void testDoubleFlipIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(4, 4);
        VerticalFlipOperation op = new VerticalFlipOperation();
        ImageModel result = op.apply(op.apply(src));
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++)
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = new ImageModel(5, 3);
        ImageModel result = new VerticalFlipOperation().apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(3, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new VerticalFlipOperation().getName().contains("Vertical"));
    }
}

class CropOperationTest {

    @Test
    void testBasicCrop() {
        ImageModel src = TestImageHelper.createColorTestImage(10, 10);
        ImageModel result = new CropOperation(2, 2, 5, 5).apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(5, result.getHeight());
        assertEquals(src.getPixel(2, 2), result.getPixel(0, 0));
    }

    @Test
    void testFullImageCrop() {
        ImageModel src = TestImageHelper.createColorTestImage(10, 10);
        ImageModel result = new CropOperation(0, 0, 10, 10).apply(src);
        assertEquals(10, result.getWidth());
        assertEquals(10, result.getHeight());
    }

    @Test
    void testCropClampsToBounds() {
        ImageModel src = TestImageHelper.createSolidImage(10, 10, 128, 128, 128);
        ImageModel result = new CropOperation(5, 5, 20, 20).apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(5, result.getHeight());
    }

    @Test
    void testInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new CropOperation(0, 0, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> new CropOperation(0, 0, 5, -1));
    }

    @Test
    void testNegativeStart() {
        assertThrows(IllegalArgumentException.class, () -> new CropOperation(-1, 0, 5, 5));
    }

    @Test
    void testOutOfBoundsCrop() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        assertThrows(IllegalArgumentException.class,
                () -> new CropOperation(10, 10, 5, 5).apply(src));
    }

    @Test
    void testName() {
        assertTrue(new CropOperation(0, 0, 5, 5).getName().contains("5x5"));
    }

    @Test
    void testCropCorner() {
        ImageModel src = TestImageHelper.createColorTestImage(10, 10);
        src.setPixel(9, 9, new Pixel(1, 2, 3));
        ImageModel result = new CropOperation(9, 9, 1, 1).apply(src);
        assertEquals(new Pixel(1, 2, 3), result.getPixel(0, 0));
    }
}

class ResizeOperationTest {

    @Test
    void testUpscale() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        ImageModel result = new ResizeOperation(10, 10).apply(src);
        assertEquals(10, result.getWidth());
        assertEquals(10, result.getHeight());
        assertEquals(100, result.getPixel(5, 5).getR(), 1);
    }

    @Test
    void testDownscale() {
        ImageModel src = TestImageHelper.createSolidImage(10, 10, 100, 100, 100);
        ImageModel result = new ResizeOperation(5, 5).apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(5, result.getHeight());
    }

    @Test
    void testSameSize() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new ResizeOperation(5, 5).apply(src);
        assertEquals(128, result.getPixel(2, 2).getR(), 1);
    }

    @Test
    void testInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new ResizeOperation(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new ResizeOperation(5, -1));
    }

    @Test
    void testSolidColorPreserved() {
        ImageModel src = TestImageHelper.createSolidImage(10, 10, 200, 150, 100);
        ImageModel result = new ResizeOperation(20, 20).apply(src);
        Pixel p = result.getPixel(10, 10);
        assertEquals(200, p.getR(), 1);
        assertEquals(150, p.getG(), 1);
        assertEquals(100, p.getB(), 1);
    }

    @Test
    void testNonSquareResize() {
        ImageModel src = TestImageHelper.createSolidImage(10, 5, 100, 100, 100);
        ImageModel result = new ResizeOperation(20, 10).apply(src);
        assertEquals(20, result.getWidth());
        assertEquals(10, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new ResizeOperation(100, 200).getName().contains("100x200"));
    }

    @Test
    void testResize1x1() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new ResizeOperation(1, 1).apply(src);
        assertEquals(1, result.getWidth());
    }
}
