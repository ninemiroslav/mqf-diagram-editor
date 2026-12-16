package io.github.ninemiroslav.mqfdiagrameditor.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Lettura e scrittura dei file di testo con codifica UTF-8.
 */
public final class DocumentFile {

    public static final String DEFAULT_EXTENSION = "mmd";

    private DocumentFile() {
    }

    public static String read(Path path) throws IOException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        return stripBom(content);
    }

    public static void write(Path path, String content) throws IOException {
        Files.writeString(path, content == null ? "" : content, StandardCharsets.UTF_8);
    }

    static String stripBom(String content) {
        if (content != null && !content.isEmpty() && content.charAt(0) == '\uFEFF') {
            return content.substring(1);
        }
        return content == null ? "" : content;
    }

    /**
     * Aggiunge l'estensione solo se il nome del file non ne ha già una.
     */
    public static Path withDefaultExtension(Path path, String defaultExtension) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            return path;
        }
        return path.resolveSibling(name + "." + defaultExtension);
    }

    /**
     * Assicura che il file abbia esattamente l'estensione richiesta (usato per PNG/SVG).
     */
    public static Path withExtension(Path path, String extension) {
        String name = path.getFileName().toString();
        String suffix = "." + extension.toLowerCase(Locale.ROOT);
        if (name.toLowerCase(Locale.ROOT).endsWith(suffix)) {
            return path;
        }
        return path.resolveSibling(name + suffix);
    }

    public static String baseName(Path path) {
        if (path == null) {
            return "diagramma";
        }
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            return name.substring(0, dot);
        }
        return name;
    }

    public static String fileName(Path path) {
        if (path == null) {
            return "Senza titolo";
        }
        Path fileName = path.getFileName();
        return fileName == null ? path.toString() : fileName.toString();
    }
}
