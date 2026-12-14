package com.aqu.coding.auth.cp;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Atomic per-student persistence for Competitive Programming roadmap progress. */
public final class CpProgressStore {
    private final Path directory;

    public CpProgressStore(Path directory) {
        this.directory = Objects.requireNonNull(directory).toAbsolutePath();
    }

    private Path file(String studentId) {
        if (studentId == null || !studentId.matches("[A-Za-z0-9][A-Za-z0-9-]{4,19}")) {
            throw new IllegalArgumentException("Invalid student identifier.");
        }
        return directory.resolve(studentId + ".bin");
    }

    @SuppressWarnings("unchecked")
    public synchronized Map<String, CpTopicProgress> load(String studentId) {
        Path target = file(studentId);
        if (!Files.isRegularFile(target)) return Map.of();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(target))) {
            Object obj = in.readObject();
            if (!(obj instanceof Map<?, ?> raw)) throw new IOException("Corrupt CP progress file.");
            Map<String, CpTopicProgress> clean = new LinkedHashMap<>();
            for (var entry : raw.entrySet()) {
                if (entry.getKey() instanceof String k && entry.getValue() instanceof CpTopicProgress v) {
                    clean.put(k, v);
                }
            }
            return Collections.unmodifiableMap(clean);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("Unable to read CP progress: " + ex.getMessage(), ex);
        }
    }

    public synchronized void save(String studentId, Map<String, CpTopicProgress> progress) {
        Objects.requireNonNull(progress);
        Path target = file(studentId);
        Path temp = null;
        try {
            Files.createDirectories(target.getParent());
            temp = Files.createTempFile(target.getParent(), "cp-", ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(new LinkedHashMap<>(progress));
            }
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save CP progress: " + ex.getMessage(), ex);
        } finally {
            if (temp != null) try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }
}
