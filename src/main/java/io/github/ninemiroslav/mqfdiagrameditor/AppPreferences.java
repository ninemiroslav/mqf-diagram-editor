package io.github.ninemiroslav.mqfdiagrameditor;

import java.awt.Rectangle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.prefs.Preferences;

/**
 * Preferenze utente persistenti (tema, finestra, ultime cartelle usate).
 */
public final class AppPreferences {

    private static final String KEY_THEME = "theme";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_DIVIDER = "dividerFraction";
    private static final String KEY_LAST_DIR = "lastDirectory";
    private static final String KEY_LAST_EXPORT_DIR = "lastExportDirectory";
    private static final String KEY_WIN_X = "window.x";
    private static final String KEY_WIN_Y = "window.y";
    private static final String KEY_WIN_W = "window.width";
    private static final String KEY_WIN_H = "window.height";
    private static final String KEY_WIN_MAX = "window.maximized";

    private static final double DEFAULT_DIVIDER = 0.40;

    private final Preferences prefs;

    public AppPreferences() {
        this(Preferences.userNodeForPackage(App.class));
    }

    AppPreferences(Preferences prefs) {
        this.prefs = prefs;
    }

    public AppTheme theme() {
        String value = prefs.get(KEY_THEME, AppTheme.LIGHT.name());
        try {
            return AppTheme.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return AppTheme.LIGHT;
        }
    }

    public void setTheme(AppTheme theme) {
        prefs.put(KEY_THEME, theme.name());
    }

    /**
     * Codice lingua salvato ({@code it} o {@code en}), oppure {@code null} se
     * l'utente non ha ancora scelto esplicitamente.
     */
    public String language() {
        String value = prefs.get(KEY_LANGUAGE, null);
        if ("it".equalsIgnoreCase(value)) {
            return "it";
        }
        if ("en".equalsIgnoreCase(value)) {
            return "en";
        }
        return null;
    }

    public void setLanguage(String languageCode) {
        if ("it".equalsIgnoreCase(languageCode)) {
            prefs.put(KEY_LANGUAGE, "it");
        } else if ("en".equalsIgnoreCase(languageCode)) {
            prefs.put(KEY_LANGUAGE, "en");
        }
    }

    public double dividerFraction() {
        double value = prefs.getDouble(KEY_DIVIDER, DEFAULT_DIVIDER);
        if (Double.isNaN(value) || value < 0.2 || value > 0.75) {
            return DEFAULT_DIVIDER;
        }
        return value;
    }

    public void setDividerFraction(double fraction) {
        prefs.putDouble(KEY_DIVIDER, Math.max(0.2, Math.min(0.75, fraction)));
    }

    public Path lastDirectory() {
        return existingDirectoryOrDefault(prefs.get(KEY_LAST_DIR, null));
    }

    public void setLastDirectory(Path directory) {
        if (directory != null) {
            prefs.put(KEY_LAST_DIR, directory.toAbsolutePath().toString());
        }
    }

    public Path lastExportDirectory() {
        String stored = prefs.get(KEY_LAST_EXPORT_DIR, null);
        if (stored == null) {
            return lastDirectory();
        }
        return existingDirectoryOrDefault(stored);
    }

    public void setLastExportDirectory(Path directory) {
        if (directory != null) {
            prefs.put(KEY_LAST_EXPORT_DIR, directory.toAbsolutePath().toString());
        }
    }

    public Rectangle windowBounds() {
        int w = prefs.getInt(KEY_WIN_W, 0);
        int h = prefs.getInt(KEY_WIN_H, 0);
        if (w < 640 || h < 480) {
            return null;
        }
        int x = prefs.getInt(KEY_WIN_X, Integer.MIN_VALUE);
        int y = prefs.getInt(KEY_WIN_Y, Integer.MIN_VALUE);
        if (x == Integer.MIN_VALUE || y == Integer.MIN_VALUE) {
            return null;
        }
        return new Rectangle(x, y, w, h);
    }

    public void setWindowBounds(Rectangle bounds) {
        prefs.putInt(KEY_WIN_X, bounds.x);
        prefs.putInt(KEY_WIN_Y, bounds.y);
        prefs.putInt(KEY_WIN_W, bounds.width);
        prefs.putInt(KEY_WIN_H, bounds.height);
    }

    public boolean windowMaximized() {
        return prefs.getBoolean(KEY_WIN_MAX, false);
    }

    public void setWindowMaximized(boolean maximized) {
        prefs.putBoolean(KEY_WIN_MAX, maximized);
    }

    public void flush() {
        try {
            prefs.flush();
        } catch (Exception ignored) {
            // Le preferenze restano comunque valide per la sessione corrente.
        }
    }

    private static Path existingDirectoryOrDefault(String stored) {
        Path fallback = Path.of(System.getProperty("user.home", "."));
        if (stored == null || stored.isBlank()) {
            return fallback;
        }
        try {
            Path path = Path.of(stored);
            return Files.isDirectory(path) ? path : fallback;
        } catch (Exception ex) {
            return fallback;
        }
    }
}
