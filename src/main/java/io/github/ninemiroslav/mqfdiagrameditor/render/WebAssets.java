package io.github.ninemiroslav.mqfdiagrameditor.render;

import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.CRC32;

/**
 * Individua (o estrae dalla cache) gli asset web locali del visualizzatore.
 *
 * <p>Quando l'applicazione gira da cartella di build (target/classes) usa
 * direttamente i file; quando gira da jar estrae viewer.html e mermaid.min.js
 * in una cache utente, così WebView può caricarli via file:// senza rete.</p>
 */
final class WebAssets {

    private static final String ASSET_VERSION = "web-11.12.0";
    private static final String[] FILES = {"viewer.html", "mermaid.min.js"};

    private WebAssets() {
    }

    static URL viewerUrl() throws IOException {
        URL viewer = WebAssets.class.getResource("/web/viewer.html");
        if (viewer == null) {
            throw new IOException(I18n.t("render.viewerMissing"));
        }
        if ("file".equals(viewer.getProtocol())) {
            try {
                Path viewerPath = Path.of(viewer.toURI());
                Path parent = viewerPath.getParent();
                if (parent != null && Files.isRegularFile(parent.resolve("mermaid.min.js"))) {
                    return viewer;
                }
            } catch (URISyntaxException | RuntimeException ignored) {
                // In caso di dubbio si passa all'estrazione in cache.
            }
        }
        Path directory = extractToCache();
        return directory.resolve("viewer.html").toUri().toURL();
    }

    private static Path extractToCache() throws IOException {
        String version = ASSET_VERSION + "-" + viewerFingerprint();
        Path directory;
        try {
            Path base = Path.of(System.getProperty("user.home", "."), ".cache", "mqf-diagram-editor");
            directory = base.resolve(version);
            Files.createDirectories(directory);
        } catch (IOException | RuntimeException ex) {
            directory = Files.createTempDirectory("mqf-diagram-editor-" + version + "-");
            directory.toFile().deleteOnExit();
        }

        for (String name : FILES) {
            Path target = directory.resolve(name);
            if (Files.isRegularFile(target) && Files.size(target) > 0) {
                continue;
            }
            try (InputStream in = WebAssets.class.getResourceAsStream("/web/" + name)) {
                if (in == null) {
                    throw new IOException(I18n.t("render.assetMissing", name));
                }
                Path temp = Files.createTempFile(directory, name + "-", ".tmp");
                try {
                    Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                    try {
                        Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException atomicNotSupported) {
                        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(temp);
                }
            }
        }
        return directory;
    }

    /**
     * Impronta del viewer: cambiando viewer.html si crea automaticamente una nuova
     * cartella di cache, evitando di riutilizzare una versione obsoleta.
     */
    private static String viewerFingerprint() {
        try (InputStream in = WebAssets.class.getResourceAsStream("/web/viewer.html")) {
            if (in == null) {
                return "0";
            }
            CRC32 crc = new CRC32();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                crc.update(buffer, 0, read);
            }
            return Long.toHexString(crc.getValue());
        } catch (IOException ex) {
            return "0";
        }
    }
}
