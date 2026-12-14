package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.media.CameraProvider;
import com.aqu.coding.auth.media.FfmpegCameraProvider;
import com.aqu.coding.auth.media.ImageTools;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Camera selection, live preview, capture, retake, and confirm. Hardware provided via CameraProvider. */
public final class CameraDialog extends JDialog {
    private final CameraProvider provider;
    private final JLabel status = UiKit.text("Looking for available cameras...", 13, false, Theme.MUTED);
    private final JComboBox<CameraProvider.Device> devices = new JComboBox<>();
    private final UiKit.Button captureButton = new UiKit.Button("Capture photo", UiKit.Button.Style.PRIMARY);
    private final UiKit.Button retakeButton = new UiKit.Button("Retake", UiKit.Button.Style.SECONDARY);
    private final UiKit.Button confirmButton = new UiKit.Button("Use this photo", UiKit.Button.Style.ACCENT);
    private final PreviewPanel preview = new PreviewPanel();
    private volatile BufferedImage latestFrame;
    private BufferedImage captured;
    private byte[] confirmedPicture;
    private boolean disposed;
    private volatile int cameraRequest;

    public CameraDialog(Window owner) {
        this(owner, new FfmpegCameraProvider());
    }

    /** An injectable adapter allows camera hardware and UI state testing independently. */
    public CameraDialog(Window owner, CameraProvider provider) {
        super(owner, "Take a profile photo", ModalityType.APPLICATION_MODAL);
        this.provider = java.util.Objects.requireNonNull(provider);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(665, 640);
        setMinimumSize(new Dimension(585, 585));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG);

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(Theme.BG);
        main.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.ACCENT),
                new EmptyBorder(24, 28, 24, 28)));

        JPanel top = UiKit.vertical(4);
        top.add(UiKit.mono("CAPTURE  /  CAMERA STUDIO", 10, true, Theme.ACCENT));
        top.add(UiKit.space(4));
        top.add(UiKit.serif("Camera studio", 26, true, Theme.INK));
        top.add(UiKit.space(3));
        top.add(UiKit.text("Frame your photo inside the viewfinder, capture, then confirm.", 13, false, Theme.MUTED));
        main.add(top, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(0, 12));
        middle.setOpaque(false);
        JPanel select = UiKit.horizontal(12);
        select.add(UiKit.mono("CAMERA DEVICE", 11, true, Theme.MUTED));
        UiKit.styleCombo(devices, false);
        devices.setPreferredSize(new Dimension(340, 35));
        devices.setEnabled(false);
        select.add(devices);
        middle.add(select, BorderLayout.NORTH);

        preview.setPreferredSize(new Dimension(560, 315));
        middle.add(preview, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setOpaque(false);
        statusPanel.add(status, BorderLayout.CENTER);
        middle.add(statusPanel, BorderLayout.SOUTH);
        main.add(middle, BorderLayout.CENTER);

        JPanel bottom = UiKit.horizontal(10);
        UiKit.Button close = new UiKit.Button("Close", UiKit.Button.Style.SUBTLE);
        close.addActionListener(e -> disposeCamera());
        bottom.add(close);
        bottom.add(captureButton);
        bottom.add(retakeButton);
        bottom.add(confirmButton);
        captureButton.setEnabled(false);
        retakeButton.setEnabled(false);
        confirmButton.setEnabled(false);
        captureButton.addActionListener(e -> capture());
        retakeButton.addActionListener(e -> retake());
        confirmButton.addActionListener(e -> confirm());
        main.add(bottom, BorderLayout.SOUTH);
        setContentPane(main);

        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { disposeCamera(); } });
        devices.addActionListener(e -> {
            if (devices.isEnabled() && devices.getSelectedItem() != null)
                connect((CameraProvider.Device) devices.getSelectedItem());
        });
        SwingUtilities.invokeLater(this::discover);
    }

    private void discover() {
        new SwingWorker<List<CameraProvider.Device>, Void>() {
            @Override protected List<CameraProvider.Device> doInBackground() throws Exception { return provider.devices(); }
            @Override protected void done() {
                if (disposed) return;
                try {
                    List<CameraProvider.Device> result = get();
                    if (result.isEmpty()) { status.setText("No camera detected. Use the Upload option instead."); return; }
                    devices.setEnabled(false);
                    for (CameraProvider.Device d : result) devices.addItem(d);
                    devices.setEnabled(true);
                    connect(result.get(0));
                } catch (Exception ex) { status.setText("Camera not available. Install FFmpeg or upload a photo instead."); }
            }
        }.execute();
    }

    private void connect(CameraProvider.Device device) {
        if (disposed) return;
        int request = ++cameraRequest;
        captured = null;
        latestFrame = null;
        captureButton.setEnabled(false);
        retakeButton.setEnabled(false);
        confirmButton.setEnabled(false);
        status.setText("Connecting to " + device.name() + "...");
        preview.repaint();

        javax.swing.Timer frameTimeout = new javax.swing.Timer(4500, e -> {
            if (!disposed && request == cameraRequest && latestFrame == null)
                status.setText("No camera video received. Try another device or upload a photo.");
        });
        frameTimeout.setRepeats(false);
        frameTimeout.start();

        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                if (disposed || request != cameraRequest) return null;
                provider.start(device, frame -> {
                    if (disposed || request != cameraRequest) return;
                    latestFrame = frame;
                    SwingUtilities.invokeLater(() -> {
                        if (disposed || request != cameraRequest || captured != null) return;
                        status.setText("Live preview  ·  Ready to capture");
                        captureButton.setEnabled(true);
                        preview.repaint();
                    });
                });
                if (disposed || request != cameraRequest) provider.stop();
                return null;
            }
            @Override protected void done() {
                if (disposed) return;
                try { get(); } catch (Exception ex) { status.setText("Unable to open camera. Please check permission / FFmpeg setup."); }
            }
        }.execute();
    }

    private void capture() {
        BufferedImage frame = latestFrame;
        if (frame == null) { status.setText("Camera has not provided a picture yet."); return; }
        captured = frame;
        provider.stop();
        captureButton.setEnabled(false);
        retakeButton.setEnabled(true);
        confirmButton.setEnabled(true);
        status.setText("Photo captured. Retake it or confirm to continue.");
        preview.repaint();
    }

    private void retake() {
        CameraProvider.Device d = (CameraProvider.Device) devices.getSelectedItem();
        if (d != null) connect(d);
    }

    private void confirm() {
        if (captured == null) return;
        try { confirmedPicture = ImageTools.normalized(captured); disposeCamera(); }
        catch (IOException e) { status.setText("Couldn't prepare photo: " + e.getMessage()); }
    }

    public byte[] chosenPhoto() { return confirmedPicture == null ? null : confirmedPicture.clone(); }

    private void disposeCamera() {
        if (disposed) return;
        disposed = true;
        ++cameraRequest;
        provider.close();
        dispose();
    }

    private final class PreviewPanel extends JPanel {
        PreviewPanel() { setOpaque(true); setBackground(Theme.DARK_SURFACE); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            a.setColor(Theme.DARK_SURFACE);
            a.fillRect(0, 0, w, h);

            BufferedImage f = captured == null ? latestFrame : captured;
            if (f != null) {
                double ratio = Math.min((double) w / f.getWidth(), (double) h / f.getHeight());
                int iw = Math.max(1, (int) (f.getWidth() * ratio)), ih = Math.max(1, (int) (f.getHeight() * ratio));
                a.drawImage(f, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            } else {
                a.setColor(Theme.DARK_MUTED);
                a.setFont(Theme.mono(12, Font.PLAIN));
                String s = "CAMERA VIEWFINDER STANDBY";
                FontMetrics fm = a.getFontMetrics();
                a.drawString(s, (w - fm.stringWidth(s)) / 2, h / 2);
            }

            // Architectural viewfinder corner brackets
            a.setColor(Theme.ACCENT_2);
            a.setStroke(new BasicStroke(2f));
            int m = 14, len = 18;
            a.drawLine(m, m, m + len, m); a.drawLine(m, m, m, m + len);
            a.drawLine(w - m, m, w - m - len, m); a.drawLine(w - m, m, w - m, m + len);
            a.drawLine(m, h - m, m + len, h - m); a.drawLine(m, h - m, m, h - m - len);
            a.drawLine(w - m, h - m, w - m - len, h - m); a.drawLine(w - m, h - m, w - m, h - m - len);

            a.setColor(Theme.DARK_BORDER);
            a.setStroke(new BasicStroke(1f));
            a.drawRect(0, 0, w - 1, h - 1);
            a.dispose();
        }
    }
}
