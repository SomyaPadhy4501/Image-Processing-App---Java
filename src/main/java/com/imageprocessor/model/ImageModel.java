package com.imageprocessor.model;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Core image data model wrapping a BufferedImage.
 * Provides pixel-level access, file I/O, and observer notifications.
 */
public class ImageModel {

    private BufferedImage image;
    private final List<ImageChangeListener> listeners = new ArrayList<>();

    /**
     * Listener interface for image change notifications.
     */
    public interface ImageChangeListener {
        void onImageChanged(ImageModel model);
    }

    /**
     * Creates an empty ImageModel with the given dimensions.
     */
    public ImageModel(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive: " + width + "x" + height);
        }
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    /**
     * Creates an ImageModel from an existing BufferedImage.
     */
    public ImageModel(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        this.image = convertToARGB(image);
    }

    /**
     * Loads an image from a file.
     *
     * @param file The image file to load
     * @return The loaded ImageModel
     * @throws IOException if the file cannot be read
     */
    public static ImageModel loadFromFile(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new IOException("File does not exist: " + file);
        }
        BufferedImage loaded = ImageIO.read(file);
        if (loaded == null) {
            throw new IOException("Unsupported image format: " + file.getName());
        }
        return new ImageModel(loaded);
    }

    /**
     * Saves the image to a file. Format is inferred from the file extension.
     *
     * @param file The target file
     * @throws IOException if the file cannot be written
     */
    public void saveToFile(File file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        String name = file.getName().toLowerCase();
        String format;
        if (name.endsWith(".png")) {
            format = "PNG";
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            format = "JPEG";
        } else if (name.endsWith(".bmp")) {
            format = "BMP";
        } else {
            format = "PNG"; // default
        }

        // For JPEG, convert to RGB (no alpha support)
        BufferedImage toSave = image;
        if (format.equals("JPEG")) {
            toSave = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
            toSave.getGraphics().drawImage(image, 0, 0, null);
        }

        if (!ImageIO.write(toSave, format, file)) {
            throw new IOException("Failed to write image in format: " + format);
        }
    }

    /**
     * Returns the pixel at the given coordinates.
     */
    public Pixel getPixel(int x, int y) {
        validateCoordinates(x, y);
        return Pixel.fromARGB(image.getRGB(x, y));
    }

    /**
     * Sets the pixel at the given coordinates.
     */
    public void setPixel(int x, int y, Pixel pixel) {
        validateCoordinates(x, y);
        if (pixel == null) {
            throw new IllegalArgumentException("Pixel cannot be null");
        }
        image.setRGB(x, y, pixel.toARGB());
    }

    /**
     * Returns the width of the image in pixels.
     */
    public int getWidth() {
        return image.getWidth();
    }

    /**
     * Returns the height of the image in pixels.
     */
    public int getHeight() {
        return image.getHeight();
    }

    /**
     * Creates a deep copy of this ImageModel.
     */
    public ImageModel deepCopy() {
        BufferedImage copy = new BufferedImage(
                image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        copy.getGraphics().drawImage(image, 0, 0, null);
        return new ImageModel(copy);
    }

    /**
     * Returns the underlying BufferedImage.
     */
    public BufferedImage getBufferedImage() {
        return image;
    }

    /**
     * Sets the underlying BufferedImage and notifies listeners.
     */
    public void setBufferedImage(BufferedImage newImage) {
        if (newImage == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        this.image = convertToARGB(newImage);
        notifyListeners();
    }

    /**
     * Replaces the image data from another ImageModel.
     */
    public void setFrom(ImageModel other) {
        if (other == null) {
            throw new IllegalArgumentException("Source ImageModel cannot be null");
        }
        this.image = other.deepCopy().getBufferedImage();
        notifyListeners();
    }

    /**
     * Adds a change listener.
     */
    public void addChangeListener(ImageChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a change listener.
     */
    public void removeChangeListener(ImageChangeListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifies all registered listeners that the image has changed.
     */
    public void notifyListeners() {
        for (ImageChangeListener listener : listeners) {
            listener.onImageChanged(this);
        }
    }

    /**
     * Returns the total number of pixels in the image.
     */
    public int getPixelCount() {
        return getWidth() * getHeight();
    }

    /**
     * Checks if coordinates are within bounds.
     */
    public boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < getWidth() && y >= 0 && y < getHeight();
    }

    private void validateCoordinates(int x, int y) {
        if (!isValidCoordinate(x, y)) {
            throw new IndexOutOfBoundsException(
                    String.format("Coordinates (%d, %d) out of bounds for image %dx%d",
                            x, y, getWidth(), getHeight()));
        }
    }

    private BufferedImage convertToARGB(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB) {
            return src;
        }
        BufferedImage converted = new BufferedImage(
                src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        converted.getGraphics().drawImage(src, 0, 0, null);
        return converted;
    }
}
