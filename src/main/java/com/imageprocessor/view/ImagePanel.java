package com.imageprocessor.view;

import com.imageprocessor.model.ImageModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Custom JPanel for rendering the image with zoom, pan, and checkerboard
 * transparency background. Supports scroll-wheel zoom focused on cursor
 * and click-drag panning.
 */
public class ImagePanel extends JPanel {

    private static final Color BG_CANVAS   = new Color(30, 30, 30);
    private static final Color CHECKER_L   = new Color(70, 70, 70);
    private static final Color CHECKER_D   = new Color(55, 55, 55);

    private BufferedImage image;
    private double zoom = 1.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private Point lastDragPoint;
    private Consumer<Double> zoomChangeListener;

    public ImagePanel() {
        setBackground(BG_CANVAS);
        setPreferredSize(new Dimension(800, 600));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        // Scroll-wheel zoom toward mouse position
        addMouseWheelListener(e -> {
            double oldZoom = zoom;
            if (e.getWheelRotation() < 0) {
                zoom = Math.min(32.0, zoom * 1.1);
            } else {
                zoom = Math.max(0.02, zoom / 1.1);
            }
            if (image != null) {
                double factor = zoom / oldZoom;
                offsetX = (int) (e.getX() - factor * (e.getX() - offsetX));
                offsetY = (int) (e.getY() - factor * (e.getY() - offsetY));
            }
            notifyZoom();
            repaint();
        });

        // Click-drag panning
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastDragPoint = e.getPoint();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastDragPoint != null) {
                    offsetX += e.getX() - lastDragPoint.x;
                    offsetY += e.getY() - lastDragPoint.y;
                    lastDragPoint = e.getPoint();
                    repaint();
                }
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                lastDragPoint = null;
                setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    public void setZoomChangeListener(Consumer<Double> listener) {
        this.zoomChangeListener = listener;
    }

    private void notifyZoom() {
        if (zoomChangeListener != null) {
            zoomChangeListener.accept(zoom);
        }
    }

    /**
     * Sets the image to display and fits it to the visible area.
     */
    public void setImage(ImageModel model) {
        if (model != null) {
            this.image = model.getBufferedImage();
        } else {
            this.image = null;
        }
        SwingUtilities.invokeLater(() -> {
            fitToWindow();
            repaint();
        });
    }

    /**
     * Zooms to fit the image in the viewport.
     */
    public void fitToWindow() {
        if (image == null) return;

        int viewW = getWidth();
        int viewH = getHeight();
        Container parent = getParent();
        if (parent instanceof JViewport) {
            viewW = parent.getWidth();
            viewH = parent.getHeight();
        }
        if (viewW <= 0 || viewH <= 0) return;

        double scaleX = (double) viewW / image.getWidth();
        double scaleY = (double) viewH / image.getHeight();
        zoom = Math.min(scaleX, scaleY) * 0.92;

        offsetX = (int) (viewW - image.getWidth() * zoom) / 2;
        offsetY = (int) (viewH - image.getHeight() * zoom) / 2;

        setPreferredSize(new Dimension(viewW, viewH));
        revalidate();
        notifyZoom();
    }

    public void resetZoom() {
        zoom = 1.0;
        centerImage();
        notifyZoom();
        repaint();
    }

    public void zoomIn() {
        zoom = Math.min(32.0, zoom * 1.25);
        centerImage();
        notifyZoom();
        repaint();
    }

    public void zoomOut() {
        zoom = Math.max(0.02, zoom / 1.25);
        centerImage();
        notifyZoom();
        repaint();
    }

    private void centerImage() {
        if (image == null) return;
        int viewW = getWidth(), viewH = getHeight();
        Container parent = getParent();
        if (parent instanceof JViewport) {
            viewW = parent.getWidth();
            viewH = parent.getHeight();
        }
        offsetX = (int) (viewW - image.getWidth() * zoom) / 2;
        offsetY = (int) (viewH - image.getHeight() * zoom) / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null) {
            drawPlaceholder(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                zoom < 1 ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                         : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int drawW = (int) (image.getWidth() * zoom);
        int drawH = (int) (image.getHeight() * zoom);

        // Checkerboard for transparency
        drawCheckerboard(g2, offsetX, offsetY, drawW, drawH);

        // Image
        g2.drawImage(image, offsetX, offsetY, drawW, drawH, null);

        // Subtle border
        g2.setColor(new Color(0, 0, 0, 80));
        g2.drawRect(offsetX - 1, offsetY - 1, drawW + 1, drawH + 1);

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRect(offsetX + drawW, offsetY + 3, 3, drawH);
        g2.fillRect(offsetX + 3, offsetY + drawH, drawW, 3);
    }

    private void drawPlaceholder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Large icon
        g2.setFont(new Font("SansSerif", Font.PLAIN, 48));
        g2.setColor(new Color(80, 80, 80));
        String icon = "📷";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(icon, (getWidth() - fm.stringWidth(icon)) / 2, getHeight() / 2 - 30);

        // Text
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(new Color(120, 120, 120));
        String msg = "Open an image to get started";
        fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2 + 20);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(90, 90, 90));
        String sub = "File → Open  or  ⌘O";
        fm = g2.getFontMetrics();
        g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 45);
    }

    private void drawCheckerboard(Graphics2D g2, int x, int y, int w, int h) {
        int tile = 8;
        Shape oldClip = g2.getClip();
        g2.clipRect(x, y, w, h);
        for (int cy = 0; cy < h; cy += tile) {
            for (int cx = 0; cx < w; cx += tile) {
                boolean light = ((cx / tile) + (cy / tile)) % 2 == 0;
                g2.setColor(light ? CHECKER_L : CHECKER_D);
                g2.fillRect(x + cx, y + cy, tile, tile);
            }
        }
        g2.setClip(oldClip);
    }

    public double getZoom() {
        return zoom;
    }
}
