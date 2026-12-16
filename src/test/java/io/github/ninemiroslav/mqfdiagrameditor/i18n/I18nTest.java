package io.github.ninemiroslav.mqfdiagrameditor.i18n;

import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class I18nTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\d+)}");

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle("i18n.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    @Test
    void englishAndItalianBundlesHaveTheSameKeys() {
        ResourceBundle english = bundle(Locale.ENGLISH);
        ResourceBundle italian = bundle(Locale.ITALIAN);
        Set<String> englishKeys = new TreeSet<>(english.keySet());
        Set<String> italianKeys = new TreeSet<>(italian.keySet());

        assertFalse(englishKeys.isEmpty());
        assertEquals(englishKeys, italianKeys);
    }

    @Test
    void placeholdersMatchBetweenLanguages() {
        ResourceBundle english = bundle(Locale.ENGLISH);
        ResourceBundle italian = bundle(Locale.ITALIAN);
        for (String key : english.keySet()) {
            assertEquals(maxPlaceholder(english.getString(key)), maxPlaceholder(italian.getString(key)),
                    "Segnaposto diversi per la chiave " + key);
        }
    }

    @Test
    void translationsAreNotEmptyAndReasonable() {
        ResourceBundle english = bundle(Locale.ENGLISH);
        ResourceBundle italian = bundle(Locale.ITALIAN);
        for (String key : english.keySet()) {
            assertFalse(english.getString(key).isBlank(), "Testo inglese vuoto per " + key);
            assertFalse(italian.getString(key).isBlank(), "Testo italiano vuoto per " + key);
        }
        assertEquals("Untitled", english.getString("document.untitled"));
        assertEquals("Senza titolo", italian.getString("document.untitled"));
    }

    @Test
    void switchingLocaleChangesTranslationsAndReplacesPlaceholders() {
        Locale previous = I18n.locale();
        try {
            I18n.setLocale(I18n.ITALIAN);
            assertEquals("Senza titolo", I18n.t("document.untitled"));
            assertEquals("Errore di sintassi alla riga 4", I18n.t("status.syntaxErrorLine", 4));

            I18n.setLocale(I18n.ENGLISH);
            assertEquals("Untitled", I18n.t("document.untitled"));
            assertEquals("Syntax error on line 4", I18n.t("status.syntaxErrorLine", 4));
            assertEquals("Line 2, Col 3", I18n.t("status.position", 2, 3));
        } finally {
            I18n.setLocale(previous);
        }
    }

    @Test
    void resolveInitialLocaleUsesSavedPreferenceThenSystemLanguage() {
        assertEquals(I18n.ITALIAN, I18n.resolveInitialLocale("it"));
        assertEquals(I18n.ENGLISH, I18n.resolveInitialLocale("en"));
        Locale detected = I18n.resolveInitialLocale(null);
        assertTrue(detected.equals(I18n.ITALIAN) || detected.equals(I18n.ENGLISH));
        assertEquals(detected, I18n.resolveInitialLocale("fr"));
    }

    private static int maxPlaceholder(String text) {
        Matcher matcher = PLACEHOLDER.matcher(text);
        int max = -1;
        while (matcher.find()) {
            max = Math.max(max, Integer.parseInt(matcher.group(1)));
        }
        return max;
    }
}
