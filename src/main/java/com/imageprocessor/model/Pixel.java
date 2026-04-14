package com.imageprocessor.model;

import java.util.Objects;

/**
 * Immutable representation of an RGBA pixel value.
 * Provides utility methods for color space conversions and clamping.
 */
public final class Pixel {

    private final int r;
    private final int g;
    private final int b;
    private final int a;

    /**
     * Creates a pixel with the given RGBA values, clamped to [0, 255].
     */
    public Pixel(int r, int g, int b, int a) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
        this.a = clamp(a);
    }

    /**
     * Creates a fully opaque pixel with the given RGB values.
     */
    public Pixel(int r, int g, int b) {
        this(r, g, b, 255);
    }

    /**
     * Creates a pixel from a packed ARGB integer (as used by BufferedImage.TYPE_INT_ARGB).
     */
    public static Pixel fromARGB(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return new Pixel(r, g, b, a);
    }

    /**
     * Converts this pixel to a packed ARGB integer.
     */
    public int toARGB() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Returns the grayscale luminance value using the weighted formula.
     * Y = 0.299*R + 0.587*G + 0.114*B
     */
    public int toGray() {
        return clamp((int) Math.round(0.299 * r + 0.587 * g + 0.114 * b));
    }

    /**
     * Converts this pixel's RGB values to HSL (Hue, Saturation, Lightness).
     * Returns a double array: [H (0-360), S (0-1), L (0-1)].
     */
    public double[] toHSL() {
        double rNorm = r / 255.0;
        double gNorm = g / 255.0;
        double bNorm = b / 255.0;

        double max = Math.max(rNorm, Math.max(gNorm, bNorm));
        double min = Math.min(rNorm, Math.min(gNorm, bNorm));
        double delta = max - min;

        double h = 0;
        double s = 0;
        double l = (max + min) / 2.0;

        if (delta != 0) {
            s = l < 0.5 ? delta / (max + min) : delta / (2.0 - max - min);

            if (max == rNorm) {
                h = ((gNorm - bNorm) / delta) % 6;
            } else if (max == gNorm) {
                h = ((bNorm - rNorm) / delta) + 2;
            } else {
                h = ((rNorm - gNorm) / delta) + 4;
            }

            h *= 60;
            if (h < 0) h += 360;
        }

        return new double[]{h, s, l};
    }

    /**
     * Creates a pixel from HSL values.
     *
     * @param h Hue (0-360)
     * @param s Saturation (0-1)
     * @param l Lightness (0-1)
     * @param a Alpha (0-255)
     * @return The corresponding Pixel
     */
    public static Pixel fromHSL(double h, double s, double l, int a) {
        double c = (1 - Math.abs(2 * l - 1)) * s;
        double x = c * (1 - Math.abs((h / 60) % 2 - 1));
        double m = l - c / 2;

        double rPrime, gPrime, bPrime;

        if (h < 60) {
            rPrime = c; gPrime = x; bPrime = 0;
        } else if (h < 120) {
            rPrime = x; gPrime = c; bPrime = 0;
        } else if (h < 180) {
            rPrime = 0; gPrime = c; bPrime = x;
        } else if (h < 240) {
            rPrime = 0; gPrime = x; bPrime = c;
        } else if (h < 300) {
            rPrime = x; gPrime = 0; bPrime = c;
        } else {
            rPrime = c; gPrime = 0; bPrime = x;
        }

        int r = (int) Math.round((rPrime + m) * 255);
        int g = (int) Math.round((gPrime + m) * 255);
        int b = (int) Math.round((bPrime + m) * 255);

        return new Pixel(r, g, b, a);
    }

    /**
     * Creates a pixel from HSL values with full opacity.
     */
    public static Pixel fromHSL(double h, double s, double l) {
        return fromHSL(h, s, l, 255);
    }

    /**
     * Clamps a value to [0, 255].
     */
    public static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    public int getR() { return r; }
    public int getG() { return g; }
    public int getB() { return b; }
    public int getA() { return a; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pixel pixel = (Pixel) o;
        return r == pixel.r && g == pixel.g && b == pixel.b && a == pixel.a;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, g, b, a);
    }

    @Override
    public String toString() {
        return String.format("Pixel(r=%d, g=%d, b=%d, a=%d)", r, g, b, a);
    }
}
