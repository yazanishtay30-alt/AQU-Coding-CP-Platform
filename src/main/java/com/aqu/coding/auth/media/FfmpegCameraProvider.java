package com.aqu.coding.auth.media;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** Optional FFmpeg-backed hardware camera; FFmpeg must be on PATH. No native Java dependencies. */
public final class FfmpegCameraProvider implements CameraProvider {
    private volatile Process process;
    private final String ffmpeg = System.getenv().getOrDefault("AQU_FFMPEG", "ffmpeg");

    @Override public List<Device> devices() throws Exception {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            String text = listOutput(List.of(ffmpeg, "-hide_banner", "-list_devices", "true", "-f", "dshow", "-i", "dummy"));
            List<Device> result = new ArrayList<>();
            Matcher m = Pattern.compile("\\\"([^\\\"]+)\\\" \\(video\\)").matcher(text);
            while (m.find()) result.add(new Device(m.group(1), m.group(1), "dshow"));
            return result;
        }
        if (os.contains("mac")) {
            String text = listOutput(List.of(ffmpeg, "-hide_banner", "-f", "avfoundation", "-list_devices", "true", "-i", ""));
            List<Device> result = new ArrayList<>();
            Matcher m = Pattern.compile("\\[(\\d+)\\] ([^\\r\\n]+)").matcher(text);
            boolean withinVideo = false;
            for (String line : text.split("\\R")) {
                if (line.contains("AVFoundation video devices")) withinVideo = true;
                if (line.contains("AVFoundation audio devices")) withinVideo = false;
                if (withinVideo) {
                    m.reset(line);
                    if (m.find()) result.add(new Device(m.group(2), m.group(1), "avfoundation"));
                }
            }
            return result;
        }
        // Linux Video4Linux2. A device can exist without access permission.
        Path dev = Path.of("/dev");
        List<Device> result = new ArrayList<>();
        if (Files.isDirectory(dev)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dev, "video*")) {
                for (Path p : stream) result.add(new Device(p.getFileName().toString(), p.toString(), "v4l2"));
            }
        }
        result.sort(Comparator.comparing(Device::name));
        return result;
    }

    private String listOutput(List<String> args) throws Exception {
        Process p = new ProcessBuilder(args).redirectErrorStream(true).start();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Thread collector = new Thread(() -> {
            try (InputStream in = p.getInputStream()) {
                byte[] buf = new byte[2048]; int n;
                while ((n = in.read(buf)) != -1 && bytes.size() < 1_000_000) bytes.write(buf, 0, n);
            } catch (IOException ignored) { }
        }, "camera-device-list");
        collector.setDaemon(true);
        collector.start();
        if (!p.waitFor(5, TimeUnit.SECONDS)) { p.destroyForcibly(); throw new IOException("Camera detection timed out."); }
        collector.join(1000);
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    @Override public synchronized void start(Device device, Consumer<BufferedImage> receiver) throws Exception {
        stop();
        List<String> command = new ArrayList<>(List.of(ffmpeg, "-hide_banner", "-loglevel", "error", "-nostdin"));
        switch (device.backend()) {
            case "dshow" -> command.addAll(List.of("-f", "dshow", "-framerate", "10", "-i", "video=" + device.deviceKey()));
            case "avfoundation" -> command.addAll(List.of("-f", "avfoundation", "-framerate", "10", "-i", device.deviceKey() + ":none"));
            case "v4l2" -> command.addAll(List.of("-f", "v4l2", "-framerate", "10", "-i", device.deviceKey()));
            default -> throw new IOException("Unsupported camera backend.");
        }
        command.addAll(List.of("-an", "-vf", "scale=640:-2", "-r", "10", "-q:v", "6", "-f", "image2pipe", "-vcodec", "mjpeg", "pipe:1"));
        Process local = new ProcessBuilder(command).start();
        process = local;
        Thread logs = new Thread(() -> {
            try (InputStream err = local.getErrorStream()) { err.transferTo(OutputStream.nullOutputStream()); }
            catch (IOException ignored) { }
        }, "camera-ffmpeg-log");
        logs.setDaemon(true);
        logs.start();
        Thread read = new Thread(() -> readJpegs(local, receiver), "camera-live-preview");
        read.setDaemon(true);
        read.start();
    }

    private void readJpegs(Process local, Consumer<BufferedImage> receiver) {
        try (BufferedInputStream stream = new BufferedInputStream(local.getInputStream(), 16_384)) {
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream(100_000);
            int last = -1, current;
            boolean inside = false;
            while (process == local && (current = stream.read()) != -1) {
                if (!inside && last == 0xFF && current == 0xD8) {
                    jpeg.reset(); jpeg.write(0xFF); jpeg.write(0xD8); inside = true;
                } else if (inside) {
                    jpeg.write(current);
                    if (last == 0xFF && current == 0xD9) {
                        BufferedImage frame = ImageIO.read(new ByteArrayInputStream(jpeg.toByteArray()));
                        if (frame != null) receiver.accept(frame);
                        inside = false;
                    }
                    if (jpeg.size() > 3_000_000) inside = false;
                }
                last = current;
            }
        } catch (IOException ignored) {
            // The UI presents an unavailable state if no frames arrive.
        }
    }

    @Override public synchronized void stop() {
        Process old = process;
        process = null;
        if (old != null) {
            old.destroy();
            if (old.isAlive()) old.destroyForcibly();
        }
    }
}
