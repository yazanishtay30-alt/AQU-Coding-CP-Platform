package com.aqu.coding.auth.media;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/** Replace this adapter to connect a Java-native device camera API if desired. */
public interface CameraProvider extends AutoCloseable {
    record Device(String name, String deviceKey, String backend) {
        @Override public String toString() { return name; }
    }
    List<Device> devices() throws Exception;
    void start(Device device, Consumer<BufferedImage> frameReceiver) throws Exception;
    void stop();
    @Override default void close() { stop(); }
}
