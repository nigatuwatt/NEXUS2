package com.nexus.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ResourceLoader {
    private ResourceLoader() {
    }

    public static String readText(String relativePath) throws IOException {
        Path path = Paths.get(relativePath);
        if (Files.exists(path)) {
            return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        }
        ClassLoader cl = ResourceLoader.class.getClassLoader();
        String cpPath = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        try (InputStream in = cl.getResourceAsStream(cpPath)) {
            if (in != null) {
                byte[] bytes = in.readAllBytes();
                return new String(bytes, StandardCharsets.UTF_8);
            }
        }
        throw new IOException("Resource not found: " + relativePath);
    }
}
