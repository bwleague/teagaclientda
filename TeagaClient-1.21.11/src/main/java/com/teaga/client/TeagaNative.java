package com.teaga.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class TeagaNative {
    private TeagaNative() {}

    static void load() {
        String name = System.mapLibraryName("teaga_core");
        try (InputStream in = TeagaNative.class.getResourceAsStream("/natives/" + name)) {
            if (in == null) throw new IllegalStateException("Biblioteca ausente no jar: " + name);
            Path dir = Files.createTempDirectory("teaga");
            Path lib = dir.resolve(name);
            Files.copy(in, lib, StandardCopyOption.REPLACE_EXISTING);
            dir.toFile().deleteOnExit();
            lib.toFile().deleteOnExit();
            System.load(lib.toAbsolutePath().toString());
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao extrair o nucleo Rust", e);
        }
    }

    public static native void init(String configPath);
    public static native void snapshot(int[] out);
    public static native void click(int button);
    public static native void toggle(int id);
    public static native void cycleTime();
    public static native void cycleOpacity();
    public static native void move(int id, int x, int y, int maxX, int maxY);
    public static native void save();
    public static native float zoom(boolean active);
}
