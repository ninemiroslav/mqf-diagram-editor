package io.github.ninemiroslav.mqfdiagrameditor.ui;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Pannello di anteprima: intestazione con controlli zoom e area centrale
 * che alterna WebView, stato di caricamento, messaggio vuoto ed errore.
 */
public final class PreviewPanel extends JPanel {

    public enum ZoomAction {
        ZOOM_IN, ZOOM_OUT, FIT, ACTUAL_SIZE
    }

    private static final String CARD_LOADING = "loading";
    private static final String CARD_WEB = "web";
    private static final String CARD_INFO = "info";

    private final JPanel header;
    private final JLabel headerTitle;
    private final JButton zoomOutButton;
    private final JButton zoomInButton;
    private final JToggleButton fitButton;
    private final JButton actualButton;
    private final JLabel zoomLabel;

    private final CardLayout cardLayout;
    private final JPanel cards;
    private final JPanel webHost;
    private final JPanel loadingCard;
    private final JLabel loadingLabel;
    private final JProgressBar loadingBar;
    private final InfoCard infoCard;

    private enum InfoState { NONE, EMPTY, ERROR }

    private AppTheme theme = AppTheme.LIGHT;
    private Consumer<ZoomAction> zoomHandler = action -> { };
    private boolean zoomControlsEnabled;
    private boolean lastFitMode = true;
    private InfoState infoState = InfoState.NONE;
    private String lastErrorMessage;

    public PreviewPanel() {
        super(new BorderLayout());

        header = new JPanel(new BorderLayout());
        headerTitle = new JLabel(I18n.t("preview.header"));
        header.add(headerTitle, BorderLayout.WEST);

        zoomOutButton = zoomButton("\u2212", I18n.t("preview.zoomOut"), I18n.t("preview.zoomOut.tip"),
                ZoomAction.ZOOM_OUT);
        zoomInButton = zoomButton("+", I18n.t("preview.zoomIn"), I18n.t("preview.zoomIn.tip"),
                ZoomAction.ZOOM_IN);
        fitButton = zoomToggle(I18n.t("preview.fit"), I18n.t("preview.fit.accessible"),
                I18n.t("preview.fit.tip"), ZoomAction.FIT);
        actualButton = zoomButton(I18n.t("preview.actual"), I18n.t("preview.actual.accessible"),
                I18n.t("preview.actual.tip"), ZoomAction.ACTUAL_SIZE);

        zoomLabel = new JLabel("100%", SwingConstants.CENTER);
        zoomLabel.setHorizontalAlignment(SwingConstants.CENTER);
        zoomLabel.setToolTipText(I18n.t("preview.zoom.fitTip"));

        JPanel zoomBar = new JPanel();
        zoomBar.setOpaque(false);
        zoomBar.setLayout(new BoxLayout(zoomBar, BoxLayout.X_AXIS));
        zoomBar.add(zoomOutButton);
        zoomBar.add(Box.createHorizontalStrut(UiFonts.scaled(2)));
        zoomBar.add(zoomLabel);
        zoomBar.add(Box.createHorizontalStrut(UiFonts.scaled(2)));
        zoomBar.add(zoomInButton);
        zoomBar.add(Box.createHorizontalStrut(UiFonts.scaled(8)));
        zoomBar.add(fitButton);
        zoomBar.add(Box.createHorizontalStrut(UiFonts.scaled(2)));
        zoomBar.add(actualButton);
        header.add(zoomBar, BorderLayout.EAST);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        // Card di caricamento iniziale.
        loadingCard = new JPanel(new GridBagLayout());
        JPanel loadingBox = new JPanel();
        loadingBox.setOpaque(false);
        loadingBox.setLayout(new BoxLayout(loadingBox, BoxLayout.Y_AXIS));
        loadingLabel = new JLabel(I18n.t("preview.loading"), SwingConstants.CENTER);
        loadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loadingBar = new JProgressBar();
        loadingBar.setIndeterminate(true);
        loadingBar.setBorderPainted(false);
        loadingBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        loadingBox.add(loadingLabel);
        loadingBox.add(Box.createVerticalStrut(UiFonts.scaled(14)));
        loadingBox.add(loadingBar);
        loadingCard.add(loadingBox, new GridBagConstraints());

        // Card che ospita il JFXPanel.
        webHost = new JPanel(new BorderLayout());
        webHost.setOpaque(true);

        // Card informativa responsive (vuoto / errore).
        infoCard = new InfoCard();

        cards.add(loadingCard, CARD_LOADING);
        cards.add(webHost, CARD_WEB);
        cards.add(infoCard, CARD_INFO);

        add(header, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        setMinimumSize(new Dimension(UiFonts.scaled(400), UiFonts.scaled(260)));

        cardLayout.show(cards, CARD_LOADING);
        setZoomControlsEnabled(false);
        applyTheme(theme);
    }

    public void setZoomHandler(Consumer<ZoomAction> handler) {
        this.zoomHandler = handler != null ? handler : action -> { };
    }

    /**
     * Installa il componente JavaFX (JFXPanel) nella card dell'anteprima.
     */
    public void setWebComponent(JComponent component) {
        webHost.removeAll();
        if (component != null) {
            webHost.add(component, BorderLayout.CENTER);
        }
        webHost.revalidate();
        webHost.repaint();
    }

    public void showLoading() {
        infoState = InfoState.NONE;
        cardLayout.show(cards, CARD_LOADING);
        setZoomControlsEnabled(false);
    }

    public void showDiagram() {
        infoState = InfoState.NONE;
        cardLayout.show(cards, CARD_WEB);
        setZoomControlsEnabled(true);
    }

    public void showEmpty() {
        infoState = InfoState.EMPTY;
        lastErrorMessage = null;
        infoCard.showEmpty(theme);
        cardLayout.show(cards, CARD_INFO);
        setZoomControlsEnabled(false);
    }

    public void showError(String message) {
        infoState = InfoState.ERROR;
        lastErrorMessage = message;
        infoCard.showError(theme, message);
        cardLayout.show(cards, CARD_INFO);
        setZoomControlsEnabled(false);
    }

    public void setZoom(int percent, boolean fitMode) {
        lastFitMode = fitMode;
        zoomLabel.setText(percent + "%");
        zoomLabel.setToolTipText(fitMode ? I18n.t("preview.zoom.fitTip") : I18n.t("preview.zoom.customTip"));
        if (fitButton.isSelected() != fitMode) {
            fitButton.setSelected(fitMode);
        }
    }

    /**
     * Riapplica i testi localizzati mantenendo lo stato corrente dell'anteprima
     * (diagramma, caricamento, vuoto o errore).
     */
    public void applyLanguage() {
        applyTheme(theme);
        if (infoState == InfoState.EMPTY) {
            infoCard.showEmpty(theme);
        } else if (infoState == InfoState.ERROR) {
            infoCard.showError(theme, lastErrorMessage);
        }
        revalidate();
        repaint();
    }

    public void applyTheme(AppTheme newTheme) {
        this.theme = newTheme;
        Color panelBg = UIManager.getColor("Panel.background");
        Color borderColor = UIManager.getColor("Component.borderColor");
        Color accent = UIManager.getColor("Component.accentColor");

        header.setBackground(panelBg);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0,
                        borderColor != null ? borderColor : newTheme.gutterBorder()),
                BorderFactory.createEmptyBorder(0, UiFonts.scaled(12), 0, UiFonts.scaled(8))));
        headerTitle.setForeground(newTheme.secondaryText());

        loadingCard.setBackground(panelBg);
        loadingLabel.setForeground(newTheme.secondaryText());
        loadingBar.setForeground(accent != null ? accent : newTheme.keywordColor());
        webHost.setBackground(Color.decode(newTheme.previewBackgroundHex()));
        infoCard.applyTheme(newTheme);
        updateTexts();
        applyFontsAndMetrics();
        updateZoomLabelColor();
        revalidate();
        repaint();
    }

    private void updateTexts() {
        headerTitle.setText(I18n.t("preview.header"));
        headerTitle.setToolTipText(I18n.t("preview.header.tooltip"));
        configureAccessible(zoomOutButton, I18n.t("preview.zoomOut"), I18n.t("preview.zoomOut.tip"));
        configureAccessible(zoomInButton, I18n.t("preview.zoomIn"), I18n.t("preview.zoomIn.tip"));
        configureAccessible(fitButton, I18n.t("preview.fit.accessible"), I18n.t("preview.fit.tip"));
        fitButton.setText(I18n.t("preview.fit"));
        configureAccessible(actualButton, I18n.t("preview.actual.accessible"), I18n.t("preview.actual.tip"));
        actualButton.setText(I18n.t("preview.actual"));
        zoomLabel.setToolTipText(lastFitMode ? I18n.t("preview.zoom.fitTip") : I18n.t("preview.zoom.customTip"));
        loadingLabel.setText(I18n.t("preview.loading"));
    }

    private static void configureAccessible(AbstractButton button, String accessibleName, String tooltip) {
        button.getAccessibleContext().setAccessibleName(accessibleName);
        button.setToolTipText(tooltip);
    }

    private void applyFontsAndMetrics() {
        headerTitle.setFont(UiFonts.uiFont(-2f, Font.BOLD));
        header.setPreferredSize(new Dimension(UiFonts.scaled(100), UiFonts.scaled(36)));

        zoomLabel.setFont(UiFonts.uiFont(-1f));
        Dimension labelSize = new Dimension(UiFonts.scaled(52), UiFonts.scaled(26));
        zoomLabel.setPreferredSize(labelSize);
        zoomLabel.setMaximumSize(labelSize);

        styleSymbolButton(zoomOutButton);
        styleSymbolButton(zoomInButton);

        Font controlFont = UiFonts.uiFont(-1f);
        styleTextButton(fitButton, controlFont);
        styleTextButton(actualButton, controlFont);

        loadingBar.setPreferredSize(new Dimension(UiFonts.scaled(180), UiFonts.scaled(4)));
        loadingBar.setMaximumSize(new Dimension(UiFonts.scaled(180), UiFonts.scaled(4)));
    }

    private void styleSymbolButton(JButton button) {
        int width = UiFonts.scaled(28);
        int height = UiFonts.scaled(26);
        button.setFont(UiFonts.uiFont(3f, Font.BOLD));
        button.setMargin(new Insets(0, 0, UiFonts.scaled(2), 0));
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width, height));
    }

    private void styleTextButton(AbstractButton button, Font font) {
        int height = UiFonts.scaled(26);
        int horizontalMargin = UiFonts.scaled(8);
        button.setPreferredSize(null);
        button.setMaximumSize(null);
        button.setFont(font);
        button.setMargin(new Insets(UiFonts.scaled(2), horizontalMargin, UiFonts.scaled(2), horizontalMargin));
        int naturalWidth = button.getPreferredSize().width;
        int width = Math.max(UiFonts.scaled(38), naturalWidth);
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width + UiFonts.scaled(8), height));
    }

    private void setZoomControlsEnabled(boolean enabled) {
        this.zoomControlsEnabled = enabled;
        zoomOutButton.setEnabled(enabled);
        zoomInButton.setEnabled(enabled);
        fitButton.setEnabled(enabled);
        actualButton.setEnabled(enabled);
        updateZoomLabelColor();
    }

    private void updateZoomLabelColor() {
        Color color = zoomControlsEnabled
                ? UIManager.getColor("Label.foreground")
                : UIManager.getColor("Label.disabledForeground");
        if (color != null) {
            zoomLabel.setForeground(color);
        }
    }

    private JButton zoomButton(String text, String accessibleName, String tooltip, ZoomAction action) {
        JButton button = new JButton(text);
        prepareZoomControl(button, accessibleName, tooltip);
        button.addActionListener(e -> zoomHandler.accept(action));
        return button;
    }

    private JToggleButton zoomToggle(String text, String accessibleName, String tooltip, ZoomAction action) {
        JToggleButton button = new JToggleButton(text);
        prepareZoomControl(button, accessibleName, tooltip);
        button.addActionListener(e -> zoomHandler.accept(action));
        return button;
    }

    private static void prepareZoomControl(AbstractButton button, String accessibleName, String tooltip) {
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.setFocusable(false);
        button.setToolTipText(tooltip);
        button.getAccessibleContext().setAccessibleName(accessibleName);
    }

    /**
     * Card centrale responsive con icona, titolo, dettaglio scorrevole e suggerimento.
     * La larghezza del contenuto segue quella del pannello (con un massimo leggibile),
     * così il testo e il riquadro dell'errore non vengono mai tagliati.
     */
    private final class InfoCard extends JPanel {
        private static final int MARGIN = 24;
        private static final int MAX_CONTENT_WIDTH = 560;
        private static final int FALLBACK_CONTENT_WIDTH = 520;
        private static final int MIN_CONTENT_WIDTH = 220;
        private static final int MAX_DETAIL_HEIGHT = 240;

        private final JLabel iconLabel = new JLabel();
        private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        private final JTextArea detailArea = new JTextArea();
        private final JScrollPane detailScroll = new JScrollPane(detailArea);
        private final WrappedHint hintView = new WrappedHint();
        private final JPanel box = new JPanel();

        private String hintText = "";
        private int lastLayoutWidth = -1;

        InfoCard() {
            super(new GridBagLayout());
            box.setOpaque(false);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

            iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

            detailArea.setEditable(false);
            detailArea.setLineWrap(true);
            detailArea.setWrapStyleWord(false);
            detailArea.setFocusable(true);
            detailArea.setBorder(BorderFactory.createEmptyBorder(
                    UiFonts.scaled(10), UiFonts.scaled(12), UiFonts.scaled(10), UiFonts.scaled(12)));

            detailScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            detailScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            detailScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
            detailScroll.setVisible(false);

            hintView.setAlignmentX(Component.CENTER_ALIGNMENT);

            box.add(iconLabel);
            box.add(Box.createVerticalStrut(UiFonts.scaled(14)));
            box.add(titleLabel);
            box.add(Box.createVerticalStrut(UiFonts.scaled(10)));
            box.add(detailScroll);
            box.add(Box.createVerticalStrut(UiFonts.scaled(10)));
            box.add(hintView);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(UiFonts.scaled(MARGIN), UiFonts.scaled(MARGIN),
                    UiFonts.scaled(MARGIN), UiFonts.scaled(MARGIN));
            add(box, gbc);

            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    if (currentContentWidth() != lastLayoutWidth) {
                        refreshContentLayout();
                    }
                }
            });
        }

        void showEmpty(AppTheme appTheme) {
            iconLabel.setIcon(Icons.of("diagram", UiFonts.scaled(46), new Color(0x6C5CE7)));
            titleLabel.setText(I18n.t("preview.empty.title"));
            detailScroll.setVisible(false);
            hintText = I18n.t("preview.empty.hint");
            applyTheme(appTheme);
        }

        void showError(AppTheme appTheme, String message) {
            iconLabel.setIcon(Icons.of("alert", UiFonts.scaled(42), appTheme.errorAccent()));
            titleLabel.setText(I18n.t("preview.error.title"));
            String detail = message == null ? "" : message.trim();
            detailArea.setText(detail);
            detailArea.setCaretPosition(0);
            detailScroll.setVisible(!detail.isEmpty());
            hintText = I18n.t("preview.error.hint");
            applyTheme(appTheme);
        }

        private int currentContentWidth() {
            int panelWidth = getWidth();
            if (panelWidth <= 0) {
                return UiFonts.scaled(FALLBACK_CONTENT_WIDTH);
            }
            int available = panelWidth - 2 * UiFonts.scaled(MARGIN);
            return Math.max(UiFonts.scaled(MIN_CONTENT_WIDTH),
                    Math.min(UiFonts.scaled(MAX_CONTENT_WIDTH), available));
        }

        private void refreshContentLayout() {
            int width = currentContentWidth();
            lastLayoutWidth = width;
            hintView.setWrapWidth(width);
            if (detailScroll.isVisible()) {
                updateDetailMetrics(width);
            }
            box.revalidate();
            revalidate();
            repaint();
        }

        private void updateDetailMetrics(int width) {
            FontMetrics fm = detailArea.getFontMetrics(detailArea.getFont());
            int innerWidth = Math.max(UiFonts.scaled(80),
                    width - UiFonts.scaled(24) - UiFonts.scaled(18));
            int rows = countWrappedRows(detailArea.getText(), fm, innerWidth);
            int wantedHeight = rows * fm.getHeight() + UiFonts.scaled(22);
            int height = Math.max(UiFonts.scaled(50),
                    Math.min(UiFonts.scaled(MAX_DETAIL_HEIGHT), wantedHeight));
            Dimension size = new Dimension(width, height);
            detailScroll.setPreferredSize(size);
            detailScroll.setMaximumSize(size);
            detailScroll.setMinimumSize(new Dimension(
                    Math.min(width, UiFonts.scaled(180)), Math.min(height, UiFonts.scaled(56))));
        }

        private int countWrappedRows(String text, FontMetrics fm, int pixelWidth) {
            if (text == null || text.isEmpty()) {
                return 1;
            }
            int rows = 0;
            for (String line : text.split("\n", -1)) {
                if (line.isEmpty()) {
                    rows++;
                } else {
                    rows += Math.max(1, (fm.stringWidth(line) + pixelWidth - 1) / pixelWidth);
                }
            }
            return Math.max(1, rows);
        }

        void applyTheme(AppTheme appTheme) {
            Color panelBg = UIManager.getColor("Panel.background");
            Color fg = UIManager.getColor("Label.foreground");

            setBackground(panelBg);
            box.setOpaque(false);

            titleLabel.setFont(UiFonts.uiFont(4f, Font.BOLD));
            titleLabel.setForeground(fg);

            detailArea.setFont(UiFonts.monospace(-0.5f));
            detailArea.setOpaque(true);
            detailArea.setBackground(appTheme.editorBackground());
            detailArea.setForeground(appTheme.editorForeground());
            detailArea.setCaretColor(appTheme.caretColor());
            detailArea.setSelectionColor(appTheme.selectionBackground());
            detailArea.setSelectedTextColor(appTheme.selectionForeground());
            detailScroll.getViewport().setBackground(appTheme.editorBackground());
            detailScroll.setBackground(appTheme.editorBackground());
            detailScroll.setBorder(BorderFactory.createLineBorder(appTheme.gutterBorder()));

            hintView.setFont(UiFonts.uiFont(0f));
            hintView.setForeground(appTheme.secondaryText());
            hintView.setText(hintText);

            refreshContentLayout();
        }
    }

    /**
     * Testo di suggerimento centrato con wrapping manuale basato su FontMetrics.
     * A differenza dell'HTML di JLabel, rispetta sempre la larghezza disponibile
     * e non viene mai tagliato ai bordi.
     */
    private static final class WrappedHint extends JComponent {
        private String text = "";
        private List<String> lines = List.of();
        private int wrapWidth;

        WrappedHint() {
            setOpaque(false);
        }

        void setText(String value) {
            text = value == null ? "" : value;
            javax.accessibility.AccessibleContext context = getAccessibleContext();
            if (context != null) {
                context.setAccessibleName(text);
            }
            rewrap();
        }

        @Override
        public void setFont(Font font) {
            super.setFont(font);
            rewrap();
        }

        void setWrapWidth(int width) {
            if (width != wrapWidth) {
                wrapWidth = width;
                rewrap();
            }
        }

        private void rewrap() {
            if (wrapWidth <= 0) {
                lines = List.of();
                setPreferredSize(new Dimension(0, 0));
                return;
            }
            Font font = getFont();
            if (font == null) {
                font = UiFonts.uiFont(0f);
            }
            FontMetrics fm = getFontMetrics(font);
            List<String> wrapped = new ArrayList<>();
            if (text.isEmpty()) {
                wrapped.add("");
            } else {
                StringBuilder line = new StringBuilder();
                for (String word : text.trim().split("\\s+")) {
                    if (line.length() == 0) {
                        line.append(word);
                    } else if (fm.stringWidth(line + " " + word) <= wrapWidth) {
                        line.append(' ').append(word);
                    } else {
                        wrapped.add(line.toString());
                        line = new StringBuilder(word);
                    }
                }
                if (line.length() > 0) {
                    wrapped.add(line.toString());
                }
            }
            lines = wrapped;
            int lineHeight = fm.getHeight();
            Dimension size = new Dimension(wrapWidth, Math.max(lineHeight, lines.size() * lineHeight));
            setPreferredSize(size);
            setMaximumSize(new Dimension(wrapWidth, Integer.MAX_VALUE));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Font font = getFont();
            if (font == null || lines.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(font);
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int y = fm.getAscent();
                int width = getWidth();
                for (String line : lines) {
                    int x = Math.max(0, (width - fm.stringWidth(line)) / 2);
                    g2.drawString(line, x, y);
                    y += fm.getHeight();
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
