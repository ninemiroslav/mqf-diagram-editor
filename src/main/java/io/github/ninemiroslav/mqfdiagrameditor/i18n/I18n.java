package io.github.ninemiroslav.mqfdiagrameditor.i18n;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Internazionalizzazione dell'interfaccia (italiano e inglese).
 *
 * <p>Il bundle di base ({@code i18n/messages.properties}) è in inglese ed è
 * anche il fallback per le lingue non ancora tradotte; {@code messages_it.properties}
 * contiene la versione italiana. I segnaposto sono nel formato {@code {0}}, {@code {1}}.</p>
 */
public final class I18n {

    public static final Locale ITALIAN = Locale.ITALIAN;
    public static final Locale ENGLISH = Locale.ENGLISH;

    private static final String BUNDLE_NAME = "i18n.messages";

    private static volatile Locale locale = ENGLISH;
    private static volatile ResourceBundle bundle = loadBundle(ENGLISH);

    private I18n() {
    }

    private static ResourceBundle loadBundle(Locale target) {
        // Senza fallback alla locale di default del sistema: l'inglese (bundle di base)
        // deve restare inglese anche su un sistema configurato in italiano.
        ResourceBundle.Control control = ResourceBundle.Control.getNoFallbackControl(
                ResourceBundle.Control.FORMAT_PROPERTIES);
        return ResourceBundle.getBundle(BUNDLE_NAME, target, control);
    }

    /**
     * Imposta la lingua dell'interfaccia. Codici supportati: {@code it}, {@code en};
     * qualsiasi altro valore ricade sull'inglese.
     */
    public static void setLocale(Locale newLocale) {
        Locale normalized = normalize(newLocale);
        bundle = loadBundle(normalized);
        locale = normalized;
    }

    public static Locale locale() {
        return locale;
    }

    public static String languageCode() {
        return locale.getLanguage();
    }

    /**
     * Sceglie la lingua iniziale: preferenza salvata se valida, altrimenti
     * italiano se il sistema è in italiano, inglese per tutte le altre lingue.
     */
    public static Locale resolveInitialLocale(String savedCode) {
        if ("it".equalsIgnoreCase(savedCode)) {
            return ITALIAN;
        }
        if ("en".equalsIgnoreCase(savedCode)) {
            return ENGLISH;
        }
        return Locale.getDefault().getLanguage().equalsIgnoreCase("it") ? ITALIAN : ENGLISH;
    }

    private static Locale normalize(Locale target) {
        if (target != null && "it".equalsIgnoreCase(target.getLanguage())) {
            return ITALIAN;
        }
        return ENGLISH;
    }

    public static String t(String key, Object... args) {
        String pattern = bundle.getString(key);
        if (args == null || args.length == 0) {
            return pattern;
        }
        String result = pattern;
        for (int i = 0; i < args.length; i++) {
            result = result.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return result;
    }
}
