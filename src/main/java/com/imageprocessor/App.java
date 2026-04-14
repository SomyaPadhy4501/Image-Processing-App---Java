package com.imageprocessor;

import com.imageprocessor.view.MainFrame;

import javax.swing.*;

/**
 * Application entry point.
 * Launches the Image Processor Swing GUI on the Event Dispatch Thread.
 */
public class App {

    public static void main(String[] args) {
        // Enable smoother rendering on macOS
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Image Processor");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
