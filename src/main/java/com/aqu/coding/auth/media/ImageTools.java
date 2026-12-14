package com.aqu.coding.auth.media;

import com.aqu.coding.auth.config.AuthConfig;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;

public final class ImageTools {
    private ImageTools() { }

    public static byte[] fromFile(Path path) throws IOException {
        if (Files.size(path) > 12_000_000L) throw new IOException("Photo is too large (maximum 12 MB).");
        try (ImageInputStream stream = ImageIO.createImageInputStream(path.toFile())) {
            if (stream == null) throw new IOException("Could not open the selected image.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Select a JPEG, PNG, or supported image file.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 5000 || height > 5000 || (long)width * height > 16_000_000)
                    throw new IOException("Photo resolution is too large.");
                return normalized(reader.read(0));
            } finally { reader.dispose(); }
        }
    }

    public static byte[] normalized(BufferedImage original) throws IOException {
        if (original == null) throw new IOException("Invalid or unreadable image.");
        if (original.getWidth() <= 0 || original.getHeight() <= 0) throw new IOException("Invalid image dimensions.");
        if ((long)original.getWidth() * original.getHeight() > 24_000_000) throw new IOException("Image is too large.");
        double ratio = Math.min(512.0 / original.getWidth(), 512.0 / original.getHeight());
        ratio = Math.min(1.0, ratio);
        int width = Math.max(1, (int)Math.round(original.getWidth() * ratio));
        int height = Math.max(1, (int)Math.round(original.getHeight() * ratio));
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);
            g.drawImage(original, 0, 0, width, height, null);
        } finally { g.dispose(); }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(resized, "jpg", out);
        byte[] bytes = out.toByteArray();
        if (bytes.length > AuthConfig.MAX_PROFILE_BYTES) throw new IOException("Compressed image is too large.");
        return bytes;
    }

    public static BufferedImage decode(byte[] bytes) {
        if (bytes == null) return null;
        try { return ImageIO.read(new ByteArrayInputStream(bytes)); }
        catch (IOException ex) { return null; }
    }

    public static BufferedImage fit(BufferedImage image, int maxWidth, int maxHeight) {
        if (image == null) return null;
        double r = Math.min((double)maxWidth / image.getWidth(), (double)maxHeight / image.getHeight());
        int w = Math.max(1, (int)Math.round(image.getWidth() * r));
        int h = Math.max(1, (int)Math.round(image.getHeight() * r));
        BufferedImage output = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        try { g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(image, 0, 0, w, h, null); }
        finally { g.dispose(); }
        return output;
    }
}
