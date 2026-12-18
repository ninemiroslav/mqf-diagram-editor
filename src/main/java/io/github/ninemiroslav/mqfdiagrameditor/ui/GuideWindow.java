package io.github.ninemiroslav.mqfdiagrameditor.ui;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.editor.MermaidSyntaxScheme;
import io.github.ninemiroslav.mqfdiagrameditor.editor.MermaidTokenMaker;
import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog;
import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog.Category;
import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog.Topic;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.Gutter;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.util.Enumeration;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Guida interattiva e ipertestuale al linguaggio Mermaid (finestra non modale).
 * Contiene ricerca, indice per categorie, testo con link incrociati, esempio
 * colorato e pulsanti per copiare o inserire il codice nell'editor.
 */
public final class GuideWindow extends JDialog {

    private static final Pattern HTML_TAGS = Pattern.compile("<[^>]+>");

    private final Predicate<String> insertHandler;

    private AppTheme theme;
    private final JTextField searchField = new JTextField();
    private final DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("root");
    private final DefaultTreeModel treeModel = new DefaultTreeModel(rootNode);
    private final JTree topicTree = new JTree(treeModel);

    private final JEditorPane contentPane = new JEditorPane();
    private final JScrollPane contentScroll;
    private final RSyntaxTextArea codeArea;
    private final RTextScrollPane codeScroll;
    private final JLabel codeTitleLabel = new JLabel();
    private final JButton copyButton = new JButton();
    private final JButton insertButton = new JButton();
    private final JSplitPane rightSplit;
    private final JSplitPane mainSplit;

    private Topic currentTopic;
    private boolean updatingTree;
    private Timer copyFeedbackTimer;

    public GuideWindow(MainFrame owner, AppTheme theme, Predicate<String> insertHandler) {
        super(owner, I18n.t("guide.window.title"), false);
        this.theme = theme;
        this.insertHandler = insertHandler;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        if (owner.getIconImage() != null) {
            setIconImage(owner.getIconImage());
        }

        // Barra di ricerca.
        searchField.putClientProperty("JTextField.placeholderText", I18n.t("guide.search.placeholder"));
        searchField.getAccessibleContext().setAccessibleName(I18n.t("guide.search.placeholder"));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTree();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTree();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTree();
            }
        });
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(BorderFactory.createEmptyBorder(
                UiFonts.scaled(10), UiFonts.scaled(10), UiFonts.scaled(8), UiFonts.scaled(10)));
        searchPanel.add(searchField, BorderLayout.CENTER);

        // Albero degli argomenti.
        topicTree.setRootVisible(false);
        topicTree.setShowsRootHandles(true);
        topicTree.setRowHeight(UiFonts.scaled(26));
        topicTree.setCellRenderer(new GuideTreeRenderer());
        topicTree.setBorder(BorderFactory.createEmptyBorder(
                UiFonts.scaled(4), UiFonts.scaled(4), UiFonts.scaled(4), UiFonts.scaled(4)));
        topicTree.addTreeSelectionListener(e -> {
            if (updatingTree) {
                return;
            }
            Object component = topicTree.getLastSelectedPathComponent();
            if (component instanceof DefaultMutableTreeNode node && node.getUserObject() instanceof Topic topic) {
                showTopic(topic);
            }
        });
        JScrollPane treeScroll = new JScrollPane(topicTree);
        treeScroll.setBorder(BorderFactory.createEmptyBorder());

        // Contenuto ipertestuale.
        contentPane.setEditable(false);
        contentPane.setContentType("text/html");
        contentPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        contentPane.addHyperlinkListener(this::handleHyperlink);
        contentScroll = new JScrollPane(contentPane);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // Esempio di codice colorato (sola lettura).
        RSyntaxDocument document = new RSyntaxDocument("text/plain");
        document.setSyntaxStyle(new MermaidTokenMaker());
        codeArea = new RSyntaxTextArea(document, "", 8, 40);
        codeArea.setEditable(false);
        codeArea.setHighlightCurrentLine(false);
        codeArea.setCodeFoldingEnabled(false);
        codeArea.setBracketMatchingEnabled(false);
        codeArea.setAntiAliasingEnabled(true);
        codeArea.setTabsEmulated(true);
        codeArea.setTabSize(4);
        codeArea.setLineWrap(false);

        codeScroll = new RTextScrollPane(codeArea, true);
        codeScroll.setBorder(BorderFactory.createEmptyBorder());
        codeScroll.setFoldIndicatorEnabled(false);
        codeScroll.setLineNumbersEnabled(true);
        codeScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        codeScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        codeTitleLabel.setFont(UiFonts.uiFont(-2f, Font.BOLD));
        codeTitleLabel.setForeground(theme.secondaryText());
        copyButton.setFocusable(false);
        insertButton.setFocusable(false);
        copyButton.addActionListener(e -> copyCurrentCode());
        insertButton.addActionListener(e -> insertCurrentCode());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(copyButton);
        buttonPanel.add(Box.createHorizontalStrut(UiFonts.scaled(6)));
        buttonPanel.add(insertButton);

        JPanel codeHeader = new JPanel(new BorderLayout());
        codeHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor()),
                BorderFactory.createEmptyBorder(UiFonts.scaled(5), UiFonts.scaled(10),
                        UiFonts.scaled(5), UiFonts.scaled(10))));
        codeHeader.add(codeTitleLabel, BorderLayout.WEST);
        codeHeader.add(buttonPanel, BorderLayout.EAST);

        JPanel codePanel = new JPanel(new BorderLayout());
        codePanel.add(codeHeader, BorderLayout.NORTH);
        codePanel.add(codeScroll, BorderLayout.CENTER);

        rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, contentScroll, codePanel);
        rightSplit.setResizeWeight(0.60);
        rightSplit.setDividerSize(UiFonts.scaled(6));
        rightSplit.setContinuousLayout(true);
        rightSplit.setBorder(null);
        rightSplit.setOneTouchExpandable(false);

        mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScroll, rightSplit);
        mainSplit.setResizeWeight(0.0);
        mainSplit.setDividerSize(UiFonts.scaled(6));
        mainSplit.setContinuousLayout(true);
        mainSplit.setBorder(null);
        mainSplit.setOneTouchExpandable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(searchPanel, BorderLayout.NORTH);
        root.add(mainSplit, BorderLayout.CENTER);
        setContentPane(root);

        setSize(UiFonts.scaled(960), UiFonts.scaled(660));
        setMinimumSize(new Dimension(UiFonts.scaled(720), UiFonts.scaled(480)));
        setLocationRelativeTo(owner);

        rebuildTreeModel("");
        applyThemeAndLanguage(theme);

        SwingUtilities.invokeLater(() -> {
            mainSplit.setDividerLocation(UiFonts.scaled(250));
            rightSplit.setDividerLocation(0.60);
            searchField.requestFocusInWindow();
        });
    }

    /**
     * Riapplica tema e lingua correnti mantenendo ricerca, argomento e codice.
     */
    public void applyThemeAndLanguage(AppTheme newTheme) {
        if (newTheme != null) {
            theme = newTheme;
        }
        setTitle(I18n.t("guide.window.title"));
        searchField.putClientProperty("JTextField.placeholderText", I18n.t("guide.search.placeholder"));
        searchField.getAccessibleContext().setAccessibleName(I18n.t("guide.search.placeholder"));
        codeTitleLabel.setText(I18n.t("guide.example"));
        copyButton.setText(I18n.t("guide.copy"));
        insertButton.setText(I18n.t("guide.insert"));
        codeTitleLabel.setForeground(theme.secondaryText());

        applyCodeTheme();
        contentPane.setBackground(panelBackground());
        contentPane.setForeground(labelForeground());
        topicTree.repaint();

        String query = searchField.getText() == null ? "" : searchField.getText();
        String wantedId = currentTopic != null ? currentTopic.id() : "overview";
        rebuildTreeModel(query);
        selectTopicById(wantedId);
        revalidate();
        repaint();
    }

    private void filterTree() {
        String query = searchField.getText() == null ? "" : searchField.getText();
        String wantedId = currentTopic != null ? currentTopic.id() : "overview";
        rebuildTreeModel(query);
        selectTopicById(wantedId);
    }

    private void rebuildTreeModel(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        updatingTree = true;
        try {
            rootNode.removeAllChildren();
            for (Category category : GuideCatalog.CATEGORIES) {
                DefaultMutableTreeNode categoryNode = new DefaultMutableTreeNode(category);
                for (Topic topic : GuideCatalog.inCategory(category)) {
                    if (query.isEmpty() || matches(topic, query)) {
                        categoryNode.add(new DefaultMutableTreeNode(topic));
                    }
                }
                if (categoryNode.getChildCount() > 0) {
                    rootNode.add(categoryNode);
                }
            }
            treeModel.reload();
            for (int i = 0; i < topicTree.getRowCount(); i++) {
                topicTree.expandRow(i);
            }
        } finally {
            updatingTree = false;
        }
    }

    private boolean matches(Topic topic, String query) {
        String text = I18n.t(topic.titleKey()) + "\n" + plainText(I18n.t(topic.bodyKey())) + "\n"
                + topic.id() + "\n" + topic.trigger() + "\n" + topic.code();
        return text.toLowerCase(Locale.ROOT).contains(query);
    }

    private static String plainText(String html) {
        return HTML_TAGS.matcher(html).replaceAll(" ").replace("&nbsp;", " ").replace("&gt;", ">")
                .replace("&lt;", "<").replace("&amp;", "&");
    }

    private void selectTopicById(String id) {
        updatingTree = true;
        try {
            DefaultMutableTreeNode node = id == null ? null : findTopicNode(id);
            if (node == null) {
                node = firstTopicNode();
            }
            if (node == null) {
                topicTree.clearSelection();
                showNoResults();
                return;
            }
            TreePath path = new TreePath(node.getPath());
            topicTree.setSelectionPath(path);
            topicTree.scrollPathToVisible(path);
            showTopic((Topic) node.getUserObject());
        } finally {
            updatingTree = false;
        }
    }

    private DefaultMutableTreeNode findTopicNode(String id) {
        Enumeration<?> categories = rootNode.children();
        while (categories.hasMoreElements()) {
            DefaultMutableTreeNode categoryNode = (DefaultMutableTreeNode) categories.nextElement();
            Enumeration<?> topics = categoryNode.children();
            while (topics.hasMoreElements()) {
                DefaultMutableTreeNode topicNode = (DefaultMutableTreeNode) topics.nextElement();
                if (topicNode.getUserObject() instanceof Topic topic && topic.id().equals(id)) {
                    return topicNode;
                }
            }
        }
        return null;
    }

    private DefaultMutableTreeNode firstTopicNode() {
        Enumeration<?> categories = rootNode.children();
        while (categories.hasMoreElements()) {
            DefaultMutableTreeNode categoryNode = (DefaultMutableTreeNode) categories.nextElement();
            if (categoryNode.getChildCount() > 0) {
                return (DefaultMutableTreeNode) categoryNode.getFirstChild();
            }
        }
        return null;
    }

    private void showNoResults() {
        currentTopic = null;
        codeArea.setText("");
        copyButton.setEnabled(false);
        insertButton.setEnabled(false);
        setContentHtml("<html><body><p>" + escapeHtml(I18n.t("guide.noResults")) + "</p></body></html>");
    }

    private void showTopic(Topic topic) {
        if (topic == null) {
            return;
        }
        currentTopic = topic;
        copyButton.setEnabled(true);
        insertButton.setEnabled(true);
        copyButton.setText(I18n.t("guide.copy"));
        setContentHtml(buildHtml(topic));
        codeArea.setText(topic.code());
        codeArea.setCaretPosition(0);
        SwingUtilities.invokeLater(() -> contentScroll.getVerticalScrollBar().setValue(0));
    }

    private void setContentHtml(String html) {
        HTMLEditorKit kit = new HTMLEditorKit();
        HTMLDocument document = (HTMLDocument) kit.createDefaultDocument();
        Color background = panelBackground();
        Color foreground = labelForeground();
        document.getStyleSheet().addRule("body { color: " + AppTheme.hex(foreground)
                + "; background-color: " + AppTheme.hex(background) + "; }");
        document.getStyleSheet().addRule("a { color: " + AppTheme.hex(theme.keywordColor())
                + "; text-decoration: none; }");
        contentPane.setEditorKit(kit);
        contentPane.setDocument(document);
        contentPane.setBackground(background);
        contentPane.setForeground(foreground);
        contentPane.setText(html);
        contentPane.setCaretPosition(0);
    }

    private String buildHtml(Topic topic) {
        Color foreground = labelForeground();
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: sans-serif; color: ").append(AppTheme.hex(foreground))
                .append("; background-color: ").append(AppTheme.hex(panelBackground())).append(";'>");
        html.append("<h1>").append(escapeHtml(I18n.t(topic.titleKey()))).append("</h1>");
        html.append(I18n.t(topic.bodyKey()));
        if (!topic.related().isEmpty()) {
            html.append("<p><b>").append(escapeHtml(I18n.t("guide.related"))).append("</b> ");
            boolean first = true;
            for (String relatedId : topic.related()) {
                if (!first) {
                    html.append(" &middot; ");
                }
                first = false;
                String title = GuideCatalog.find(relatedId).map(t -> I18n.t(t.titleKey())).orElse(relatedId);
                html.append("<a href=\"topic:").append(escapeHtml(relatedId)).append("\">")
                        .append(escapeHtml(title)).append("</a>");
            }
            html.append("</p>");
        }
        html.append("<p><a href=\"").append(escapeHtml(topic.docsUrl())).append("\">")
                .append(escapeHtml(I18n.t("guide.docsLink"))).append("</a></p>");
        html.append("</body></html>");
        return html.toString();
    }

    private void handleHyperlink(HyperlinkEvent event) {
        if (event.getEventType() != HyperlinkEvent.EventType.ACTIVATED) {
            return;
        }
        String description = event.getDescription();
        if (description == null) {
            return;
        }
        if (description.startsWith("topic:")) {
            selectTopicById(description.substring("topic:".length()));
        } else if (description.startsWith("http://") || description.startsWith("https://")) {
            openExternal(description);
        }
    }

    private void openExternal(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                throw new UnsupportedOperationException("Desktop browse not supported");
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    I18n.t("guide.openError", url), I18n.t("guide.window.title"),
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void copyCurrentCode() {
        if (currentTopic == null) {
            return;
        }
        if (copyFeedbackTimer != null) {
            copyFeedbackTimer.stop();
        }
        boolean copied = true;
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(currentTopic.code()), null);
        } catch (RuntimeException ex) {
            copied = false;
        }
        copyButton.setText(I18n.t(copied ? "guide.copied" : "guide.copyFailed"));
        copyFeedbackTimer = new Timer(1500, e -> copyButton.setText(I18n.t("guide.copy")));
        copyFeedbackTimer.setRepeats(false);
        copyFeedbackTimer.start();
    }

    private void insertCurrentCode() {
        if (currentTopic == null) {
            return;
        }
        if (insertHandler.test(currentTopic.code())) {
            dispose();
        }
    }

    private void applyCodeTheme() {
        Font codeFont = UiFonts.monospace(0f);
        codeArea.setFont(codeFont);
        codeArea.setBackground(theme.editorBackground());
        codeArea.setForeground(theme.editorForeground());
        codeArea.setCaretColor(theme.caretColor());
        codeArea.setSelectionColor(theme.selectionBackground());
        codeArea.setSelectedTextColor(theme.selectionForeground());
        codeArea.setSyntaxScheme(MermaidSyntaxScheme.create(theme, codeFont));

        Gutter gutter = codeScroll.getGutter();
        gutter.setBackground(theme.gutterBackground());
        gutter.setLineNumberColor(theme.gutterForeground());
        gutter.setCurrentLineNumberColor(theme.editorForeground());
        gutter.setBorderColor(theme.gutterBorder());
        gutter.setLineNumberFont(UiFonts.monospace(-1f));
        codeScroll.getViewport().setBackground(theme.editorBackground());
        codeScroll.setBackground(theme.gutterBackground());
    }

    private Color panelBackground() {
        Color color = UIManager.getColor("Panel.background");
        return color != null ? color : theme.editorBackground();
    }

    private Color labelForeground() {
        Color color = UIManager.getColor("Label.foreground");
        return color != null ? color : theme.editorForeground();
    }

    private Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return color != null ? color : theme.gutterBorder();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private final class GuideTreeRenderer extends DefaultTreeCellRenderer {
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
                                                      boolean expanded, boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
            setIcon(null);
            Object userObject = value instanceof DefaultMutableTreeNode node ? node.getUserObject() : null;
            if (userObject instanceof Category category) {
                setText(I18n.t(category.key()));
                setFont(UiFonts.uiFont(-2f, Font.BOLD));
                setBorder(BorderFactory.createEmptyBorder(UiFonts.scaled(8), UiFonts.scaled(2),
                        UiFonts.scaled(2), UiFonts.scaled(4)));
                if (!selected) {
                    setForeground(theme.secondaryText());
                }
            } else if (userObject instanceof Topic topic) {
                setText(I18n.t(topic.titleKey()));
                setFont(UiFonts.uiFont(0f));
                setBorder(BorderFactory.createEmptyBorder(UiFonts.scaled(2), UiFonts.scaled(10),
                        UiFonts.scaled(2), UiFonts.scaled(4)));
                if (!selected) {
                    setForeground(labelForeground());
                }
            }
            return this;
        }
    }
}
