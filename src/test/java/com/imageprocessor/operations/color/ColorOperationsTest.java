package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrayscaleOperationTest {

    @Test
    void testWhite() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 255, 255);
        ImageModel result = new GrayscaleOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(255, p.getR());
        assertEquals(p.getR(), p.getG());
        assertEquals(p.getG(), p.getB());
    }

    @Test
    void testBlack() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 0);
        ImageModel result = new GrayscaleOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(0, p.getR());
    }

    @Test
    void testRed() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 0, 0);
        ImageModel result = new GrayscaleOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(76, p.getR()); // 0.299 * 255
        assertEquals(p.getR(), p.getG());
    }

    @Test
    void testGreen() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 255, 0);
        ImageModel result = new GrayscaleOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(150, p.getR()); // 0.587 * 255
    }

    @Test
    void testBlue() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 255);
        ImageModel result = new GrayscaleOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(29, p.getR()); // 0.114 * 255
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 150, 200, 128));
        ImageModel result = new GrayscaleOperation().apply(src);
        assertEquals(128, result.getPixel(0, 0).getA());
    }

    @Test
    void testDoesNotModifySource() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        new GrayscaleOperation().apply(src);
        assertEquals(100, src.getPixel(0, 0).getR());
    }

    @Test
    void testName() {
        assertEquals("Grayscale", new GrayscaleOperation().getName());
    }
}

class SepiaOperationTest {

    @Test
    void testSepiaBlack() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 0);
        ImageModel result = new SepiaOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(0, p.getR());
        assertEquals(0, p.getG());
        assertEquals(0, p.getB());
    }

    @Test
    void testSepiaWhite() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 255, 255);
        ImageModel result = new SepiaOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        // Sepia on white should produce warm tones: R > G > B
        assertTrue(p.getR() >= p.getG());
        assertTrue(p.getG() >= p.getB());
    }

    @Test
    void testSepiaWarmTone() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 128, 128, 128);
        ImageModel result = new SepiaOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertTrue(p.getR() > p.getB());
    }

    @Test
    void testSepiaClamps() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 255, 255);
        ImageModel result = new SepiaOperation().apply(src);
        Pixel p = result.getPixel(0, 0);
        assertTrue(p.getR() <= 255);
        assertTrue(p.getG() <= 255);
        assertTrue(p.getB() <= 255);
    }

    @Test
    void testName() {
        assertEquals("Sepia", new SepiaOperation().getName());
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(5, 7, 100, 100, 100);
        ImageModel result = new SepiaOperation().apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(7, result.getHeight());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 150, 200, 100));
        ImageModel result = new SepiaOperation().apply(src);
        assertEquals(100, result.getPixel(0, 0).getA());
    }

    @Test
    void testDoesNotModifySource() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        Pixel original = src.getPixel(0, 0);
        new SepiaOperation().apply(src);
        assertEquals(original, src.getPixel(0, 0));
    }
}

class BrightnessOperationTest {

    @Test
    void testIncreaseBrightness() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        ImageModel result = new BrightnessOperation(50).apply(src);
        assertEquals(150, result.getPixel(0, 0).getR());
    }

    @Test
    void testDecreaseBrightness() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        ImageModel result = new BrightnessOperation(-50).apply(src);
        assertEquals(50, result.getPixel(0, 0).getR());
    }

    @Test
    void testZeroBrightness() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 100, 100);
        ImageModel result = new BrightnessOperation(0).apply(src);
        assertEquals(100, result.getPixel(0, 0).getR());
    }

    @Test
    void testClampHigh() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 250, 250, 250);
        ImageModel result = new BrightnessOperation(50).apply(src);
        assertEquals(255, result.getPixel(0, 0).getR());
    }

    @Test
    void testClampLow() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 10, 10, 10);
        ImageModel result = new BrightnessOperation(-50).apply(src);
        assertEquals(0, result.getPixel(0, 0).getR());
    }

    @Test
    void testGetDelta() {
        assertEquals(50, new BrightnessOperation(50).getDelta());
    }

    @Test
    void testDeltaClamped() {
        assertEquals(255, new BrightnessOperation(300).getDelta());
        assertEquals(-255, new BrightnessOperation(-300).getDelta());
    }

    @Test
    void testName() {
        assertTrue(new BrightnessOperation(50).getName().contains("+50"));
        assertTrue(new BrightnessOperation(-30).getName().contains("-30"));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 100, 100, 128));
        ImageModel result = new BrightnessOperation(50).apply(src);
        assertEquals(128, result.getPixel(0, 0).getA());
    }

    @Test
    void testMaxBrightness() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 0);
        ImageModel result = new BrightnessOperation(255).apply(src);
        assertEquals(255, result.getPixel(0, 0).getR());
    }
}

class ContrastOperationTest {

    @Test
    void testIncreaseContrast() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 200, 200);
        ImageModel result = new ContrastOperation(2.0).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertTrue(p.getR() > 200);
    }

    @Test
    void testDecreaseContrast() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 200, 200);
        ImageModel result = new ContrastOperation(0.5).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertTrue(p.getR() < 200);
    }

    @Test
    void testMiddleGrayUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 128, 128, 128);
        ImageModel result = new ContrastOperation(2.0).apply(src);
        assertEquals(128, result.getPixel(0, 0).getR());
    }

    @Test
    void testZeroContrast() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 100, 50);
        ImageModel result = new ContrastOperation(0.0).apply(src);
        assertEquals(128, result.getPixel(0, 0).getR());
    }

    @Test
    void testHighContrastClamps() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 250, 250, 250);
        ImageModel result = new ContrastOperation(3.0).apply(src);
        assertTrue(result.getPixel(0, 0).getR() <= 255);
    }

    @Test
    void testGetFactor() {
        assertEquals(1.5, new ContrastOperation(1.5).getFactor());
    }

    @Test
    void testFactorClamped() {
        assertEquals(0.0, new ContrastOperation(-1.0).getFactor());
    }

    @Test
    void testName() {
        assertTrue(new ContrastOperation(1.5).getName().contains("1.50"));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 100, 100, 64));
        ImageModel result = new ContrastOperation(2.0).apply(src);
        assertEquals(64, result.getPixel(0, 0).getA());
    }

    @Test
    void testPreservesDimensions() {
        ImageModel src = TestImageHelper.createSolidImage(5, 7, 100, 100, 100);
        ImageModel result = new ContrastOperation(1.5).apply(src);
        assertEquals(5, result.getWidth());
        assertEquals(7, result.getHeight());
    }
}

class InvertOperationTest {

    @Test
    void testInvertBlack() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 0);
        ImageModel result = new InvertOperation().apply(src);
        assertEquals(255, result.getPixel(0, 0).getR());
    }

    @Test
    void testInvertWhite() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 255, 255);
        ImageModel result = new InvertOperation().apply(src);
        assertEquals(0, result.getPixel(0, 0).getR());
    }

    @Test
    void testDoubleInvertIsIdentity() {
        ImageModel src = TestImageHelper.createColorTestImage(5, 5);
        InvertOperation op = new InvertOperation();
        ImageModel result = op.apply(op.apply(src));
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                assertEquals(src.getPixel(x, y), result.getPixel(x, y));
            }
        }
    }

    @Test
    void testInvertMidGray() {
        ImageModel src = TestImageHelper.createSolidImage(1, 1, 128, 128, 128);
        ImageModel result = new InvertOperation().apply(src);
        assertEquals(127, result.getPixel(0, 0).getR());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 150, 200, 128));
        ImageModel result = new InvertOperation().apply(src);
        assertEquals(128, result.getPixel(0, 0).getA());
    }

    @Test
    void testName() {
        assertEquals("Invert", new InvertOperation().getName());
    }
}

class ChannelIsolationOperationTest {

    @Test
    void testRedChannel() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        ImageModel result = new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.RED).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(100, p.getR());
        assertEquals(0, p.getG());
        assertEquals(0, p.getB());
    }

    @Test
    void testGreenChannel() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        ImageModel result = new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.GREEN).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(0, p.getR());
        assertEquals(150, p.getG());
        assertEquals(0, p.getB());
    }

    @Test
    void testBlueChannel() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 100, 150, 200);
        ImageModel result = new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.BLUE).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(0, p.getR());
        assertEquals(0, p.getG());
        assertEquals(200, p.getB());
    }

    @Test
    void testNullChannel() {
        assertThrows(IllegalArgumentException.class,
                () -> new ChannelIsolationOperation(null));
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(100, 150, 200, 128));
        ImageModel result = new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.RED).apply(src);
        assertEquals(128, result.getPixel(0, 0).getA());
    }

    @Test
    void testGetChannel() {
        var op = new ChannelIsolationOperation(ChannelIsolationOperation.Channel.GREEN);
        assertEquals(ChannelIsolationOperation.Channel.GREEN, op.getChannel());
    }

    @Test
    void testBlackImage() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 0, 0, 0);
        ImageModel result = new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.RED).apply(src);
        assertEquals(0, result.getPixel(0, 0).getR());
    }

    @Test
    void testName() {
        assertTrue(new ChannelIsolationOperation(
                ChannelIsolationOperation.Channel.RED).getName().contains("RED"));
    }

    @Test
    void testAllChannelsSeparately() {
        ImageModel src = TestImageHelper.createSolidImage(1, 1, 10, 20, 30);
        for (ChannelIsolationOperation.Channel ch : ChannelIsolationOperation.Channel.values()) {
            ImageModel result = new ChannelIsolationOperation(ch).apply(src);
            assertNotNull(result);
        }
    }
}

class HueShiftOperationTest {

    @Test
    void testZeroShift() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 0, 0);
        ImageModel result = new HueShiftOperation(0).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(255, p.getR(), 2);
        assertEquals(0, p.getG(), 2);
        assertEquals(0, p.getB(), 2);
    }

    @Test
    void test120DegreeShift() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 0, 0);
        ImageModel result = new HueShiftOperation(120).apply(src);
        Pixel p = result.getPixel(0, 0);
        // Red shifted 120° -> Green
        assertEquals(0, p.getR(), 5);
        assertEquals(255, p.getG(), 5);
    }

    @Test
    void test360DegreeShiftIsIdentity() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 100, 50);
        ImageModel result = new HueShiftOperation(360).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(200, p.getR(), 2);
        assertEquals(100, p.getG(), 2);
        assertEquals(50, p.getB(), 2);
    }

    @Test
    void testNegativeShift() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 0, 0);
        ImageModel result = new HueShiftOperation(-120).apply(src);
        Pixel p = result.getPixel(0, 0);
        // Red shifted -120° -> Blue
        assertEquals(0, p.getR(), 5);
        assertEquals(0, p.getG(), 5);
        assertEquals(255, p.getB(), 5);
    }

    @Test
    void testGrayUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 128, 128, 128);
        ImageModel result = new HueShiftOperation(90).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(128, p.getR(), 2);
        assertEquals(128, p.getG(), 2);
        assertEquals(128, p.getB(), 2);
    }

    @Test
    void testGetDegrees() {
        assertEquals(45.0, new HueShiftOperation(45).getDegrees());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(200, 100, 50, 100));
        ImageModel result = new HueShiftOperation(90).apply(src);
        assertEquals(100, result.getPixel(0, 0).getA());
    }

    @Test
    void testName() {
        assertTrue(new HueShiftOperation(90).getName().contains("90"));
    }
}

class SaturationOperationTest {

    @Test
    void testZeroSaturation() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 255, 0, 0);
        ImageModel result = new SaturationOperation(0).apply(src);
        Pixel p = result.getPixel(0, 0);
        // Should be grayscale
        assertEquals(p.getR(), p.getG(), 2);
        assertEquals(p.getG(), p.getB(), 2);
    }

    @Test
    void testIdentitySaturation() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 100, 50);
        ImageModel result = new SaturationOperation(1.0).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(200, p.getR(), 2);
        assertEquals(100, p.getG(), 2);
        assertEquals(50, p.getB(), 2);
    }

    @Test
    void testIncreaseSaturation() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 200, 150, 100);
        ImageModel result = new SaturationOperation(2.0).apply(src);
        Pixel p = result.getPixel(0, 0);
        // Higher saturation color should have wider spread between channels
        int rangeOriginal = 200 - 100;
        int rangeResult = p.getR() - p.getB();
        assertTrue(rangeResult >= rangeOriginal);
    }

    @Test
    void testGrayUnchanged() {
        ImageModel src = TestImageHelper.createSolidImage(3, 3, 128, 128, 128);
        ImageModel result = new SaturationOperation(3.0).apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(128, p.getR(), 2);
    }

    @Test
    void testGetFactor() {
        assertEquals(1.5, new SaturationOperation(1.5).getFactor());
    }

    @Test
    void testFactorClamped() {
        assertEquals(0.0, new SaturationOperation(-1.0).getFactor());
    }

    @Test
    void testPreservesAlpha() {
        ImageModel src = new ImageModel(1, 1);
        src.setPixel(0, 0, new Pixel(200, 100, 50, 64));
        ImageModel result = new SaturationOperation(1.5).apply(src);
        assertEquals(64, result.getPixel(0, 0).getA());
    }

    @Test
    void testName() {
        assertTrue(new SaturationOperation(1.5).getName().contains("1.50"));
    }
}
