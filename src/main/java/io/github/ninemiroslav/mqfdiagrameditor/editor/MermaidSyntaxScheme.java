package io.github.ninemiroslav.mqfdiagrameditor.editor;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import org.fife.ui.rsyntaxtextarea.Style;
import org.fife.ui.rsyntaxtextarea.SyntaxScheme;
import org.fife.ui.rsyntaxtextarea.TokenTypes;

import java.awt.Color;
import java.awt.Font;

/**
 * Schema di colorazione sintattica Mermaid condiviso tra l'editor e i riquadri
 * di esempio della guida.
 */
public final class MermaidSyntaxScheme {

    private MermaidSyntaxScheme() {
    }

    public static SyntaxScheme create(AppTheme theme, Font baseFont) {
        SyntaxScheme scheme = new SyntaxScheme(baseFont);

        set(scheme, TokenTypes.NULL, theme.editorForeground(), null);
        set(scheme, TokenTypes.IDENTIFIER, theme.identifierColor(), null);
        set(scheme, TokenTypes.WHITESPACE, theme.editorForeground(), null);
        set(scheme, TokenTypes.RESERVED_WORD, theme.keywordColor(), baseFont.deriveFont(Font.BOLD));
        set(scheme, TokenTypes.RESERVED_WORD_2, theme.keywordColor(), baseFont.deriveFont(Font.BOLD));
        set(scheme, TokenTypes.FUNCTION, theme.keywordColor(), null);
        set(scheme, TokenTypes.DATA_TYPE, theme.keywordColor(), null);
        set(scheme, TokenTypes.PREPROCESSOR, theme.directiveColor(), baseFont.deriveFont(Font.BOLD));
        set(scheme, TokenTypes.ANNOTATION, theme.directiveColor(), null);
        Font italic = baseFont.deriveFont(Font.ITALIC);
        set(scheme, TokenTypes.COMMENT_EOL, theme.commentColor(), italic);
        set(scheme, TokenTypes.COMMENT_MULTILINE, theme.commentColor(), italic);
        set(scheme, TokenTypes.COMMENT_DOCUMENTATION, theme.commentColor(), italic);
        set(scheme, TokenTypes.COMMENT_KEYWORD, theme.commentColor(), italic);
        set(scheme, TokenTypes.LITERAL_STRING_DOUBLE_QUOTE, theme.stringColor(), null);
        set(scheme, TokenTypes.LITERAL_CHAR, theme.stringColor(), null);
        set(scheme, TokenTypes.LITERAL_BACKQUOTE, theme.stringColor(), null);
        set(scheme, TokenTypes.LITERAL_NUMBER_DECIMAL_INT, theme.numberColor(), null);
        set(scheme, TokenTypes.LITERAL_NUMBER_FLOAT, theme.numberColor(), null);
        set(scheme, TokenTypes.LITERAL_NUMBER_HEXADECIMAL, theme.numberColor(), null);
        set(scheme, TokenTypes.OPERATOR, theme.operatorColor(), null);
        set(scheme, TokenTypes.SEPARATOR, theme.separatorColor(), null);
        set(scheme, TokenTypes.VARIABLE, theme.identifierColor(), null);
        return scheme;
    }

    private static void set(SyntaxScheme scheme, int tokenType, Color foreground, Font font) {
        scheme.setStyle(tokenType, new Style(foreground, null, font));
    }
}
