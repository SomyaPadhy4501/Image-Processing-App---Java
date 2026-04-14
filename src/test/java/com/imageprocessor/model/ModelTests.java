package com.imageprocessor.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PixelTest {

    @Test
    void testConstruction() {
        Pixel p = new Pixel(100, 150, 200, 255);
        assertEquals(100, p.getR());
        assertEquals(150, p.getG());
        assertEquals(200, p.getB());
        assertEquals(255, p.getA());
    }

    @Test
    void testRGBConstructor() {
        Pixel p = new Pixel(100, 150, 200);
        assertEquals(255, p.getA());
    }

    @Test
    void testClamping() {
        Pixel p = new Pixel(-10, 300, 128);
        assertEquals(0, p.getR());
        assertEquals(255, p.getG());
        assertEquals(128, p.getB());
    }

    @Test
    void testClampMethod() {
        assertEquals(0, Pixel.clamp(-5));
        assertEquals(255, Pixel.clamp(300));
        assertEquals(128, Pixel.clamp(128));
    }

    @Test
    void testToARGB() {
        Pixel p = new Pixel(255, 128, 64, 200);
        int argb = p.toARGB();
        assertEquals(200, (argb >> 24) & 0xFF);
        assertEquals(255, (argb >> 16) & 0xFF);
        assertEquals(128, (argb >> 8) & 0xFF);
        assertEquals(64, argb & 0xFF);
    }

    @Test
    void testFromARGB() {
        int argb = (200 << 24) | (100 << 16) | (150 << 8) | 50;
        Pixel p = Pixel.fromARGB(argb);
        assertEquals(100, p.getR());
        assertEquals(150, p.getG());
        assertEquals(50, p.getB());
        assertEquals(200, p.getA());
    }

    @Test
    void testToARGBRoundTrip() {
        Pixel original = new Pixel(123, 45, 67, 89);
        Pixel reconstructed = Pixel.fromARGB(original.toARGB());
        assertEquals(original, reconstructed);
    }

    @Test
    void testToGray() {
        Pixel white = new Pixel(255, 255, 255);
        assertEquals(255, white.toGray());

        Pixel black = new Pixel(0, 0, 0);
        assertEquals(0, black.toGray());

        Pixel red = new Pixel(255, 0, 0);
        assertEquals(76, red.toGray()); // 0.299 * 255 ≈ 76
    }

    @Test
    void testToHSL_Red() {
        Pixel red = new Pixel(255, 0, 0);
        double[] hsl = red.toHSL();
        assertEquals(0, hsl[0], 1.0);   // Hue ~0
        assertEquals(1.0, hsl[1], 0.01); // Full saturation
        assertEquals(0.5, hsl[2], 0.01); // 50% lightness
    }

    @Test
    void testToHSL_Green() {
        Pixel green = new Pixel(0, 255, 0);
        double[] hsl = green.toHSL();
        assertEquals(120, hsl[0], 1.0);
    }

    @Test
    void testToHSL_Blue() {
        Pixel blue = new Pixel(0, 0, 255);
        double[] hsl = blue.toHSL();
        assertEquals(240, hsl[0], 1.0);
    }

    @Test
    void testToHSL_Gray() {
        Pixel gray = new Pixel(128, 128, 128);
        double[] hsl = gray.toHSL();
        assertEquals(0, hsl[1], 0.01); // No saturation
    }

    @Test
    void testFromHSL_RoundTrip() {
        Pixel original = new Pixel(200, 100, 50);
        double[] hsl = original.toHSL();
        Pixel reconstructed = Pixel.fromHSL(hsl[0], hsl[1], hsl[2]);
        assertEquals(original.getR(), reconstructed.getR(), 2);
        assertEquals(original.getG(), reconstructed.getG(), 2);
        assertEquals(original.getB(), reconstructed.getB(), 2);
    }

    @Test
    void testFromHSL_WithAlpha() {
        Pixel p = Pixel.fromHSL(0, 1.0, 0.5, 128);
        assertEquals(128, p.getA());
    }

    @Test
    void testEquality() {
        Pixel a = new Pixel(100, 150, 200, 255);
        Pixel b = new Pixel(100, 150, 200, 255);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void testInequality() {
        Pixel a = new Pixel(100, 150, 200);
        Pixel b = new Pixel(101, 150, 200);
        assertNotEquals(a, b);
    }

    @Test
    void testToString() {
        Pixel p = new Pixel(10, 20, 30, 40);
        assertTrue(p.toString().contains("10"));
        assertTrue(p.toString().contains("20"));
    }
}

class ImageModelTest {

    @Test
    void testCreation() {
        ImageModel model = new ImageModel(100, 50);
        assertEquals(100, model.getWidth());
        assertEquals(50, model.getHeight());
    }

    @Test
    void testInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new ImageModel(0, 10));
        assertThrows(IllegalArgumentException.class, () -> new ImageModel(10, -1));
    }

    @Test
    void testNullBufferedImage() {
        assertThrows(IllegalArgumentException.class, () -> new ImageModel((BufferedImage) null));
    }

    @Test
    void testPixelAccess() {
        ImageModel model = new ImageModel(10, 10);
        Pixel p = new Pixel(100, 150, 200);
        model.setPixel(5, 5, p);
        assertEquals(p, model.getPixel(5, 5));
    }

    @Test
    void testOutOfBoundsAccess() {
        ImageModel model = new ImageModel(10, 10);
        assertThrows(IndexOutOfBoundsException.class, () -> model.getPixel(10, 5));
        assertThrows(IndexOutOfBoundsException.class, () -> model.getPixel(-1, 5));
    }

    @Test
    void testSetNullPixel() {
        ImageModel model = new ImageModel(10, 10);
        assertThrows(IllegalArgumentException.class, () -> model.setPixel(0, 0, null));
    }

    @Test
    void testDeepCopy() {
        ImageModel original = TestImageHelper.createSolidImage(10, 10, 100, 150, 200);
        ImageModel copy = original.deepCopy();

        assertEquals(original.getPixel(0, 0), copy.getPixel(0, 0));

        // Modifying copy shouldn't affect original
        copy.setPixel(0, 0, new Pixel(0, 0, 0));
        assertNotEquals(original.getPixel(0, 0), copy.getPixel(0, 0));
    }

    @Test
    void testGetPixelCount() {
        ImageModel model = new ImageModel(10, 20);
        assertEquals(200, model.getPixelCount());
    }

    @Test
    void testIsValidCoordinate() {
        ImageModel model = new ImageModel(10, 10);
        assertTrue(model.isValidCoordinate(0, 0));
        assertTrue(model.isValidCoordinate(9, 9));
        assertFalse(model.isValidCoordinate(10, 0));
        assertFalse(model.isValidCoordinate(-1, 0));
    }

    @Test
    void testSetFrom() {
        ImageModel target = new ImageModel(10, 10);
        ImageModel source = TestImageHelper.createSolidImage(10, 10, 255, 0, 0);
        target.setFrom(source);
        assertEquals(new Pixel(255, 0, 0), target.getPixel(5, 5));
    }

    @Test
    void testSetFromNull() {
        ImageModel model = new ImageModel(10, 10);
        assertThrows(IllegalArgumentException.class, () -> model.setFrom(null));
    }

    @Test
    void testListener() {
        ImageModel model = new ImageModel(10, 10);
        boolean[] notified = {false};
        model.addChangeListener(m -> notified[0] = true);
        model.notifyListeners();
        assertTrue(notified[0]);
    }

    @Test
    void testRemoveListener() {
        ImageModel model = new ImageModel(10, 10);
        boolean[] notified = {false};
        ImageModel.ImageChangeListener listener = m -> notified[0] = true;
        model.addChangeListener(listener);
        model.removeChangeListener(listener);
        model.notifyListeners();
        assertFalse(notified[0]);
    }

    @Test
    void testFromBufferedImage() {
        BufferedImage bi = new BufferedImage(5, 5, BufferedImage.TYPE_INT_RGB);
        bi.setRGB(0, 0, 0xFF0000); // Red
        ImageModel model = new ImageModel(bi);
        assertEquals(5, model.getWidth());
    }

    @Test
    void testSaveAndLoad(@TempDir Path tempDir) throws IOException {
        ImageModel model = TestImageHelper.createColorTestImage(10, 10);
        File file = tempDir.resolve("test.png").toFile();
        model.saveToFile(file);

        ImageModel loaded = ImageModel.loadFromFile(file);
        assertEquals(model.getWidth(), loaded.getWidth());
        assertEquals(model.getHeight(), loaded.getHeight());
        assertEquals(model.getPixel(0, 0), loaded.getPixel(0, 0));
    }

    @Test
    void testSaveJPEG(@TempDir Path tempDir) throws IOException {
        ImageModel model = TestImageHelper.createSolidImage(10, 10, 128, 128, 128);
        File file = tempDir.resolve("test.jpg").toFile();
        model.saveToFile(file);
        assertTrue(file.exists());
    }

    @Test
    void testLoadNonExistentFile() {
        assertThrows(IOException.class, () -> ImageModel.loadFromFile(new File("nonexistent.png")));
    }

    @Test
    void testSaveNullFile() {
        ImageModel model = new ImageModel(10, 10);
        assertThrows(IllegalArgumentException.class, () -> model.saveToFile(null));
    }
}
