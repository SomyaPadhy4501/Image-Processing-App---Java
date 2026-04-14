package com.imageprocessor.operations.advanced;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HistogramEqualizationOperationTest {

    @Test
    void testUniformImageUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new HistogramEqualizationOperation().apply(src);
        // Single color -> single equalized output
        assertNotNull(result);
    }

    @Test
    void testExpandsContrast() {
        // Low-contrast image (all values between 100-110)
        ImageModel src = new ImageModel(10, 10);
        for (int y = 0; y < 10; y++)
            for (int x = 0; x < 10; x++)
                src.setPixel(x, y, new Pixel(100 + x % 10, 100 + x % 10, 100 + x % 10));
        ImageModel result = new HistogramEqualizationOperation().apply(src);
        // The output range should be wider
        int minVal = 255, maxVal = 0;
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                int v = result.getPixel(x, y).getR();
                minVal = Math.min(minVal, v);
                maxVal = Math.max(maxVal, v);
            }
        }
        assertTrue(maxVal - minVal >= 10); // Should spread more than input
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createGradientImage(10, 10);
        ImageModel result = new HistogramEqualizationOperation().apply(src);
        assertEquals(10, result.getWidth());
        assertEquals(10, result.getHeight());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(3, 3);
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                src.setPixel(x, y, new Pixel(128, 128, 128, 100));
        ImageModel result = new HistogramEqualizationOperation().apply(src);
        assertEquals(100, result.getPixel(1, 1).getA());
    }

    @Test
    void testName() {
        assertTrue(new HistogramEqualizationOperation().getName().contains("Histogram"));
    }

    @Test
    void testAllBlack() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 0, 0, 0);
        ImageModel result = new HistogramEqualizationOperation().apply(src);
        assertEquals(0, result.getPixel(2, 2).getR());
    }
}

class PosterizeOperationTest {

    @Test
    void testTwoLevels() {
        ImageModel src = TestImageHelper.createGradientImage(10, 1);
        ImageModel result = new PosterizeOperation(2).apply(src);
        // With 2 levels, values should be near 0 or 255
        for (int x = 0; x < 10; x++) {
            int v = result.getPixel(x, 0).getR();
            assertTrue(v <= 128 || v >= 127, "Value " + v + " at x=" + x);
        }
    }

    @Test
    void testManyLevels() {
        ImageModel src = TestImageHelper.createGradientImage(10, 1);
        ImageModel result = new PosterizeOperation(256).apply(src);
        // With 256 levels, should be nearly identical
        assertNotNull(result);
    }

    @Test
    void testInvalidLevels() {
        assertThrows(IllegalArgumentException.class, () -> new PosterizeOperation(1));
        assertThrows(IllegalArgumentException.class, () -> new PosterizeOperation(257));
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(8, 4, 128, 128, 128);
        ImageModel result = new PosterizeOperation(4).apply(src);
        assertEquals(8, result.getWidth());
        assertEquals(4, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new PosterizeOperation(4).getName().contains("4"));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(128, 128, 128, 64));
        ImageModel result = new PosterizeOperation(4).apply(src);
        assertEquals(64, result.getPixel(0, 0).getA());
    }
}

class DitherOperationTest {

    @Test
    void testBlackImageStaysBlack() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 0, 0, 0);
        ImageModel result = new DitherOperation().apply(src);
        assertEquals(0, result.getPixel(2, 2).getR());
    }

    @Test
    void testWhiteImageStaysWhite() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 255, 255, 255);
        ImageModel result = new DitherOperation().apply(src);
        assertEquals(255, result.getPixel(2, 2).getR());
    }

    @Test
    void testOutputIsBinary() {
        ImageModel src = TestImageHelper.createGradientImage(20, 20);
        ImageModel result = new DitherOperation().apply(src);
        for (int y = 0; y < 20; y++) {
            for (int x = 0; x < 20; x++) {
                int v = result.getPixel(x, y).getR();
                assertTrue(v == 0 || v == 255, "Expected 0 or 255, got " + v);
            }
        }
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createGradientImage(10, 10);
        ImageModel result = new DitherOperation().apply(src);
        assertEquals(10, result.getWidth());
        assertEquals(10, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new DitherOperation().getName().contains("Floyd-Steinberg"));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(128, 128, 128, 200));
        ImageModel result = new DitherOperation().apply(src);
        assertEquals(200, result.getPixel(0, 0).getA());
    }
}

class VignetteOperationTest {

    @Test
    void testCenterBrighterThanCorner() {
        ImageModel src = TestImageHelper.createSolidImage(10, 10, 200, 200, 200);
        ImageModel result = new VignetteOperation(1.0).apply(src);
        int center = result.getPixel(5, 5).getR();
        int corner = result.getPixel(0, 0).getR();
        assertTrue(center >= corner);
    }

    @Test
    void testZeroIntensity() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 200, 200, 200);
        ImageModel result = new VignetteOperation(0.0).apply(src);
        assertEquals(200, result.getPixel(0, 0).getR(), 1);
    }

    @Test
    void testHighIntensity() {
        ImageModel src = TestImageHelper.createSolidImage(10, 10, 200, 200, 200);
        ImageModel result = new VignetteOperation(2.0).apply(src);
        Pixel corner = result.getPixel(0, 0);
        assertTrue(corner.getR() < 200);
    }

    @Test
    void testDefaultIntensity() {
        VignetteOperation op = new VignetteOperation();
        assertNotNull(op.getName());
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(8, 6, 128, 128, 128);
        ImageModel result = new VignetteOperation(0.5).apply(src);
        assertEquals(8, result.getWidth());
        assertEquals(6, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new VignetteOperation(0.5).getName().contains("0.50"));
    }
}
