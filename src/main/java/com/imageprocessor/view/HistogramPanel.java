package com.imageprocessor.view;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;

import javax.swing.*;
import java.awt.*;

/**
 * Displays RGB histograms with a professional dark appearance.
 */
public class HistogramPanel extends JPanel {

    private static final Color BG      = new Color(42, 42, 42);
    private static final Color GRAPH_BG = new Color(28, 28, 28);
    private static final Color BORDER  = new Color(25, 25, 25);

    private int[] histR = new int[256];
    private int[] histG = new int[256];
    private int[] histB = new int[256];
    private boolean hasData = false;

    public HistogramPanel() {
        setBackground(BG);
        setPreferredSize(new Dimension(260, 180));
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    public void update(ImageModel model) {
        histR = new int[256];
        histG = new int[256];
        histB = new int[256];

        if (model == null) {
            hasData = false;
            repaint();
            return;
        }

        for (int y = 0; y < model.getHeight(); y++) {
            for (int x = 0; x < model.getWidth(); x++) {
                Pixel p = model.getPixel(x, y);
                histR[p.getR()]++;
                histG[p.getG()]++;
                histB[p.getB()]++;
            }
        }
        hasData = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Insets in = getInsets();
        int x = in.left;
        int y = in.top;
        int w = getWidth() - in.left - in.right;
        int h = getHeight() - in.top - in.bottom;

        // Graph background
        g2.setColor(GRAPH_BG);
        g2.fillRoundRect(x, y, w, h, 6, 6);
        g2.setColor(BORDER);
        g2.drawRoundRect(x, y, w, h, 6, 6);

        if (!hasData) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(new Color(100, 100, 100));
            String msg = "No histogram data";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, x + (w - fm.stringWidth(msg)) / 2, y + h / 2 + 4);
            return;
        }

        // Find max for scaling
        int max = 1;
        for (int i = 0; i < 256; i++) {
            max = Math.max(max, Math.max(histR[i], Math.max(histG[i], histB[i])));
        }

        int graphX = x + 4;
        int graphY = y + 4;
        int graphW = w - 8;
        int graphH = h - 8;

        // Draw filled histogram areas with transparency
        drawHistogramFill(g2, histR, new Color(220, 50, 50, 50), new Color(220, 50, 50, 120), max, graphX, graphY, graphW, graphH);
        drawHistogramFill(g2, histG, new Color(50, 200, 50, 50), new Color(50, 200, 50, 120), max, graphX, graphY, graphW, graphH);
        drawHistogramFill(g2, histB, new Color(50, 100, 220, 50), new Color(50, 100, 220, 120), max, graphX, graphY, graphW, graphH);

        // Draw line overlay
        drawHistogramLine(g2, histR, new Color(220, 50, 50, 180), max, graphX, graphY, graphW, graphH);
        drawHistogramLine(g2, histG, new Color(50, 200, 50, 180), max, graphX, graphY, graphW, graphH);
        drawHistogramLine(g2, histB, new Color(50, 100, 220, 180), max, graphX, graphY, graphW, graphH);
    }

    private void drawHistogramFill(Graphics2D g2, int[] hist, Color fillColor, Color edgeColor,
                                    int max, int x, int y, int w, int h) {
        int[] xPoints = new int[258];
        int[] yPoints = new int[258];
        xPoints[0] = x;
        yPoints[0] = y + h;
        for (int i = 0; i < 256; i++) {
            xPoints[i + 1] = x + (i * w) / 255;
            yPoints[i + 1] = y + h - (int) ((double) hist[i] / max * h);
        }
        xPoints[257] = x + w;
        yPoints[257] = y + h;

        g2.setColor(fillColor);
        g2.fillPolygon(xPoints, yPoints, 258);
    }

    private void drawHistogramLine(Graphics2D g2, int[] hist, Color color,
                                    int max, int x, int y, int w, int h) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.2f));
        int prevX = x, prevY = y + h;
        for (int i = 0; i < 256; i++) {
            int px = x + (i * w) / 255;
            int py = y + h - (int) ((double) hist[i] / max * h);
            if (i > 0) g2.drawLine(prevX, prevY, px, py);
            prevX = px;
            prevY = py;
        }
        g2.setStroke(new BasicStroke(1f));
    }
}
