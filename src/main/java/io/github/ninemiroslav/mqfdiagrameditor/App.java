package io.github.ninemiroslav.mqfdiagrameditor;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import io.github.ninemiroslav.mqfdiagrameditor.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.util.Map;

/**
 * Punto di ingresso di Mqf Diagram Editor.
 */
public final class App {

    private static final String ACCENT_HEX = "#6C5CE7";
    private static final Color ACCENT = new Color(0x6C5CE7);

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("swing.aatext", "true");
        I18n.setLocale(I18n.resolveInitialLocale(null));
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println(I18n.t("app.headlessError"));
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            AppPreferences prefs = new AppPreferences();
            I18n.setLocale(I18n.resolveInitialLocale(prefs.language()));
            AppTheme theme = prefs.theme();
            installLookAndFeel(theme);
            MainFrame frame = new MainFrame(prefs, theme);
            frame.setVisible(true);
            frame.start();
        });
    }

    /**
     * Installa FlatLaf nel tema richiesto. Può essere richiamato anche a runtime
     * prima di FlatLaf.updateUI() per cambiare tema senza riavviare.
     */
    public static void installLookAndFeel(AppTheme theme) {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", ACCENT_HEX));
        if (theme.isDark()) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        UIManager.put("Component.accentColor", ACCENT);
    }
}
