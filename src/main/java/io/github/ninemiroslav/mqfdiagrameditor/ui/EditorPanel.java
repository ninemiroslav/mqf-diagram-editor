package io.github.ninemiroslav.mqfdiagrameditor.ui;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import io.github.ninemiroslav.mqfdiagrameditor.editor.MermaidTokenMaker;
import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.Style;
import org.fife.ui.rsyntaxtextarea.SyntaxScheme;
import org.fife.ui.rsyntaxtextarea.TokenTypes;
import org.fife.ui.rtextarea.Gutter;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.text.BadLocationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Rectangle2D;

/**
 * Pannello dell'editor: intestazione, area di testo con numeri di riga,
 * evidenziazione sintattica Mermaid e marcatura della riga d'errore.
 */
public final class EditorPanel extends JPanel {

    private final MermaidTextArea editor;
    private final RTextScrollPane scrollPane;
    private final JPanel header;
    private final JLabel headerTitle;
    private Font codeFont;

    private AppTheme theme = AppTheme.LIGHT;
    private int errorLine = -1;
    private boolean markersShown;

    public EditorPanel() {
        super(new BorderLayout());
        this.codeFont = UiFonts.monospace(1f);

        RSyntaxDocument document = new RSyntaxDocument("text/plain");
        document.setSyntaxStyle(new MermaidTokenMaker());

        editor = new MermaidTextArea(document);
        // Con columns=0 la larghezza preferita segue il testo: la scrollbar orizzontale
        // compare solo quando una riga supera davvero lo spazio disponibile.
        editor.setColumns(0);
        editor.setFont(codeFont);
        editor.setAntiAliasingEnabled(true);
        editor.setTabsEmulated(true);
        editor.setTabSize(4);
        editor.setAutoIndentEnabled(true);
        editor.setCodeFoldingEnabled(false);
        editor.setCloseCurlyBraces(false);
        editor.setBracketMatchingEnabled(true);
        editor.setAnimateBracketMatching(false);
        editor.setPaintMatchedBracketPair(true);
        editor.setMarkOccurrences(false);
        editor.setHighlightCurrentLine(true);
        editor.setFadeCurrentLineHighlight(false);
        editor.setLineWrap(false);
        editor.setClearWhitespaceLinesEnabled(false);
        editor.setUseSelectedTextColor(false);

        scrollPane = new RTextScrollPane(editor, true);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setFoldIndicatorEnabled(false);
        scrollPane.setLineNumbersEnabled(true);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getGutter().setLineNumberFont(UiFonts.monospace(-0.5f));
        scrollPane.getGutter().setSpacingBetweenLineNumbersAndFoldIndicator(UiFonts.scaled(8));

        header = new JPanel(new BorderLayout());
        headerTitle = new JLabel(I18n.t("editor.header"));
        header.add(headerTitle, BorderLayout.WEST);
        header.setPreferredSize(new Dimension(100, UiFonts.scaled(36)));

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setMinimumSize(new Dimension(UiFonts.scaled(280), UiFonts.scaled(260)));
    }

    public RSyntaxTextArea getEditor() {
        return editor;
    }

    public String getText() {
        return editor.getText();
    }

    public void setText(String text) {
        editor.setText(text == null ? "" : text);
        editor.setCaretPosition(0);
        editor.discardAllEdits();
        clearErrorMarkers();
    }

    /**
     * Evidenzia una riga (indice 0-based) con sfondo quando non è la riga corrente
     * e con barra laterale + sottolineatura sempre visibili.
     */
    public void setErrorLine(int zeroBasedLine) {
        errorLine = zeroBasedLine;
        refreshErrorMarkers();
    }

    public void clearErrorMarkers() {
        errorLine = -1;
        refreshErrorMarkers();
    }

    private void refreshErrorMarkers() {
        if (errorLine < 0 && !markersShown) {
            return; // Caso più frequente: nessun marcatore da aggiornare a ogni tasto premuto.
        }
        editor.removeAllLineHighlights();
        markersShown = false;
        if (errorLine < 0 || errorLine >= editor.getLineCount()) {
            editor.clearErrorOverlay();
            return;
        }
        // Sfondo rosso quando la riga non è quella corrente.
        try {
            editor.addLineHighlight(errorLine, theme.errorLineBackground());
        } catch (BadLocationException ignored) {
            // La riga potrebbe non esistere più se il documento è cambiato nel frattempo.
        }
        // Barra laterale e sottolineatura disegnate sopra il testo dall'editor:
        // restano visibili anche quando la riga d'errore è la riga corrente.
        editor.setErrorOverlay(errorLine, theme.errorAccent());
        markersShown = true;
    }

    public void applyTheme(AppTheme newTheme) {
        this.theme = newTheme;
        codeFont = UiFonts.monospace(1f);

        editor.setFont(codeFont);
        editor.setBackground(newTheme.editorBackground());
        editor.setForeground(newTheme.editorForeground());
        editor.setCaretColor(newTheme.caretColor());
        editor.setSelectionColor(newTheme.selectionBackground());
        editor.setSelectedTextColor(newTheme.selectionForeground());
        editor.setCurrentLineHighlightColor(newTheme.currentLineBackground());
        editor.setMatchedBracketBGColor(newTheme.matchedBracketBackground());
        editor.setMatchedBracketBorderColor(newTheme.matchedBracketBorder());
        editor.setSyntaxScheme(buildSyntaxScheme(newTheme, codeFont));

        Gutter gutter = scrollPane.getGutter();
        gutter.setBackground(newTheme.gutterBackground());
        gutter.setLineNumberColor(newTheme.gutterForeground());
        gutter.setCurrentLineNumberColor(newTheme.editorForeground());
        gutter.setBorderColor(newTheme.gutterBorder());
        gutter.setLineNumberFont(UiFonts.monospace(-0.5f));
        scrollPane.getViewport().setBackground(newTheme.editorBackground());
        scrollPane.setBackground(newTheme.gutterBackground());

        Color borderColor = UIManager.getColor("Component.borderColor");
        header.setPreferredSize(new Dimension(100, UiFonts.scaled(36)));
        header.setBackground(UIManager.getColor("Panel.background"));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0,
                        borderColor != null ? borderColor : newTheme.gutterBorder()),
                BorderFactory.createEmptyBorder(0, UiFonts.scaled(12), 0, UiFonts.scaled(12))));
        headerTitle.setText(I18n.t("editor.header"));
        headerTitle.setFont(UiFonts.uiFont(-2f, Font.BOLD));
        headerTitle.setForeground(newTheme.secondaryText());

        refreshErrorMarkers();
        revalidate();
        repaint();
    }

    private static SyntaxScheme buildSyntaxScheme(AppTheme theme, Font baseFont) {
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

    /**
     * RSyntaxTextArea con un overlay d'errore disegnato dopo il testo: barra
     * laterale e sottolineatura non possono essere coperte dall'evidenziazione
     * della riga corrente.
     */
    private static final class MermaidTextArea extends RSyntaxTextArea {
        private int overlayErrorLine = -1;
        private Color overlayColor;

        private MermaidTextArea(RSyntaxDocument document) {
            super(document, null, 20, 80);
        }

        void setErrorOverlay(int line, Color color) {
            overlayErrorLine = line;
            overlayColor = color;
            repaint();
        }

        void clearErrorOverlay() {
            if (overlayErrorLine != -1) {
                overlayErrorLine = -1;
                overlayColor = null;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (overlayErrorLine < 0 || overlayColor == null || overlayErrorLine >= getLineCount()) {
                return;
            }
            try {
                Rectangle2D lineBounds = modelToView2D(getLineStartOffset(overlayErrorLine));
                if (lineBounds == null || lineBounds.getHeight() <= 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    Insets insets = getInsets();
                    int x1 = Math.max(0, insets.left - 1);
                    int x2 = Math.max(x1, getWidth() - insets.right);
                    int yTop = (int) Math.round(lineBounds.getY());
                    int height = Math.max(1, (int) Math.round(lineBounds.getHeight()));
                    int thickness = Math.max(2, Math.round(2f * UiFonts.uiScale()));
                    int barWidth = Math.max(3, Math.round(3f * UiFonts.uiScale()));

                    g2.setColor(overlayColor);
                    // Barra verticale al bordo sinistro della riga.
                    g2.fillRect(x1, yTop, barWidth, height);
                    // Sottolineatura lungo tutta la larghezza dell'editor.
                    g2.fillRect(x1, yTop + height - thickness - 1, x2 - x1, thickness);
                } finally {
                    g2.dispose();
                }
            } catch (BadLocationException ignored) {
                // Riga non più valida: nessun overlay da disegnare.
            }
        }
    }
}
