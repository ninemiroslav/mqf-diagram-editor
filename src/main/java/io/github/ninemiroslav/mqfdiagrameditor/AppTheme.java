package io.github.ninemiroslav.mqfdiagrameditor;

import java.awt.Color;

/**
 * Palette dell'applicazione e configurazione del tema Mermaid corrispondente.
 */
public enum AppTheme {

    LIGHT(
            "default", "#ffffff", false,
            new Color(0xFFFFFF), new Color(0x24292F), new Color(0x24292F),
            new Color(0xCFE2FF), new Color(0x1F2328), new Color(0xF5F6FA),
            new Color(0xF6F7F9), new Color(0x5F6B7A), new Color(0xE5E7EB), new Color(0xFFE4E1),
            new Color(0x6E7781), new Color(0x6C3BD1), new Color(0x0A7F3F), new Color(0xB45309),
            new Color(0xCF222E), new Color(0x57606A), new Color(0x24292F), new Color(0x8250DF),
            new Color(0xE3E8FF), new Color(0x6C5CE7),
            new Color(0x57606A), new Color(0xC9372C)
    ),

    DARK(
            "dark", "#1e1e1e", true,
            new Color(0x1E1F22), new Color(0xD4D4D4), new Color(0xE6E6E6),
            new Color(0x2F4A7A), new Color(0xFFFFFF), new Color(0x26282C),
            new Color(0x1B1C1F), new Color(0x8B929C), new Color(0x2B2D30), new Color(0x4A2628),
            new Color(0x8B92A0), new Color(0xC792EA), new Color(0xA5D6A7), new Color(0xF78C6C),
            new Color(0x89DDFF), new Color(0x9AA4B2), new Color(0xD4D4D4), new Color(0xFFCB6B),
            new Color(0x2D3A5C), new Color(0x82AAFF),
            new Color(0xAEB6C2), new Color(0xFF7B72)
    );

    private final String mermaidTheme;
    private final String previewBackgroundHex;
    private final boolean dark;

    private final Color editorBackground;
    private final Color editorForeground;
    private final Color caretColor;
    private final Color selectionBackground;
    private final Color selectionForeground;
    private final Color currentLineBackground;
    private final Color gutterBackground;
    private final Color gutterForeground;
    private final Color gutterBorder;
    private final Color errorLineBackground;
    private final Color commentColor;
    private final Color keywordColor;
    private final Color stringColor;
    private final Color numberColor;
    private final Color operatorColor;
    private final Color separatorColor;
    private final Color identifierColor;
    private final Color directiveColor;
    private final Color matchedBracketBackground;
    private final Color matchedBracketBorder;
    private final Color secondaryText;
    private final Color errorAccent;

    AppTheme(String mermaidTheme, String previewBackgroundHex, boolean dark,
             Color editorBackground, Color editorForeground, Color caretColor,
             Color selectionBackground, Color selectionForeground, Color currentLineBackground,
             Color gutterBackground, Color gutterForeground, Color gutterBorder, Color errorLineBackground,
             Color commentColor, Color keywordColor, Color stringColor, Color numberColor,
             Color operatorColor, Color separatorColor, Color identifierColor, Color directiveColor,
             Color matchedBracketBackground, Color matchedBracketBorder,
             Color secondaryText, Color errorAccent) {
        this.mermaidTheme = mermaidTheme;
        this.previewBackgroundHex = previewBackgroundHex;
        this.dark = dark;
        this.editorBackground = editorBackground;
        this.editorForeground = editorForeground;
        this.caretColor = caretColor;
        this.selectionBackground = selectionBackground;
        this.selectionForeground = selectionForeground;
        this.currentLineBackground = currentLineBackground;
        this.gutterBackground = gutterBackground;
        this.gutterForeground = gutterForeground;
        this.gutterBorder = gutterBorder;
        this.errorLineBackground = errorLineBackground;
        this.commentColor = commentColor;
        this.keywordColor = keywordColor;
        this.stringColor = stringColor;
        this.numberColor = numberColor;
        this.operatorColor = operatorColor;
        this.separatorColor = separatorColor;
        this.identifierColor = identifierColor;
        this.directiveColor = directiveColor;
        this.matchedBracketBackground = matchedBracketBackground;
        this.matchedBracketBorder = matchedBracketBorder;
        this.secondaryText = secondaryText;
        this.errorAccent = errorAccent;
    }

    public String mermaidTheme() {
        return mermaidTheme;
    }

    public String previewBackgroundHex() {
        return previewBackgroundHex;
    }

    public boolean isDark() {
        return dark;
    }

    public Color editorBackground() {
        return editorBackground;
    }

    public Color editorForeground() {
        return editorForeground;
    }

    public Color caretColor() {
        return caretColor;
    }

    public Color selectionBackground() {
        return selectionBackground;
    }

    public Color selectionForeground() {
        return selectionForeground;
    }

    public Color currentLineBackground() {
        return currentLineBackground;
    }

    public Color gutterBackground() {
        return gutterBackground;
    }

    public Color gutterForeground() {
        return gutterForeground;
    }

    public Color gutterBorder() {
        return gutterBorder;
    }

    public Color errorLineBackground() {
        return errorLineBackground;
    }

    public Color commentColor() {
        return commentColor;
    }

    public Color keywordColor() {
        return keywordColor;
    }

    public Color stringColor() {
        return stringColor;
    }

    public Color numberColor() {
        return numberColor;
    }

    public Color operatorColor() {
        return operatorColor;
    }

    public Color separatorColor() {
        return separatorColor;
    }

    public Color identifierColor() {
        return identifierColor;
    }

    public Color directiveColor() {
        return directiveColor;
    }

    public Color matchedBracketBackground() {
        return matchedBracketBackground;
    }

    public Color matchedBracketBorder() {
        return matchedBracketBorder;
    }

    /**
     * Colore per testi informativi attivi (header, hint, dettagli barra di stato):
     * distinto dal grigio dei controlli disabilitati e con contrasto WCAG AA.
     */
    public Color secondaryText() {
        return secondaryText;
    }

    /** Colore di accento per icone e indicatori d'errore. */
    public Color errorAccent() {
        return errorAccent;
    }

    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }
}
