package io.github.ninemiroslav.mqfdiagrameditor.ui;

import javax.swing.UIManager;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Font e dimensioni dell'interfaccia derivati dal font di default di FlatLaf.
 *
 * <p>In questo modo l'interfaccia mantiene la stessa gerarchia tipografica sia
 * alla scala 100% sia con {@code -Dflatlaf.uiScale=1.5} (o superiore), senza
 * mischiare menu grandi e testi/icone fissi in pixel.</p>
 */
public final class UiFonts {

    /** Dimensione del font di default di FlatLaf alla scala 1.0. */
    private static final float BASE_UI_SIZE = 13f;

    private static final String[] MONO_CANDIDATES = {
            "JetBrains Mono", "Fira Code", "Cascadia Code", "Cascadia Mono", "Source Code Pro",
            "DejaVu Sans Mono", "Liberation Mono", "Consolas", "Menlo", "Monaco"
    };

    private static String cachedMonospaceFamily;

    private UiFonts() {
    }

    public static float baseUiSize() {
        Font font = UIManager.getFont("defaultFont");
        if (font == null) {
            font = UIManager.getFont("Label.font");
        }
        return font != null && font.getSize2D() > 0 ? font.getSize2D() : BASE_UI_SIZE;
    }

    public static float uiScale() {
        return Math.max(0.75f, baseUiSize() / BASE_UI_SIZE);
    }

    /** Converte una dimensione pensata per la scala 100% nella dimensione corrente. */
    public static int scaled(int pixels) {
        return Math.max(1, Math.round(pixels * uiScale()));
    }

    /** Dimensione font espressa come scostamento dal font UI di base (es. -2 per l'header). */
    public static float fontSize(float delta) {
        return Math.max(9f, baseUiSize() + delta);
    }

    private static Font baseFont() {
        Font font = UIManager.getFont("defaultFont");
        if (font == null) {
            font = UIManager.getFont("Label.font");
        }
        return font != null ? font : new Font(Font.DIALOG, Font.PLAIN, Math.round(BASE_UI_SIZE));
    }

    public static Font uiFont(float delta) {
        return baseFont().deriveFont(Font.PLAIN, fontSize(delta));
    }

    public static Font uiFont(float delta, int style) {
        return baseFont().deriveFont(style, fontSize(delta));
    }

    public static Font monospace(float delta) {
        float size = fontSize(delta);
        return new Font(monospaceFamily(), Font.PLAIN, Math.max(9, Math.round(size))).deriveFont(size);
    }

    public static String monospaceFamily() {
        if (cachedMonospaceFamily != null) {
            return cachedMonospaceFamily;
        }
        try {
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : MONO_CANDIDATES) {
                if (available.contains(candidate)) {
                    cachedMonospaceFamily = candidate;
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
            // In ambienti senza font disponibili si usa il font logico.
        }
        cachedMonospaceFamily = Font.MONOSPACED;
        return cachedMonospaceFamily;
    }
}
