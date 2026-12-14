package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.media.ImageTools;
import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/** An explicit review / confirm stage for both camera and uploaded images. */
public final class PhotoDialog extends JDialog {
    public record Result(boolean confirmed, byte[] picture) { }
    private byte[] pending;
    private Result result = new Result(false, null);
    private final UiKit.Avatar avatar;
    private final JLabel feedback = UiKit.text("PNG and JPEG supported. Images are resized automatically.", 12, false, Theme.MUTED);

    private PhotoDialog(Window owner, byte[] initial, String fullName) {
        super(owner, "Profile picture", ModalityType.APPLICATION_MODAL);
        pending = initial == null ? null : initial.clone();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(500, 520);
        setMinimumSize(new Dimension(450, 480));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.BG);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.ACCENT),
                new EmptyBorder(26, 30, 26, 30)));

        JPanel title = UiKit.vertical(4);
        title.add(UiKit.mono("PROFILE  /  PORTRAIT", 10, true, Theme.ACCENT));
        title.add(UiKit.space(4));
        title.add(UiKit.serif("Your profile photo", 26, true, Theme.INK));
        title.add(UiKit.space(4));
        title.add(UiKit.text("Choose an image and preview it before saving.", 13, false, Theme.MUTED));
        content.add(title, BorderLayout.NORTH);

        JPanel center = UiKit.vertical(0);
        center.add(UiKit.space(12));
        avatar = new UiKit.Avatar(148, pending, fullName);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(avatar);
        center.add(UiKit.space(22));

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        UiKit.Button upload = new UiKit.Button("Upload image", UiKit.Button.Style.SECONDARY);
        UiKit.Button camera = new UiKit.Button("Use camera", UiKit.Button.Style.SECONDARY);
        actions.add(upload);
        actions.add(camera);
        center.add(actions);
        center.add(UiKit.space(16));
        feedback.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(feedback);
        content.add(center, BorderLayout.CENTER);

        JPanel bottomWrap = new JPanel(new BorderLayout(0, 14));
        bottomWrap.setOpaque(false);
        bottomWrap.add(UiKit.separator(), BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1, 3, 10, 0));
        bottom.setOpaque(false);
        UiKit.Button cancel = new UiKit.Button("Cancel", UiKit.Button.Style.SUBTLE);
        UiKit.Button remove = new UiKit.Button("Remove", UiKit.Button.Style.DANGER);
        UiKit.Button confirm = new UiKit.Button("Confirm", UiKit.Button.Style.PRIMARY);
        cancel.addActionListener(e -> dispose());
        remove.addActionListener(e -> {
            pending = null;
            avatar.setData(null, fullName);
            feedback.setForeground(Theme.MUTED);
            feedback.setText("Profile photo removed from the preview.");
        });
        confirm.addActionListener(e -> {
            result = new Result(true, pending == null ? null : pending.clone());
            dispose();
        });
        upload.addActionListener(e -> chooseFile(fullName, upload, camera, confirm));
        camera.addActionListener(e -> {
            CameraDialog dialog = new CameraDialog(this);
            dialog.setVisible(true);
            byte[] selection = dialog.chosenPhoto();
            if (selection != null) {
                pending = selection;
                avatar.setData(pending, fullName);
                feedback.setForeground(Theme.SUCCESS);
                feedback.setText("Camera photo ready. Click Confirm to save.");
            }
        });
        bottom.add(cancel);
        bottom.add(remove);
        bottom.add(confirm);
        bottomWrap.add(bottom, BorderLayout.CENTER);
        content.add(bottomWrap, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void chooseFile(String name, JButton upload, JButton camera, JButton confirm) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a profile picture");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Pictures (JPEG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path selected = chooser.getSelectedFile().toPath();
        upload.setEnabled(false);
        camera.setEnabled(false);
        confirm.setEnabled(false);
        feedback.setForeground(Theme.MUTED);
        feedback.setText("Preparing selected photo...");
        new SwingWorker<byte[], Void>() {
            @Override protected byte[] doInBackground() throws Exception { return ImageTools.fromFile(selected); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                upload.setEnabled(true);
                camera.setEnabled(true);
                confirm.setEnabled(true);
                try {
                    byte[] bytes = get();
                    pending = bytes;
                    avatar.setData(pending, name);
                    feedback.setForeground(Theme.SUCCESS);
                    feedback.setText("Image loaded. Click Confirm to save.");
                } catch (Exception ex) {
                    Throwable why = ex.getCause() == null ? ex : ex.getCause();
                    feedback.setForeground(Theme.ERROR);
                    feedback.setText("Unable to load this picture: " + why.getMessage());
                }
            }
        }.execute();
    }

    public static Result choose(Window owner, byte[] initial, String name) {
        PhotoDialog d = new PhotoDialog(owner, initial, name);
        d.setVisible(true);
        return d.result;
    }
}
