package com.imageprocessor.view;

import com.imageprocessor.controller.ImageController;
import com.imageprocessor.factory.OperationType;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Map;

/**
 * Main application frame with a professional Photoshop-inspired dark UI.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  Menu Bar                                        │
 * ├──────────────────────────────────────────────────┤
 * │  Toolbar                                         │
 * ├──────┬───────────────────────────┬───────────────┤
 * │      │                           │  Properties   │
 * │ Tool │       Canvas              │  Histogram    │
 * │ Panel│                           │  Image Info   │
 * │      │                           │               │
 * ├──────┴───────────────────────────┴───────────────┤
 * │  Status Bar                                      │
 * └──────────────────────────────────────────────────┘
 */
public class MainFrame extends JFrame {

    // ── Theme Colors ──
    private static final Color BG_DARK       = new Color(30, 30, 30);
    private static final Color BG_MEDIUM     = new Color(42, 42, 42);
    private static final Color BG_PANEL      = new Color(51, 51, 51);
    private static final Color BG_ELEVATED   = new Color(62, 62, 62);
    private static final Color BG_HOVER      = new Color(72, 72, 72);
    private static final Color BG_ACTIVE     = new Color(44, 120, 220);
    private static final Color BORDER_COLOR  = new Color(25, 25, 25);
    private static final Color TEXT_PRIMARY   = new Color(210, 210, 210);
    private static final Color TEXT_SECONDARY = new Color(150, 150, 150);
    private static final Color TEXT_DISABLED  = new Color(90, 90, 90);
    private static final Color ACCENT        = new Color(44, 120, 220);

    private static final Font FONT_UI        = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_SMALL     = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font FONT_BOLD      = new Font("SansSerif", Font.BOLD, 11);
    private static final Font FONT_SECTION   = new Font("SansSerif", Font.BOLD, 10);

    private final ImageController controller;
    private final ImagePanel imagePanel;
    private final HistogramPanel histogramPanel;
    private final JLabel statusLabel;
    private final JLabel zoomLabel;
    private final JLabel dimLabel;
    private JMenuItem undoItem, redoItem;
    private JButton undoBtn, redoBtn;

    public MainFrame() {
        super("Image Processor");
        this.controller = new ImageController();
        this.imagePanel = new ImagePanel();
        this.histogramPanel = new HistogramPanel();
        this.statusLabel = new JLabel("Ready");
        this.zoomLabel = new JLabel("100%");
        this.dimLabel = new JLabel("");

        applyDarkTheme();
        initUI();
        setupCallbacks();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    // ═══════════════════════════════════════════════════════════════
    //  DARK THEME SETUP
    // ═══════════════════════════════════════════════════════════════

    private void applyDarkTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG_MEDIUM);
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", BG_ELEVATED);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Slider.background", BG_PANEL);
        UIManager.put("Slider.foreground", TEXT_PRIMARY);
        UIManager.put("Spinner.background", BG_ELEVATED);
        UIManager.put("Spinner.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_ELEVATED);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_ELEVATED);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ScrollPane.background", BG_DARK);
        UIManager.put("Viewport.background", BG_DARK);
        UIManager.put("MenuBar.background", BG_MEDIUM);
        UIManager.put("Menu.background", BG_MEDIUM);
        UIManager.put("Menu.foreground", TEXT_PRIMARY);
        UIManager.put("Menu.selectionBackground", BG_ACTIVE);
        UIManager.put("MenuItem.background", BG_MEDIUM);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.selectionBackground", BG_ACTIVE);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        UIManager.put("PopupMenu.background", BG_MEDIUM);
        UIManager.put("PopupMenu.border", new LineBorder(BORDER_COLOR, 1));
        UIManager.put("Separator.foreground", BORDER_COLOR);
        UIManager.put("FileChooser.background", BG_PANEL);
    }

    // ═══════════════════════════════════════════════════════════════
    //  UI INITIALIZATION
    // ═══════════════════════════════════════════════════════════════

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG_DARK);

        setJMenuBar(createMenuBar());
        add(createToolbar(),    BorderLayout.NORTH);
        add(createToolPanel(),  BorderLayout.WEST);
        add(createCanvas(),     BorderLayout.CENTER);
        add(createProperties(), BorderLayout.EAST);
        add(createStatusBar(),  BorderLayout.SOUTH);
    }

    // ── Menu Bar ──────────────────────────────────────────────────

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(BG_MEDIUM);
        bar.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        // File
        JMenu file = newMenu("File");
        file.add(menuItem("Open...", KeyEvent.VK_O, this::openImage));
        file.add(menuItem("Save As...", KeyEvent.VK_S, this::saveImage));
        file.addSeparator();
        file.add(menuItem("Exit", KeyEvent.VK_Q, e -> dispose()));
        bar.add(file);

        // Edit
        JMenu edit = newMenu("Edit");
        undoItem = menuItem("Undo", KeyEvent.VK_Z, e -> controller.undo());
        redoItem = menuItem("Redo", KeyEvent.VK_Y, e -> controller.redo());
        undoItem.setEnabled(false);
        redoItem.setEnabled(false);
        edit.add(undoItem);
        edit.add(redoItem);
        bar.add(edit);

        // View
        JMenu view = newMenu("View");
        view.add(menuItem("Fit to Window", KeyEvent.VK_0, e -> imagePanel.fitToWindow()));
        view.add(menuItem("Actual Size (100%)", KeyEvent.VK_1, e -> imagePanel.resetZoom()));
        bar.add(view);

        return bar;
    }

    // ── Top Toolbar ───────────────────────────────────────────────

    private JPanel createToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        bar.setBackground(BG_PANEL);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(2, 6, 2, 6)));

        bar.add(toolbarBtn("📂", "Open Image (⌘O)", e -> openImage(null)));
        bar.add(toolbarBtn("💾", "Save Image (⌘S)", e -> saveImage(null)));
        bar.add(toolbarSep());

        undoBtn = toolbarBtn("↩", "Undo (⌘Z)", e -> controller.undo());
        redoBtn = toolbarBtn("↪", "Redo (⌘Y)", e -> controller.redo());
        undoBtn.setEnabled(false);
        redoBtn.setEnabled(false);
        bar.add(undoBtn);
        bar.add(redoBtn);
        bar.add(toolbarSep());

        bar.add(toolbarBtn("🔍+", "Zoom In", e -> imagePanel.zoomIn()));
        bar.add(toolbarBtn("🔍−", "Zoom Out", e -> imagePanel.zoomOut()));
        bar.add(toolbarBtn("⊞", "Fit to Window (⌘0)", e -> imagePanel.fitToWindow()));
        bar.add(toolbarBtn("1:1", "Actual Size (⌘1)", e -> imagePanel.resetZoom()));

        return bar;
    }

    // ── Left Tool Panel ───────────────────────────────────────────

    private JPanel createToolPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PANEL);
        panel.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_COLOR));
        panel.setPreferredSize(new Dimension(200, 0));

        // -- Adjustments section --
        panel.add(sectionLabel("ADJUSTMENTS"));
        panel.add(opButton("☀  Brightness...",     OperationType.BRIGHTNESS, "delta", "Brightness", -255, 255, 0, true));
        panel.add(opButton("◑  Contrast...",        OperationType.CONTRAST, "factor", "Factor", 0.0, 3.0, 1.5, false));
        panel.add(opButton("🎨  Hue Shift...",      OperationType.HUE_SHIFT, "degrees", "Degrees", -180, 180, 0, true));
        panel.add(opButton("💧  Saturation...",     OperationType.SATURATION, "factor", "Factor", 0.0, 3.0, 1.0, false));
        panel.add(Box.createVerticalStrut(4));

        // -- Color section --
        panel.add(sectionLabel("COLOR"));
        panel.add(opButton("⬛  Grayscale",    OperationType.GRAYSCALE));
        panel.add(opButton("🟤  Sepia",        OperationType.SEPIA));
        panel.add(opButton("🔄  Invert",       OperationType.INVERT));
        panel.add(opButton("🔴  Red Channel",  OperationType.CHANNEL_RED));
        panel.add(opButton("🟢  Green Channel", OperationType.CHANNEL_GREEN));
        panel.add(opButton("🔵  Blue Channel", OperationType.CHANNEL_BLUE));
        panel.add(Box.createVerticalStrut(4));

        // -- Filters section --
        panel.add(sectionLabel("FILTERS"));
        panel.add(opButton("🌫  Gaussian Blur...", OperationType.GAUSSIAN_BLUR, "kernelSize", "Kernel Size", 3, 21, 5, true));
        panel.add(opButton("🔲  Box Blur...",      OperationType.BOX_BLUR, "size", "Size", 3, 21, 3, true));
        panel.add(opButton("📐  Sharpen",          OperationType.SHARPEN));
        panel.add(opButton("🔲  Edge Detect",      OperationType.EDGE_DETECTION));
        panel.add(opButton("🏔  Emboss",           OperationType.EMBOSS));
        panel.add(opButton("🎯  Median Filter...", OperationType.MEDIAN_FILTER, "size", "Size", 3, 11, 3, true));
        panel.add(Box.createVerticalStrut(4));

        // -- Transform section --
        panel.add(sectionLabel("TRANSFORM"));
        panel.add(opButton("↻  Rotate 90° CW",   OperationType.ROTATE_CW));
        panel.add(opButton("↺  Rotate 90° CCW",  OperationType.ROTATE_CCW));
        panel.add(opButton("↔  Flip Horizontal",  OperationType.HORIZONTAL_FLIP));
        panel.add(opButton("↕  Flip Vertical",    OperationType.VERTICAL_FLIP));
        panel.add(Box.createVerticalStrut(4));

        // -- Advanced section --
        panel.add(sectionLabel("ADVANCED"));
        panel.add(opButton("📊  Histogram Eq.",    OperationType.HISTOGRAM_EQUALIZATION));
        panel.add(opButton("🎭  Posterize...",     OperationType.POSTERIZE, "levels", "Levels", 2, 32, 4, true));
        panel.add(opButton("⣿  Dither",            OperationType.DITHER));
        panel.add(opButton("🔅  Vignette...",      OperationType.VIGNETTE, "intensity", "Intensity", 0.0, 2.0, 0.5, false));

        panel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(200, 0));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scroll);
        return wrapper;
    }

    // ── Center Canvas ─────────────────────────────────────────────

    private JComponent createCanvas() {
        JScrollPane scrollPane = new JScrollPane(imagePanel);
        scrollPane.setBorder(new MatteBorder(0, 0, 0, 0, BORDER_COLOR));
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setBackground(BG_DARK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    // ── Right Properties Panel ────────────────────────────────────

    private JPanel createProperties() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PANEL);
        panel.setBorder(new MatteBorder(0, 1, 0, 0, BORDER_COLOR));
        panel.setPreferredSize(new Dimension(260, 0));

        // Navigator / mini preview could go here
        panel.add(sectionLabel("HISTOGRAM"));
        histogramPanel.setMaximumSize(new Dimension(260, 180));
        histogramPanel.setPreferredSize(new Dimension(260, 180));
        histogramPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(histogramPanel);
        panel.add(Box.createVerticalStrut(8));

        // Image info
        panel.add(sectionLabel("IMAGE INFO"));
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(BG_PANEL);
        infoPanel.setBorder(new EmptyBorder(4, 12, 8, 12));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(260, 100));

        dimLabel.setFont(FONT_SMALL);
        dimLabel.setForeground(TEXT_SECONDARY);
        dimLabel.setText("No image loaded");
        dimLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(dimLabel);
        panel.add(infoPanel);

        panel.add(Box.createVerticalStrut(8));

        // Quick actions
        panel.add(sectionLabel("QUICK ACTIONS"));
        JPanel actions = new JPanel(new GridLayout(2, 2, 4, 4));
        actions.setBackground(BG_PANEL);
        actions.setBorder(new EmptyBorder(4, 8, 8, 8));
        actions.setMaximumSize(new Dimension(260, 80));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        actions.add(quickBtn("Auto Enhance", e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            controller.applyOperation(OperationType.HISTOGRAM_EQUALIZATION, null);
            setStatus("Applied: Auto Enhance");
        }));
        actions.add(quickBtn("B&W", e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            controller.applyOperation(OperationType.GRAYSCALE, null);
            setStatus("Applied: B&W");
        }));
        actions.add(quickBtn("Sharpen", e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            controller.applyOperation(OperationType.SHARPEN, null);
            setStatus("Applied: Sharpen");
        }));
        actions.add(quickBtn("Vintage", e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            controller.applyOperation(OperationType.SEPIA, null);
            controller.applyOperation(OperationType.VIGNETTE, Map.of("intensity", 0.6));
            setStatus("Applied: Vintage");
        }));
        panel.add(actions);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    // ── Status Bar ────────────────────────────────────────────────

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_MEDIUM);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(3, 8, 3, 8)));

        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_SECONDARY);
        bar.add(statusLabel, BorderLayout.WEST);

        JPanel rightStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightStatus.setOpaque(false);
        zoomLabel.setFont(FONT_SMALL);
        zoomLabel.setForeground(TEXT_SECONDARY);
        rightStatus.add(zoomLabel);
        bar.add(rightStatus, BorderLayout.EAST);

        return bar;
    }

    // ═══════════════════════════════════════════════════════════════
    //  WIDGET FACTORIES
    // ═══════════════════════════════════════════════════════════════

    private JMenu newMenu(String name) {
        JMenu menu = new JMenu(name);
        menu.setForeground(TEXT_PRIMARY);
        return menu;
    }

    private JMenuItem menuItem(String name, int key, ActionListener listener) {
        JMenuItem item = new JMenuItem(name);
        item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.META_DOWN_MASK));
        item.addActionListener(listener);
        return item;
    }

    private JButton toolbarBtn(String icon, String tooltip, ActionListener listener) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_PANEL);
        btn.setBorder(new EmptyBorder(4, 8, 4, 8));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(listener);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(BG_HOVER); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_PANEL); }
        });
        return btn;
    }

    private JSeparator toolbarSep() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));
        sep.setForeground(BORDER_COLOR);
        return sep;
    }

    private JComponent sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_SECONDARY);
        label.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(6, 10, 4, 10)));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return label;
    }

    /** Creates a left-panel operation button (no params). */
    private JComponent opButton(String label, OperationType type) {
        JButton btn = createSideButton(label);
        btn.addActionListener(e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            controller.applyOperationAsync(type, null, this);
            setStatus("Applied: " + type.getDisplayName());
        });
        return btn;
    }

    /** Creates a left-panel operation button WITH a single param dialog. */
    private JComponent opButton(String label, OperationType type,
                                String paramName, String paramLabel,
                                double min, double max, double def, boolean isInt) {
        JButton btn = createSideButton(label);
        btn.addActionListener(e -> {
            if (!controller.hasImage()) { showNoImageWarning(); return; }
            Map<String, Object> values = ParameterDialog.showDialog(this, type.getDisplayName(),
                    new ParameterDialog.ParamDef(paramName, paramLabel, min, max, def, isInt));
            if (values != null) {
                ensureOddKernel(values, "kernelSize");
                ensureOddKernel(values, "size");
                controller.applyOperationAsync(type, values, this);
                setStatus("Applied: " + type.getDisplayName());
            }
        });
        return btn;
    }

    private JButton createSideButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(FONT_UI);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_PANEL);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(6, 10, 6, 10));
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(BG_HOVER); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_PANEL); }
            public void mousePressed(MouseEvent e) { btn.setBackground(BG_ACTIVE); }
            public void mouseReleased(MouseEvent e) { btn.setBackground(BG_HOVER); }
        });
        return btn;
    }

    private JButton quickBtn(String label, ActionListener listener) {
        JButton btn = new JButton(label);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_ELEVATED);
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 4, 6, 4)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(listener);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(BG_HOVER); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_ELEVATED); }
        });
        return btn;
    }

    // ═══════════════════════════════════════════════════════════════
    //  CALLBACKS & ACTIONS
    // ═══════════════════════════════════════════════════════════════

    private void setupCallbacks() {
        controller.setOnImageChanged(() -> SwingUtilities.invokeLater(() -> {
            imagePanel.setImage(controller.getModel());
            histogramPanel.update(controller.getModel());
            updateInfo();
        }));

        controller.setOnHistoryChanged(() -> SwingUtilities.invokeLater(() -> {
            boolean canUndo = controller.canUndo();
            boolean canRedo = controller.canRedo();
            undoItem.setEnabled(canUndo);
            redoItem.setEnabled(canRedo);
            undoBtn.setEnabled(canUndo);
            redoBtn.setEnabled(canRedo);

            String ud = controller.getHistory().getUndoDescription();
            String rd = controller.getHistory().getRedoDescription();
            undoItem.setText(ud != null ? "Undo " + ud : "Undo");
            redoItem.setText(rd != null ? "Redo " + rd : "Redo");
        }));

        // Listen for zoom changes to update status bar
        imagePanel.setZoomChangeListener(z -> {
            zoomLabel.setText(String.format("%.0f%%", z * 100));
        });
    }

    private void openImage(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Image Files (PNG, JPG, BMP)", "png", "jpg", "jpeg", "bmp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                controller.loadImage(chooser.getSelectedFile());
                setTitle("Image Processor — " + chooser.getSelectedFile().getName());
                setStatus("Opened: " + chooser.getSelectedFile().getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to open image:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveImage(ActionEvent e) {
        if (!controller.hasImage()) { showNoImageWarning(); return; }
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Image", "png"));
        chooser.addChoosableFileFilter(new FileNameExtensionFilter("JPEG Image", "jpg", "jpeg"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (!file.getName().contains(".")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }
                controller.saveImage(file);
                setStatus("Saved: " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to save image:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateInfo() {
        if (controller.hasImage()) {
            var model = controller.getModel();
            dimLabel.setText(String.format("<html>Dimensions: %d × %d px<br>Pixels: %,d<br>History: %d steps</html>",
                    model.getWidth(), model.getHeight(),
                    model.getPixelCount(),
                    controller.getHistory().getUndoSize()));
            zoomLabel.setText(String.format("%.0f%%", imagePanel.getZoom() * 100));
        }
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private void showNoImageWarning() {
        JOptionPane.showMessageDialog(this,
                "Please open an image first.\n\nUse File → Open or click the 📂 button.",
                "No Image Loaded", JOptionPane.INFORMATION_MESSAGE);
    }

    private void ensureOddKernel(Map<String, Object> values, String key) {
        if (values.containsKey(key)) {
            int v = ((Number) values.get(key)).intValue();
            if (v % 2 == 0) v++;
            values.put(key, v);
        }
    }
}
