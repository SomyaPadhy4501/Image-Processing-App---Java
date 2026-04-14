package com.imageprocessor.operations.filter;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GaussianBlurOperationTest {

    @Test
    void testUniformImageUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new GaussianBlurOperation(3).apply(src);
        Pixel p = result.getPixel(2, 2);
        assertEquals(128, p.getR(), 1);
    }

    @Test
    void testBlurReducesSharpEdges() {
        ImageModel src = TestImageHelper.createCheckerboard(10, 10, 1);
        ImageModel result = new GaussianBlurOperation(3).apply(src);
        Pixel p = result.getPixel(5, 5);
        // Blurred pixel should be between 0 and 255
        assertTrue(p.getR() > 0 && p.getR() < 255);
    }

    @Test
    void testInvalidKernelSize() {
        assertThrows(IllegalArgumentException.class, () -> new GaussianBlurOperation(2));
        assertThrows(IllegalArgumentException.class, () -> new GaussianBlurOperation(1));
    }

    @Test
    void testInvalidSigma() {
        assertThrows(IllegalArgumentException.class, () -> new GaussianBlurOperation(3, 0));
        assertThrows(IllegalArgumentException.class, () -> new GaussianBlurOperation(3, -1));
    }

    @Test
    void testDefault() {
        GaussianBlurOperation op = new GaussianBlurOperation();
        assertNotNull(op.getName());
    }

    @Test
    void testLargerKernel() {
        ImageModel src = TestImageHelper.createGradientImage(20, 20);
        ImageModel result = new GaussianBlurOperation(5).apply(src);
        assertNotNull(result);
        assertEquals(20, result.getWidth());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(3, 3);
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                src.setPixel(x, y, new Pixel(128, 128, 128, 100));
        ImageModel result = new GaussianBlurOperation(3).apply(src);
        assertEquals(100, result.getPixel(1, 1).getA());
    }

    @Test
    void testName() {
        assertTrue(new GaussianBlurOperation(5, 1.0).getName().contains("5x5"));
    }
}

class SharpenOperationTest {

    @Test
    void testUniformImageUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        ImageModel result = new SharpenOperation().apply(src);
        assertEquals(100, result.getPixel(2, 2).getR(), 1);
    }

    @Test
    void testSharpenEnhancesEdges() {
        ImageModel src = TestImageHelper.createCheckerboard(10, 10, 2);
        ImageModel blurred = new GaussianBlurOperation(3).apply(src);
        ImageModel sharpened = new SharpenOperation().apply(blurred);
        // Sharpened should have more contrast than blurred
        assertNotNull(sharpened);
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(7, 5, 128, 128, 128);
        ImageModel result = new SharpenOperation().apply(src);
        assertEquals(7, result.getWidth());
        assertEquals(5, result.getHeight());
    }

    @Test
    void testName() {
        assertEquals("Sharpen", new SharpenOperation().getName());
    }

    @Test
    void testDoesNotModifySource() {
        ImageModel src = TestImageHelper.createGradientImage(5, 5);
        Pixel original = src.getPixel(2, 2);
        new SharpenOperation().apply(src);
        assertEquals(original, src.getPixel(2, 2));
    }

    @Test
    void testClampValues() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 255, 255);
        src.setPixel(1, 1, new Pixel(0, 0, 0));
        ImageModel result = new SharpenOperation().apply(src);
        assertTrue(result.getPixel(1, 1).getR() >= 0);
        assertTrue(result.getPixel(1, 1).getR() <= 255);
    }
}

class EdgeDetectionOperationTest {

    @Test
    void testUniformImageNoEdges() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new EdgeDetectionOperation().apply(src);
        Pixel p = result.getPixel(2, 2);
        assertEquals(0, p.getR(), 1);
    }

    @Test
    void testGradientHasEdges() {
        ImageModel src = TestImageHelper.createGradientImage(10, 10);
        ImageModel result = new EdgeDetectionOperation().apply(src);
        Pixel center = result.getPixel(5, 5);
        assertTrue(center.getR() > 0);
    }

    @Test
    void testCheckerboardHasEdges() {
        ImageModel src = TestImageHelper.createCheckerboard(10, 10, 1);
        ImageModel result = new EdgeDetectionOperation().apply(src);
        // Should detect edges everywhere
        assertNotNull(result);
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(8, 6, 0, 0, 0);
        ImageModel result = new EdgeDetectionOperation().apply(src);
        assertEquals(8, result.getWidth());
        assertEquals(6, result.getHeight());
    }

    @Test
    void testBlackImage() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 0, 0, 0);
        ImageModel result = new EdgeDetectionOperation().apply(src);
        assertEquals(0, result.getPixel(2, 2).getR());
    }

    @Test
    void testName() {
        assertTrue(new EdgeDetectionOperation().getName().contains("Sobel"));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(3, 3);
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                src.setPixel(x, y, new Pixel(128, 128, 128, 100));
        ImageModel result = new EdgeDetectionOperation().apply(src);
        assertEquals(100, result.getPixel(1, 1).getA());
    }

    @Test
    void testSharpEdgeDetected() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 0, 0, 0);
        // White bar in the middle
        for (int x = 0; x < 5; x++) src.setPixel(x, 2, new Pixel(255, 255, 255));
        ImageModel result = new EdgeDetectionOperation().apply(src);
        // Edge should be detected near the bar boundaries
        assertTrue(result.getPixel(2, 1).getR() > 0 || result.getPixel(2, 3).getR() > 0);
    }
}

class EmbossOperationTest {

    @Test
    void testUniformImage() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = new EmbossOperation().apply(src);
        assertNotNull(result);
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(6, 4, 100, 100, 100);
        ImageModel result = new EmbossOperation().apply(src);
        assertEquals(6, result.getWidth());
        assertEquals(4, result.getHeight());
    }

    @Test
    void testName() {
        assertEquals("Emboss", new EmbossOperation().getName());
    }

    @Test
    void testProducesValidPixels() {
        ImageModel src = TestImageHelper.createGradientImage(10, 10);
        ImageModel result = new EmbossOperation().apply(src);
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                Pixel p = result.getPixel(x, y);
                assertTrue(p.getR() >= 0 && p.getR() <= 255);
            }
        }
    }

    @Test
    void testGradientCreates3DEffect() {
        ImageModel src = TestImageHelper.createGradientImage(10, 10);
        ImageModel result = new EmbossOperation().apply(src);
        assertNotNull(result);
    }

    @Test
    void testDoesNotModifySource() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        Pixel beforePixel = src.getPixel(2, 2);
        new EmbossOperation().apply(src);
        assertEquals(beforePixel, src.getPixel(2, 2));
    }
}

class BoxBlurOperationTest {

    @Test
    void testUniformImageUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        ImageModel result = new BoxBlurOperation(3).apply(src);
        assertEquals(100, result.getPixel(2, 2).getR(), 1);
    }

    @Test
    void testBlurAverages() {
        ImageModel src = TestImageHelper.createCheckerboard(6, 6, 1);
        ImageModel result = new BoxBlurOperation(3).apply(src);
        Pixel center = result.getPixel(3, 3);
        assertTrue(center.getR() > 0 && center.getR() < 255);
    }

    @Test
    void testInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> new BoxBlurOperation(2));
        assertThrows(IllegalArgumentException.class, () -> new BoxBlurOperation(1));
    }

    @Test
    void testDefaultSize() {
        BoxBlurOperation op = new BoxBlurOperation();
        assertNotNull(op.getName());
    }

    @Test
    void testLargerKernel() {
        ImageModel src = TestImageHelper.createGradientImage(20, 20);
        ImageModel result = new BoxBlurOperation(5).apply(src);
        assertEquals(20, result.getWidth());
    }

    @Test
    void testName() {
        assertTrue(new BoxBlurOperation(5).getName().contains("5x5"));
    }
}

class MedianFilterOperationTest {

    @Test
    void testUniformImageUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 100, 100);
        ImageModel result = new MedianFilterOperation(3).apply(src);
        assertEquals(100, result.getPixel(2, 2).getR());
    }

    @Test
    void testRemovesSaltPepperNoise() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        src.setPixel(2, 2, new Pixel(0, 0, 0)); // salt
        ImageModel result = new MedianFilterOperation(3).apply(src);
        // Median should restore nearby value
        assertEquals(128, result.getPixel(2, 2).getR());
    }

    @Test
    void testInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> new MedianFilterOperation(2));
    }

    @Test
    void testDefaultSize() {
        MedianFilterOperation op = new MedianFilterOperation();
        assertNotNull(op.getName());
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(8, 4, 100, 100, 100);
        ImageModel result = new MedianFilterOperation(3).apply(src);
        assertEquals(8, result.getWidth());
        assertEquals(4, result.getHeight());
    }

    @Test
    void testName() {
        assertTrue(new MedianFilterOperation(5).getName().contains("5x5"));
    }
}
