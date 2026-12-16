package io.github.ninemiroslav.mqfdiagrameditor.ui;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;

import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Barra di stato inferiore: messaggi operativi, posizione cursore e codifica.
 */
public final class StatusBar extends JPanel {

    private final JLabel messageLabel = new JLabel(I18n.t("status.ready"));
    private final JLabel positionLabel = new JLabel(I18n.t("status.position", 1, 1));
    private final JLabel encodingLabel = new JLabel("UTF-8");
    private final JLabel engineLabel = new JLabel("Mermaid 11.12");
    private final JSeparator sep1 = separator();
    private final JSeparator sep2 = separator();

    private int lastLine = 1;
    private int lastColumn = 1;

    public StatusBar() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

        applyLabelInsets();

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(positionLabel);
        right.add(sep1);
        right.add(encodingLabel);
        right.add(sep2);
        right.add(engineLabel);
        right.add(Box.createHorizontalStrut(4));

        add(messageLabel, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    public void setMessage(String message) {
        setMessage(message, null);
    }

    public void setMessage(String message, String tooltip) {
        messageLabel.setText(message == null ? "" : message);
        messageLabel.setToolTipText(tooltip);
    }

    /**
     * @param line    riga 1-based
     * @param column  colonna 1-based
     */
    public void setPosition(int line, int column) {
        lastLine = line;
        lastColumn = column;
        positionLabel.setText(I18n.t("status.position", line, column));
    }

    /**
     * Riapplica le etichette localizzate mantenendo la posizione corrente.
     */
    public void retranslate() {
        positionLabel.setText(I18n.t("status.position", lastLine, lastColumn));
    }

    public void applyTheme(AppTheme theme) {
        Color panelBg = UIManager.getColor("Panel.background");
        Color fg = UIManager.getColor("Label.foreground");
        Color secondary = theme.secondaryText();
        Color border = UIManager.getColor("Component.borderColor");
        Color sepColor = border != null ? border : theme.gutterBorder();

        setBackground(panelBg);
        messageLabel.setForeground(fg);
        positionLabel.setForeground(secondary);
        encodingLabel.setForeground(secondary);
        engineLabel.setForeground(secondary);
        sep1.setForeground(sepColor);
        sep2.setForeground(sepColor);
        Dimension sepSize = new Dimension(1, UiFonts.scaled(14));
        sep1.setPreferredSize(sepSize);
        sep1.setMaximumSize(sepSize);
        sep1.setMinimumSize(sepSize);
        sep2.setPreferredSize(sepSize);
        sep2.setMaximumSize(sepSize);
        sep2.setMinimumSize(sepSize);
        applyLabelInsets();
        int pad = UiFonts.scaled(4);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, sepColor),
                BorderFactory.createEmptyBorder(0, pad, 0, pad)));
        repaint();
    }

    private void applyLabelInsets() {
        Border padding = BorderFactory.createEmptyBorder(
                UiFonts.scaled(5), UiFonts.scaled(8), UiFonts.scaled(5), UiFonts.scaled(8));
        messageLabel.setBorder(padding);
        positionLabel.setBorder(padding);
        encodingLabel.setBorder(padding);
        engineLabel.setBorder(padding);
    }

    private static JSeparator separator() {
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        Dimension size = new Dimension(1, 14);
        separator.setPreferredSize(size);
        separator.setMaximumSize(size);
        separator.setMinimumSize(size);
        return separator;
    }
}
