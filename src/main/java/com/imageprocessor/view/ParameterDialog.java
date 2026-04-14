package com.imageprocessor.view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Professional parameter dialog with dark theme, styled sliders,
 * and real-time value display.
 */
public class ParameterDialog {

    private static final Color BG_PANEL     = new Color(51, 51, 51);
    private static final Color BG_DARK      = new Color(42, 42, 42);
    private static final Color TEXT_PRIMARY  = new Color(210, 210, 210);
    private static final Color TEXT_LABEL    = new Color(160, 160, 160);
    private static final Color ACCENT       = new Color(44, 120, 220);
    private static final Color BORDER       = new Color(25, 25, 25);
    private static final Font FONT_LABEL    = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_VALUE    = new Font("SansSerif", Font.BOLD, 13);

    /**
     * A parameter definition.
     */
    public static class ParamDef {
        public final String name;
        public final String label;
        public final double min;
        public final double max;
        public final double defaultValue;
        public final boolean isInteger;

        public ParamDef(String name, String label, double min, double max, double defaultValue, boolean isInteger) {
            this.name = name;
            this.label = label;
            this.min = min;
            this.max = max;
            this.defaultValue = defaultValue;
            this.isInteger = isInteger;
        }
    }

    /**
     * Shows a styled parameter dialog. Returns values or null if cancelled.
     */
    public static Map<String, Object> showDialog(Component parent, String title, ParamDef... params) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PANEL);
        panel.setBorder(new EmptyBorder(16, 20, 8, 20));
        panel.setPreferredSize(new Dimension(380, params.length * 80 + 20));

        Map<String, JComponent> inputs = new LinkedHashMap<>();

        for (ParamDef p : params) {
            JPanel row = new JPanel(new BorderLayout(0, 4));
            row.setBackground(BG_PANEL);
            row.setBorder(new EmptyBorder(0, 0, 12, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Header: label + value
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(BG_PANEL);

            JLabel label = new JLabel(p.label);
            label.setFont(FONT_LABEL);
            label.setForeground(TEXT_LABEL);
            header.add(label, BorderLayout.WEST);

            if (p.isInteger) {
                JLabel valueLabel = new JLabel(String.valueOf((int) p.defaultValue));
                valueLabel.setFont(FONT_VALUE);
                valueLabel.setForeground(ACCENT);
                valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
                header.add(valueLabel, BorderLayout.EAST);

                JSlider slider = new JSlider((int) p.min, (int) p.max, (int) p.defaultValue);
                slider.setBackground(BG_PANEL);
                slider.setForeground(TEXT_PRIMARY);
                slider.setPreferredSize(new Dimension(300, 30));

                // Add tick labels for key positions
                slider.setMajorTickSpacing(Math.max(1, (int) ((p.max - p.min) / 4)));
                slider.setPaintTicks(true);
                slider.setPaintLabels(false);

                slider.addChangeListener(e -> {
                    int val = slider.getValue();
                    valueLabel.setText(String.valueOf(val));
                });

                row.add(header, BorderLayout.NORTH);
                row.add(slider, BorderLayout.CENTER);
                inputs.put(p.name, slider);

            } else {
                // Floating point - use spinner
                JSpinner spinner = new JSpinner(
                        new SpinnerNumberModel(p.defaultValue, p.min, p.max, 0.1));
                spinner.setFont(FONT_VALUE);
                spinner.setPreferredSize(new Dimension(80, 28));
                JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "0.0");
                spinner.setEditor(editor);

                JPanel spinnerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
                spinnerRow.setBackground(BG_PANEL);

                JLabel rangeLabel = new JLabel(String.format("  (%.1f – %.1f)", p.min, p.max));
                rangeLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
                rangeLabel.setForeground(new Color(110, 110, 110));

                spinnerRow.add(spinner);
                spinnerRow.add(rangeLabel);

                row.add(header, BorderLayout.NORTH);
                row.add(spinnerRow, BorderLayout.CENTER);
                inputs.put(p.name, spinner);
            }

            panel.add(row);
        }

        // Style the option pane buttons
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("Panel.background", BG_PANEL);

        int result = JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        Map<String, Object> values = new LinkedHashMap<>();
        for (ParamDef p : params) {
            JComponent input = inputs.get(p.name);
            if (input instanceof JSlider) {
                values.put(p.name, ((JSlider) input).getValue());
            } else if (input instanceof JSpinner) {
                values.put(p.name, ((JSpinner) input).getValue());
            }
        }
        return values;
    }
}
