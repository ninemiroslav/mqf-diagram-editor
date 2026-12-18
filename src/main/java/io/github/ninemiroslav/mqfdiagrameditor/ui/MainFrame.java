package io.github.ninemiroslav.mqfdiagrameditor.ui;

import com.formdev.flatlaf.FlatLaf;
import io.github.ninemiroslav.mqfdiagrameditor.App;
import io.github.ninemiroslav.mqfdiagrameditor.AppPreferences;
import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import io.github.ninemiroslav.mqfdiagrameditor.io.DocumentFile;
import io.github.ninemiroslav.mqfdiagrameditor.render.MermaidRenderer;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JSplitPane;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.event.CaretEvent;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finestra principale di Mqf Diagram Editor: coordina editor, anteprima,
 * gestione file, esportazione e tema.
 */
public final class MainFrame extends JFrame implements MermaidRenderer.Listener {

    private static final String APP_NAME = "Mqf Diagram Editor";
    private static final String APP_VERSION = "1.0.1";
    private static final int DEBOUNCE_MS = 300;
    private static final int PNG_EXPORT_SCALE = 2;
    private static final String[] EXAMPLE_NAMES = {
            "flowchart", "sequence", "class", "state", "er", "gantt", "pie"
    };

    private static final Pattern ERROR_LINE_PATTERN = Pattern.compile(
            "(?i)(?:parse error|lexical error|error)[^\\n]*?line\\s+(\\d+)");
    private static final Pattern FALLBACK_LINE_PATTERN = Pattern.compile("(?i)\\bline\\s+(\\d+)");

    private enum ExportKind { PNG, SVG }

    private final AppPreferences prefs;
    private AppTheme theme;

    private final EditorPanel editorPanel;
    private final PreviewPanel previewPanel;
    private final StatusBar statusBar;
    private final JSplitPane splitPane;
    private final JToolBar toolbar;
    private final Timer renderTimer;

    private MermaidRenderer renderer;
    private boolean rendererUnavailable;

    private long requestSeq;
    private String lastRequestedCode;
    private AppTheme lastRequestedTheme;
    private boolean lastRequestSucceeded;
    private boolean validPreview;
    private boolean diagramDisplayed;

    private boolean exportInProgress;
    private ExportKind exportKind;
    private Path exportTarget;

    private Path currentFile;
    private boolean dirty;
    private boolean loadingDocument;
    private boolean closing;

    private Action newAction;
    private Action openAction;
    private Action saveAction;
    private Action saveAsAction;
    private Action exportPngAction;
    private Action exportSvgAction;
    private Action exitAction;
    private Action undoAction;
    private Action redoAction;
    private Action cutAction;
    private Action copyAction;
    private Action pasteAction;
    private Action selectAllAction;
    private Action fitAction;
    private Action actualSizeAction;
    private Action zoomInAction;
    private Action zoomOutAction;
    private JCheckBoxMenuItem darkThemeItem;
    private JRadioButtonMenuItem italianItem;
    private JRadioButtonMenuItem englishItem;
    private JButton exportButton;
    private JToggleButton themeToggleButton;
    private GuideWindow guideWindow;

    private final List<ActionText> actionTexts = new ArrayList<>();
    private final List<MenuText> menuTexts = new ArrayList<>();

    private record ActionText(Action action, String nameKey, String descKey) {
    }

    private record MenuText(JMenuItem item, String key) {
    }

    public MainFrame(AppPreferences prefs, AppTheme theme) {
        super(APP_NAME);
        this.prefs = prefs;
        this.theme = theme;
        this.loadingDocument = true;

        setIconImage(Icons.appIcon(128));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        editorPanel = new EditorPanel();
        previewPanel = new PreviewPanel();
        statusBar = new StatusBar();

        createActions();

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, editorPanel, previewPanel);
        splitPane.setBorder(null);
        splitPane.setDividerSize(6);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(false);
        splitPane.setResizeWeight(prefs.dividerFraction());

        toolbar = buildToolbar();
        setJMenuBar(buildMenuBar());

        JPanel content = new JPanel(new BorderLayout());
        content.add(toolbar, BorderLayout.NORTH);
        content.add(splitPane, BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);
        setContentPane(content);

        previewPanel.setZoomHandler(this::handleZoom);
        applyThemeToComponents();
        updatePreviewActions();
        updateTitle();
        restoreWindowBounds();
        installEditorListeners();
        installFileDrop();

        renderTimer = new Timer(DEBOUNCE_MS, e -> renderCurrent());
        renderTimer.setRepeats(false);

        loadingDocument = false;
        updateEditActions();

        installRenderer();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
    }

    /**
     * Da chiamare dopo setVisible(true): ripristina il divisore e carica l'esempio iniziale.
     */
    public void start() {
        EventQueue.invokeLater(() -> {
            int width = splitPane.getWidth();
            if (width > 0) {
                splitPane.setDividerLocation((int) Math.round(width * prefs.dividerFraction()));
            }
            loadInitialDocument();
            editorPanel.getEditor().requestFocusInWindow();
        });
    }

    // ------------------------------------------------------------------
    // Costruzione interfaccia
    // ------------------------------------------------------------------

    private void createActions() {
        int menuMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        newAction = action("action.new.name", "action.new.tip", "new",
                KeyStroke.getKeyStroke(KeyEvent.VK_N, menuMask), this::newDocument);
        openAction = action("action.open.name", "action.open.tip", "open",
                KeyStroke.getKeyStroke(KeyEvent.VK_O, menuMask), this::openDocument);
        saveAction = action("action.save.name", "action.save.tip", "save",
                KeyStroke.getKeyStroke(KeyEvent.VK_S, menuMask), () -> save());
        saveAsAction = action("action.saveAs.name", "action.saveAs.tip", "save",
                KeyStroke.getKeyStroke(KeyEvent.VK_S, menuMask | InputEvent.SHIFT_DOWN_MASK), () -> saveAs());
        exportPngAction = action("action.exportPng.name", null, "export",
                KeyStroke.getKeyStroke(KeyEvent.VK_E, menuMask), this::exportPng);
        exportSvgAction = action("action.exportSvg.name", null, "export",
                KeyStroke.getKeyStroke(KeyEvent.VK_E, menuMask | InputEvent.SHIFT_DOWN_MASK), this::exportSvg);
        exportPngAction.putValue(Action.SHORT_DESCRIPTION, I18n.t("action.exportPng.tipDisabled"));
        exportSvgAction.putValue(Action.SHORT_DESCRIPTION, I18n.t("action.exportPng.tipDisabled"));
        exitAction = action("action.exit.name", "action.exit.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_Q, menuMask), this::exitApplication);

        undoAction = action("action.undo.name", "action.undo.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, menuMask), () -> editorPanel.getEditor().undoLastAction());
        redoAction = action("action.redo.name", "action.redo.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_Y, menuMask), () -> editorPanel.getEditor().redoLastAction());
        cutAction = action("action.cut.name", "action.cut.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_X, menuMask), () -> editorPanel.getEditor().cut());
        copyAction = action("action.copy.name", "action.copy.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_C, menuMask), () -> editorPanel.getEditor().copy());
        pasteAction = action("action.paste.name", "action.paste.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_V, menuMask), () -> editorPanel.getEditor().paste());
        selectAllAction = action("action.selectAll.name", "action.selectAll.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_A, menuMask), () -> editorPanel.getEditor().selectAll());

        fitAction = action("action.fit.name", "action.fit.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_0, menuMask), () -> handleZoom(PreviewPanel.ZoomAction.FIT));
        actualSizeAction = action("action.actual.name", "action.actual.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_1, menuMask), () -> handleZoom(PreviewPanel.ZoomAction.ACTUAL_SIZE));
        zoomInAction = action("action.zoomIn.name", "action.zoomIn.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, menuMask), () -> handleZoom(PreviewPanel.ZoomAction.ZOOM_IN));
        zoomOutAction = action("action.zoomOut.name", "action.zoomOut.tip", null,
                KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, menuMask), () -> handleZoom(PreviewPanel.ZoomAction.ZOOM_OUT));
        fitAction.setEnabled(false);
        actualSizeAction.setEnabled(false);
        zoomInAction.setEnabled(false);
        zoomOutAction.setEnabled(false);
        exportPngAction.setEnabled(false);
        exportSvgAction.setEnabled(false);
    }

    private Action action(String nameKey, String descKey, String iconName, KeyStroke accelerator, Runnable handler) {
        AbstractAction action = new AbstractAction(I18n.t(nameKey)) {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handler.run();
            }
        };
        if (descKey != null) {
            action.putValue(Action.SHORT_DESCRIPTION, I18n.t(descKey));
        }
        if (iconName != null) {
            action.putValue(Action.SMALL_ICON, Icons.of(iconName, UiFonts.scaled(16)));
        }
        if (accelerator != null) {
            action.putValue(Action.ACCELERATOR_KEY, accelerator);
        }
        actionTexts.add(new ActionText(action, nameKey, descKey));
        return action;
    }

    private JMenu menu(String key) {
        JMenu menu = new JMenu(I18n.t(key));
        menuTexts.add(new MenuText(menu, key));
        return menu;
    }

    private JMenuItem menuItem(Action action, String key) {
        JMenuItem item = new JMenuItem(action);
        item.setText(I18n.t(key));
        menuTexts.add(new MenuText(item, key));
        return item;
    }

    private JMenuItem actionMenuItem(String key, Runnable action) {
        JMenuItem item = new JMenuItem(I18n.t(key));
        item.addActionListener(e -> action.run());
        menuTexts.add(new MenuText(item, key));
        return item;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = menu("menu.file");
        fileMenu.add(menuItem(newAction, "menu.file.new"));
        fileMenu.add(menuItem(openAction, "menu.file.open"));
        fileMenu.addSeparator();
        fileMenu.add(menuItem(saveAction, "menu.file.save"));
        fileMenu.add(menuItem(saveAsAction, "menu.file.saveAs"));
        fileMenu.addSeparator();
        fileMenu.add(menuItem(exportPngAction, "menu.file.exportPng"));
        fileMenu.add(menuItem(exportSvgAction, "menu.file.exportSvg"));
        fileMenu.addSeparator();
        fileMenu.add(menuItem(exitAction, "menu.file.exit"));
        menuBar.add(fileMenu);

        JMenu editMenu = menu("menu.edit");
        editMenu.add(menuItem(undoAction, "menu.edit.undo"));
        editMenu.add(menuItem(redoAction, "menu.edit.redo"));
        editMenu.addSeparator();
        editMenu.add(menuItem(cutAction, "menu.edit.cut"));
        editMenu.add(menuItem(copyAction, "menu.edit.copy"));
        editMenu.add(menuItem(pasteAction, "menu.edit.paste"));
        editMenu.addSeparator();
        editMenu.add(menuItem(selectAllAction, "menu.edit.selectAll"));
        editMenu.addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                updateEditActions();
            }

            @Override
            public void menuDeselected(MenuEvent e) {
                // Nessuna azione.
            }

            @Override
            public void menuCanceled(MenuEvent e) {
                // Nessuna azione.
            }
        });
        menuBar.add(editMenu);

        JMenu viewMenu = menu("menu.view");
        viewMenu.add(menuItem(fitAction, "menu.view.fit"));
        viewMenu.add(menuItem(actualSizeAction, "menu.view.actual"));
        viewMenu.addSeparator();
        viewMenu.add(menuItem(zoomInAction, "menu.view.zoomIn"));
        viewMenu.add(menuItem(zoomOutAction, "menu.view.zoomOut"));
        viewMenu.addSeparator();
        darkThemeItem = new JCheckBoxMenuItem(I18n.t("menu.view.darkTheme"));
        darkThemeItem.setSelected(theme.isDark());
        menuTexts.add(new MenuText(darkThemeItem, "menu.view.darkTheme"));
        darkThemeItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() | InputEvent.SHIFT_DOWN_MASK));
        darkThemeItem.addActionListener(e -> {
            AppTheme target = darkThemeItem.isSelected() ? AppTheme.DARK : AppTheme.LIGHT;
            if (target != theme) {
                setTheme(target);
            } else {
                darkThemeItem.setSelected(theme.isDark());
            }
        });
        viewMenu.add(darkThemeItem);
        menuBar.add(viewMenu);

        JMenu examplesMenu = menu("menu.examples");
        addExampleItem(examplesMenu, "examples.flowchart", "flowchart");
        addExampleItem(examplesMenu, "examples.sequence", "sequence");
        addExampleItem(examplesMenu, "examples.class", "class");
        addExampleItem(examplesMenu, "examples.state", "state");
        addExampleItem(examplesMenu, "examples.er", "er");
        addExampleItem(examplesMenu, "examples.gantt", "gantt");
        addExampleItem(examplesMenu, "examples.pie", "pie");
        menuBar.add(examplesMenu);

        JMenu languageMenu = menu("menu.language");
        italianItem = new JRadioButtonMenuItem(I18n.t("language.italian"));
        englishItem = new JRadioButtonMenuItem(I18n.t("language.english"));
        italianItem.setSelected("it".equals(I18n.languageCode()));
        englishItem.setSelected("en".equals(I18n.languageCode()));
        ButtonGroup languageGroup = new ButtonGroup();
        languageGroup.add(italianItem);
        languageGroup.add(englishItem);
        italianItem.addActionListener(e -> changeLanguage(I18n.ITALIAN));
        englishItem.addActionListener(e -> changeLanguage(I18n.ENGLISH));
        languageMenu.add(italianItem);
        languageMenu.add(englishItem);
        menuBar.add(languageMenu);

        JMenu helpMenu = menu("menu.help");
        JMenuItem guideItem = actionMenuItem("menu.help.guide", this::showGuideDialog);
        guideItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpMenu.add(guideItem);
        helpMenu.addSeparator();
        helpMenu.add(actionMenuItem("menu.help.shortcuts", this::showShortcutsDialog));
        helpMenu.add(actionMenuItem("menu.help.about", this::showAboutDialog));
        menuBar.add(helpMenu);

        return menuBar;
    }

    private void addExampleItem(JMenu menu, String labelKey, String name) {
        menu.add(actionMenuItem(labelKey, () -> loadExample(sampleResource(name))));
    }

    /**
     * Gli esempi hanno una versione italiana e una inglese; il contenuto segue
     * la lingua selezionata nell'interfaccia.
     */
    private static String sampleResource(String name) {
        return "en".equals(I18n.languageCode())
                ? "/samples/en/" + name + ".mmd"
                : "/samples/" + name + ".mmd";
    }

    private JToolBar buildToolbar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setRollover(true);
        bar.add(toolbarButton(newAction));
        bar.add(toolbarButton(openAction));
        bar.add(toolbarButton(saveAction));
        bar.addSeparator();
        exportButton = buildExportButton();
        bar.add(exportButton);
        bar.add(Box.createHorizontalGlue());
        themeToggleButton = buildThemeToggle();
        bar.add(themeToggleButton);
        return bar;
    }

    private JButton toolbarButton(Action action) {
        JButton button = new JButton(action);
        button.setHideActionText(false);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.setFocusable(false);
        button.setIconTextGap(UiFonts.scaled(6));
        return button;
    }

    private JButton buildExportButton() {
        JButton button = new JButton(I18n.t("toolbar.export"), Icons.exportMenu(UiFonts.scaled(16)));
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.setFocusable(false);
        button.setIconTextGap(UiFonts.scaled(6));
        button.getAccessibleContext().setAccessibleName(I18n.t("toolbar.export"));
        button.setToolTipText(I18n.t("toolbar.export.tipReady"));
        button.addActionListener(e -> showExportMenu(button));
        return button;
    }

    private void showExportMenu(JButton button) {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem pngItem = new JMenuItem(exportPngAction);
        pngItem.setText(I18n.t("toolbar.export.pngItem"));
        pngItem.setIcon(null);
        JMenuItem svgItem = new JMenuItem(exportSvgAction);
        svgItem.setText(I18n.t("toolbar.export.svgItem"));
        svgItem.setIcon(null);
        popup.add(pngItem);
        popup.add(svgItem);
        popup.show(button, 0, button.getHeight() + UiFonts.scaled(2));
    }

    private JToggleButton buildThemeToggle() {
        JToggleButton button = new JToggleButton(I18n.t("action.theme.name"), Icons.of("moon", UiFonts.scaled(16)));
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.setFocusable(false);
        button.setIconTextGap(UiFonts.scaled(6));
        button.setToolTipText(I18n.t("action.theme.tip"));
        button.getAccessibleContext().setAccessibleName(I18n.t("action.theme.name"));
        button.setSelected(theme.isDark());
        button.addActionListener(e -> setTheme(button.isSelected() ? AppTheme.DARK : AppTheme.LIGHT));
        return button;
    }

    private void installEditorListeners() {
        RSyntaxTextArea editor = editorPanel.getEditor();
        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onDocumentEdited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onDocumentEdited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Modifiche di attributi: nessun impatto sul contenuto.
            }
        });
        editor.addCaretListener(this::onCaretMoved);
    }

    private void installFileDrop() {
        // L'editor conserva il proprio handler per copia/incolla e trascinamento del testo:
        // il nostro lo avvolge e gestisce solo i file trascinati o incollati come elenco di file.
        TransferHandler editorHandler = editorPanel.getEditor().getTransferHandler();
        editorPanel.getEditor().setTransferHandler(new FileDropHandler(editorHandler));
        previewPanel.setTransferHandler(new FileDropHandler(null));
    }

    private void installRenderer() {
        try {
            renderer = new MermaidRenderer(this);
            previewPanel.setWebComponent(renderer.getComponent());
            previewPanel.showLoading();
        } catch (Throwable t) {
            rendererUnavailable = true;
            renderer = null;
            t.printStackTrace();
            previewPanel.showError(I18n.t("dialog.rendererInitError", shortMessage(t)));
            statusBar.setMessage(I18n.t("status.previewUnavailable"));
        }
    }

    private void restoreWindowBounds() {
        int minW = UiFonts.scaled(960);
        int minH = UiFonts.scaled(580);
        setMinimumSize(new Dimension(minW, minH));
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int defaultW = Math.min(1380, Math.max(minW, usable.width - 80));
        int defaultH = Math.min(860, Math.max(minH, usable.height - 80));
        Rectangle fallback = new Rectangle(
                usable.x + Math.max(0, (usable.width - defaultW) / 2),
                usable.y + Math.max(0, (usable.height - defaultH) / 2),
                defaultW, defaultH);

        Rectangle saved = prefs.windowBounds();
        setBounds(saved != null && isOnScreen(saved) ? saved : fallback);

        if (prefs.windowMaximized()) {
            setExtendedState(getExtendedState() | Frame.MAXIMIZED_BOTH);
        }
    }

    private static boolean isOnScreen(Rectangle bounds) {
        Rectangle intersection = bounds.intersection(new Rectangle(
                Toolkit.getDefaultToolkit().getScreenSize()));
        if (intersection.width >= 200 && intersection.height >= 120) {
            return true;
        }
        for (var device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            Rectangle screen = device.getDefaultConfiguration().getBounds();
            Rectangle overlap = bounds.intersection(screen);
            if (overlap.width >= 200 && overlap.height >= 120) {
                return true;
            }
        }
        return false;
    }

    private void applyThemeToComponents() {
        editorPanel.applyTheme(theme);
        previewPanel.applyTheme(theme);
        statusBar.applyTheme(theme);

        if (toolbar != null) {
            ColorHolder colors = currentChromeColors();
            toolbar.setBackground(colors.background);
            toolbar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, colors.border),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        }
        getContentPane().setBackground(UIManager.getColor("Panel.background"));
        updateThemeUi();
    }

    private ColorHolder currentChromeColors() {
        java.awt.Color background = UIManager.getColor("Panel.background");
        java.awt.Color border = UIManager.getColor("Component.borderColor");
        return new ColorHolder(
                background != null ? background : theme.editorBackground(),
                border != null ? border : theme.gutterBorder());
    }

    private record ColorHolder(java.awt.Color background, java.awt.Color border) {
    }

    private void updateThemeUi() {
        // Toolbar (JToggleButton) e menu (JCheckBoxMenuItem) rappresentano lo stesso
        // stato: "Tema scuro" selezionato = tema scuro attivo.
        if (darkThemeItem != null) {
            darkThemeItem.setSelected(theme.isDark());
        }
        if (themeToggleButton != null) {
            themeToggleButton.setSelected(theme.isDark());
        }
    }

    private void updateActionTexts() {
        for (ActionText entry : actionTexts) {
            entry.action().putValue(Action.NAME, I18n.t(entry.nameKey()));
            if (entry.descKey() != null) {
                entry.action().putValue(Action.SHORT_DESCRIPTION, I18n.t(entry.descKey()));
            }
        }
    }

    private void updateMenuTexts() {
        for (MenuText entry : menuTexts) {
            entry.item().setText(I18n.t(entry.key()));
        }
    }

    private void changeLanguage(Locale newLocale) {
        if (newLocale == null || newLocale.getLanguage().equals(I18n.locale().getLanguage())) {
            // Riallinea comunque i radio button dopo un click sulla voce già selezionata.
            if (italianItem != null) {
                italianItem.setSelected("it".equals(I18n.languageCode()));
                englishItem.setSelected("en".equals(I18n.languageCode()));
            }
            return;
        }
        // Se nell'editor c'è un esempio integrato non modificato, ricarica la
        // versione corrispondente nella nuova lingua.
        String sampleToReload = null;
        if (!dirty && currentFile == null) {
            String currentText = editorPanel.getText();
            for (String name : EXAMPLE_NAMES) {
                String oldSample = readResource(sampleResource(name));
                if (oldSample != null && oldSample.equals(currentText)) {
                    sampleToReload = name;
                    break;
                }
            }
        }

        I18n.setLocale(newLocale);
        prefs.setLanguage(I18n.languageCode());
        retranslateUi();

        if (sampleToReload != null) {
            String localizedSample = readResource(sampleResource(sampleToReload));
            if (localizedSample != null) {
                renderTimer.stop();
                setDocument(localizedSample, null, false);
                renderCurrent();
            }
        }
    }

    /**
     * Riapplica tutte le stringhe localizzate all'interfaccia senza ricreare la finestra
     * e senza perdere documento, anteprima, zoom o tema correnti.
     */
    private void retranslateUi() {
        updateActionTexts();
        updateMenuTexts();
        if (exportButton != null) {
            exportButton.setText(I18n.t("toolbar.export"));
            exportButton.getAccessibleContext().setAccessibleName(I18n.t("toolbar.export"));
        }
        if (themeToggleButton != null) {
            themeToggleButton.setText(I18n.t("action.theme.name"));
            themeToggleButton.setToolTipText(I18n.t("action.theme.tip"));
            themeToggleButton.getAccessibleContext().setAccessibleName(I18n.t("action.theme.name"));
        }
        if (italianItem != null) {
            italianItem.setSelected("it".equals(I18n.languageCode()));
            englishItem.setSelected("en".equals(I18n.languageCode()));
        }
        editorPanel.applyTheme(theme);
        previewPanel.applyLanguage();
        statusBar.retranslate();
        statusBar.setMessage(I18n.t("status.ready"));
        updatePreviewActions();
        updateEditActions();
        updateTitle();
        if (guideWindow != null && guideWindow.isDisplayable()) {
            guideWindow.applyThemeAndLanguage(theme);
        }
        revalidate();
        repaint();
    }

    private void setTheme(AppTheme newTheme) {
        if (newTheme == null || newTheme == theme) {
            return;
        }
        theme = newTheme;
        prefs.setTheme(theme);
        App.installLookAndFeel(theme);
        FlatLaf.updateUI();
        applyThemeToComponents();
        if (guideWindow != null && guideWindow.isDisplayable()) {
            guideWindow.applyThemeAndLanguage(theme);
        }
        revalidate();
        repaint();

        // Il tema Mermaid cambia: forza un nuovo rendering dello stesso codice.
        if (!loadingDocument && !rendererUnavailable) {
            renderTimer.stop();
            renderCurrent();
        }
    }

    // ------------------------------------------------------------------
    // Documento, stato e rendering
    // ------------------------------------------------------------------

    private void loadInitialDocument() {
        String sample = readResource(sampleResource("flowchart"));
        if (sample == null) {
            sample = "flowchart LR\n    A[Start] --> B[End]\n";
        }
        setDocument(sample, null, false);
        renderCurrent();
    }

    private void onDocumentEdited() {
        updateEditActions();
        if (loadingDocument) {
            return;
        }
        if (!dirty) {
            dirty = true;
            updateTitle();
        }
        validPreview = false;
        updatePreviewActions();
        editorPanel.clearErrorMarkers();
        statusBar.setMessage(I18n.t("status.rendering"));
        renderTimer.restart();
    }

    private void onCaretMoved(CaretEvent e) {
        RSyntaxTextArea editor = editorPanel.getEditor();
        int pos = Math.max(0, Math.min(e.getDot(), editor.getDocument().getLength()));
        try {
            int line = editor.getLineOfOffset(pos);
            int column = pos - editor.getLineStartOffset(line);
            statusBar.setPosition(line + 1, column + 1);
        } catch (BadLocationException ignored) {
            // Posizione non più valida: nessun aggiornamento.
        }
        updateEditActions();
    }

    private void renderCurrent() {
        if (loadingDocument) {
            return;
        }
        String code = editorPanel.getText();
        if (code.isBlank()) {
            lastRequestedCode = code;
            lastRequestedTheme = theme;
            lastRequestSucceeded = false;
            validPreview = false;
            diagramDisplayed = false;
            updatePreviewActions();
            editorPanel.clearErrorMarkers();
            if (renderer != null && !rendererUnavailable) {
                renderer.clear();
            }
            previewPanel.showEmpty();
            statusBar.setMessage(I18n.t("status.empty"));
            return;
        }
        if (rendererUnavailable || renderer == null) {
            return;
        }
        if (code.equals(lastRequestedCode) && theme == lastRequestedTheme) {
            validPreview = lastRequestSucceeded;
            updatePreviewActions();
            return;
        }

        lastRequestedCode = code;
        lastRequestedTheme = theme;
        long id = ++requestSeq;
        validPreview = false;
        updatePreviewActions();
        statusBar.setMessage(I18n.t("status.rendering"));
        renderer.render(id, code, theme);
    }

    private void setDocument(String text, Path file, boolean markDirty) {
        boolean previous = loadingDocument;
        loadingDocument = true;
        try {
            editorPanel.setText(text);
            currentFile = file;
            dirty = markDirty;
            lastRequestedCode = null;
            lastRequestedTheme = null;
            lastRequestSucceeded = false;
            validPreview = false;
            updatePreviewActions();
            updateTitle();
            statusBar.setPosition(1, 1);
        } finally {
            loadingDocument = previous;
        }
        updateEditActions();
    }

    private void updateTitle() {
        String name = currentFile == null ? I18n.t("document.untitled") : DocumentFile.fileName(currentFile);
        setTitle(APP_NAME + " \u2014 " + name + (dirty ? " *" : ""));
    }

    /**
     * Aggiorna in modo coordinato azioni di esportazione, zoom e pulsante Esporta.
     */
    private void updatePreviewActions() {
        // Lo zoom resta disponibile finché un diagramma valido è visualizzato nell'anteprima
        // (anche mentre è in corso un nuovo rendering); l'export richiede invece che
        // l'anteprima sia sincronizzata con il testo corrente dell'editor.
        boolean zoomReady = diagramDisplayed && !rendererUnavailable && renderer != null;
        boolean exportEnabled = validPreview && zoomReady && !exportInProgress;
        String exportTooltip = I18n.t(exportEnabled
                ? "toolbar.export.tipReady" : "toolbar.export.tipDisabled");

        if (exportPngAction != null) {
            exportPngAction.setEnabled(exportEnabled);
            exportSvgAction.setEnabled(exportEnabled);
            exportPngAction.putValue(Action.SHORT_DESCRIPTION, I18n.t(exportEnabled
                    ? "action.exportPng.tip" : "action.exportPng.tipDisabled"));
            exportSvgAction.putValue(Action.SHORT_DESCRIPTION, I18n.t(exportEnabled
                    ? "action.exportSvg.tip" : "action.exportPng.tipDisabled"));
        }
        if (exportButton != null) {
            exportButton.setEnabled(exportEnabled);
            exportButton.setToolTipText(exportTooltip);
        }
        if (fitAction != null) {
            fitAction.setEnabled(zoomReady);
            actualSizeAction.setEnabled(zoomReady);
            zoomInAction.setEnabled(zoomReady);
            zoomOutAction.setEnabled(zoomReady);
        }
    }

    /**
     * Abilita Annulla/Ripristina/Taglia/Copia solo quando hanno realmente effetto.
     */
    private void updateEditActions() {
        if (undoAction == null || editorPanel == null) {
            return;
        }
        RSyntaxTextArea editor = editorPanel.getEditor();
        undoAction.setEnabled(editor.canUndo());
        redoAction.setEnabled(editor.canRedo());
        boolean hasSelection = editor.getSelectionStart() != editor.getSelectionEnd();
        cutAction.setEnabled(hasSelection && editor.isEditable());
        copyAction.setEnabled(hasSelection);
        pasteAction.setEnabled(clipboardHasText());
    }

    private boolean clipboardHasText() {
        try {
            return Toolkit.getDefaultToolkit().getSystemClipboard()
                    .isDataFlavorAvailable(java.awt.datatransfer.DataFlavor.stringFlavor);
        } catch (RuntimeException ex) {
            return true; // In caso di dubbio lascia comunque tentare l'incolla.
        }
    }

    private void handleZoom(PreviewPanel.ZoomAction action) {
        if (renderer == null || rendererUnavailable) {
            return;
        }
        switch (action) {
            case ZOOM_IN -> renderer.zoomIn();
            case ZOOM_OUT -> renderer.zoomOut();
            case FIT -> renderer.fitToWindow();
            case ACTUAL_SIZE -> renderer.actualSize();
        }
    }

    // ------------------------------------------------------------------
    // Callback del renderer (sempre sull'EDT)
    // ------------------------------------------------------------------

    @Override
    public void onRendererReady() {
        // Il renderer avvia automaticamente l'eventuale richiesta in attesa.
    }

    @Override
    public void onRenderSucceeded(long requestId, double width, double height, long elapsedMs) {
        if (closing || requestId != requestSeq) {
            return;
        }
        lastRequestSucceeded = true;
        validPreview = true;
        diagramDisplayed = true;
        previewPanel.showDiagram();
        editorPanel.clearErrorMarkers();
        updatePreviewActions();
        statusBar.setMessage(I18n.t("status.previewUpdated"), I18n.t("status.previewUpdated.tip", elapsedMs));
    }

    @Override
    public void onRenderFailed(long requestId, String message, int errorLine) {
        if (closing || requestId != requestSeq) {
            return;
        }
        lastRequestSucceeded = false;
        validPreview = false;
        diagramDisplayed = false;
        int line = errorLine > 0 ? errorLine : extractErrorLine(message);
        if (line > 0) {
            editorPanel.setErrorLine(line - 1);
            statusBar.setMessage(I18n.t("status.syntaxErrorLine", line));
        } else {
            editorPanel.clearErrorMarkers();
            statusBar.setMessage(I18n.t("status.syntaxError"));
        }
        previewPanel.showError(message);
        updatePreviewActions();
    }

    @Override
    public void onRendererError(String message) {
        if (closing) {
            return;
        }
        rendererUnavailable = true;
        validPreview = false;
        diagramDisplayed = false;
        lastRequestSucceeded = false;
        previewPanel.showError(I18n.t("dialog.rendererUnavailable", message));
        statusBar.setMessage(I18n.t("status.previewUnavailable"));
        updatePreviewActions();
    }

    @Override
    public void onZoomChanged(int percent, boolean fitMode) {
        if (!closing) {
            previewPanel.setZoom(percent, fitMode);
        }
    }

    @Override
    public void onPngReady(byte[] png, String error) {
        if (closing) {
            return;
        }
        if (!exportInProgress || exportKind != ExportKind.PNG) {
            return;
        }
        Path target = exportTarget;
        endExport();
        if (error != null || png == null) {
            statusBar.setMessage(I18n.t("status.pngExportFailed"));
            showErrorDialog(I18n.t("dialog.exportFailed.title"),
                    error != null ? error : I18n.t("dialog.pngInvalid"));
            return;
        }
        try {
            Files.write(target, png);
            Path parent = target.toAbsolutePath().getParent();
            if (parent != null) {
                prefs.setLastExportDirectory(parent);
            }
            String dims = pngDimensions(png);
            statusBar.setMessage(dims != null
                            ? I18n.t("status.pngExportedWithDims", target.getFileName(), dims)
                            : I18n.t("status.pngExported", target.getFileName()),
                    target.toString());
        } catch (IOException | RuntimeException ex) {
            statusBar.setMessage(I18n.t("status.pngExportFailed"));
            showErrorDialog(I18n.t("dialog.savePngError.title"),
                    I18n.t("dialog.writeError", target, shortMessage(ex)));
        }
    }

    @Override
    public void onSvgReady(String svg, String error) {
        if (closing) {
            return;
        }
        if (!exportInProgress || exportKind != ExportKind.SVG) {
            return;
        }
        Path target = exportTarget;
        endExport();
        if (error != null || svg == null) {
            statusBar.setMessage(I18n.t("status.svgExportFailed"));
            showErrorDialog(I18n.t("dialog.exportFailed.title"),
                    error != null ? error : I18n.t("dialog.svgInvalid"));
            return;
        }
        try {
            DocumentFile.write(target, svg);
            Path parent = target.toAbsolutePath().getParent();
            if (parent != null) {
                prefs.setLastExportDirectory(parent);
            }
            statusBar.setMessage(I18n.t("status.svgExported", target.getFileName()), target.toString());
        } catch (IOException | RuntimeException ex) {
            statusBar.setMessage(I18n.t("status.svgExportFailed"));
            showErrorDialog(I18n.t("dialog.saveSvgError.title"),
                    I18n.t("dialog.writeError", target, shortMessage(ex)));
        }
    }

    // ------------------------------------------------------------------
    // Azioni file
    // ------------------------------------------------------------------

    private void newDocument() {
        if (!confirmSaveIfDirty()) {
            return;
        }
        renderTimer.stop();
        setDocument("", null, false);
        renderCurrent();
        editorPanel.getEditor().requestFocusInWindow();
    }

    private void openDocument() {
        JFileChooser chooser = new JFileChooser(prefs.lastDirectory().toFile());
        chooser.setDialogTitle(I18n.t("chooser.open.title"));
        chooser.setFileFilter(new FileNameExtensionFilter(
                I18n.t("chooser.filter.mermaid"), "mmd", "mermaid", "txt"));
        chooser.setAcceptAllFileFilterUsed(true);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File selected = chooser.getSelectedFile();
        if (selected == null) {
            return;
        }
        if (!confirmSaveIfDirty()) {
            return;
        }
        readAndLoad(selected.toPath().toAbsolutePath().normalize());
    }

    private void readAndLoad(Path path) {
        String content;
        try {
            content = DocumentFile.read(path);
        } catch (MalformedInputException ex) {
            showErrorDialog(I18n.t("dialog.unsupportedFile.title"),
                    I18n.t("dialog.invalidUtf8", path.getFileName()));
            return;
        } catch (IOException | RuntimeException ex) {
            showErrorDialog(I18n.t("dialog.openError.title"),
                    I18n.t("dialog.readError", path, shortMessage(ex)));
            return;
        }
        Path parent = path.getParent();
        if (parent != null) {
            prefs.setLastDirectory(parent);
        }
        renderTimer.stop();
        setDocument(content, path, false);
        renderCurrent();
        editorPanel.getEditor().requestFocusInWindow();
    }

    private boolean save() {
        if (currentFile == null) {
            return saveAs();
        }
        return writeDocument(currentFile);
    }

    private boolean saveAs() {
        Path initialDir = currentFile != null && currentFile.getParent() != null
                ? currentFile.getParent() : prefs.lastDirectory();
        String defaultName = currentFile != null ? currentFile.getFileName().toString() : I18n.t("file.defaultName");
        Path target = chooseSaveFile(I18n.t("chooser.save.title"), defaultName, initialDir);
        if (target == null) {
            return false;
        }
        return writeDocument(target);
    }

    private boolean writeDocument(Path target) {
        try {
            DocumentFile.write(target, editorPanel.getText());
            currentFile = target;
            dirty = false;
            Path parent = target.toAbsolutePath().getParent();
            if (parent != null) {
                prefs.setLastDirectory(parent);
            }
            updateTitle();
            statusBar.setMessage(I18n.t("status.saved", target.getFileName()), target.toString());
            return true;
        } catch (IOException | RuntimeException ex) {
            showErrorDialog(I18n.t("dialog.saveError.title"),
                    I18n.t("dialog.writeError", target, shortMessage(ex)));
            return false;
        }
    }

    private Path chooseSaveFile(String title, String defaultName, Path initialDir) {
        JFileChooser chooser = new JFileChooser(initialDir.toFile());
        chooser.setDialogTitle(title);
        chooser.setSelectedFile(new File(initialDir.toFile(), defaultName));
        while (true) {
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return null;
            }
            File selected = chooser.getSelectedFile();
            if (selected == null) {
                return null;
            }
            Path path = DocumentFile.withDefaultExtension(selected.toPath().toAbsolutePath().normalize(), "mmd");
            if (Files.isDirectory(path)) {
                showErrorDialog(I18n.t("dialog.invalidName.title"), I18n.t("dialog.invalidName.message"));
                continue;
            }
            if (!Files.exists(path) || confirmOverwrite(path, false)) {
                return path;
            }
        }
    }

    private Path chooseExportFile(String title, String defaultName, String extension, Path initialDir) {
        JFileChooser chooser = new JFileChooser(initialDir.toFile());
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(
                switch (extension) {
                    case "png" -> I18n.t("chooser.filter.png");
                    case "svg" -> I18n.t("chooser.filter.svg");
                    default -> I18n.t("chooser.filter.other", extension);
                }, extension));
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setSelectedFile(new File(initialDir.toFile(), defaultName));
        while (true) {
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return null;
            }
            File selected = chooser.getSelectedFile();
            if (selected == null) {
                return null;
            }
            Path path = DocumentFile.withExtension(selected.toPath().toAbsolutePath().normalize(), extension);
            if (Files.isDirectory(path)) {
                showErrorDialog(I18n.t("dialog.invalidName.title"), I18n.t("dialog.invalidName.message"));
                continue;
            }
            if (!Files.exists(path) || confirmOverwrite(path, true)) {
                return path;
            }
        }
    }

    private boolean confirmOverwrite(Path path, boolean export) {
        String message = I18n.t("dialog.overwrite.message", path.getFileName());
        int result = JOptionPane.showConfirmDialog(this, message,
                I18n.t(export ? "dialog.overwrite.exportTitle" : "dialog.overwrite.saveTitle"),
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    private boolean confirmSaveIfDirty() {
        if (!dirty) {
            return true;
        }
        String name = currentFile == null ? I18n.t("document.untitled") : DocumentFile.fileName(currentFile);
        Object[] options = {
                I18n.t("dialog.unsaved.save"),
                I18n.t("dialog.unsaved.discard"),
                I18n.t("dialog.unsaved.cancel")
        };
        int choice = JOptionPane.showOptionDialog(this,
                I18n.t("dialog.unsaved.message", name),
                I18n.t("dialog.unsaved.title"), JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);
        if (choice == 0) {
            return save();
        }
        return choice == 1;
    }

    private void exportPng() {
        if (!validPreview || exportInProgress || renderer == null || rendererUnavailable) {
            return;
        }
        Path dir = exportDirectory();
        String base = currentFile == null ? I18n.t("file.defaultBase") : DocumentFile.baseName(currentFile);
        Path target = chooseExportFile(I18n.t("chooser.exportPng.title"), base + ".png", "png", dir);
        if (target == null) {
            return;
        }
        beginExport(target, ExportKind.PNG);
        statusBar.setMessage(I18n.t("status.exportingPng"));
        renderer.exportPng(PNG_EXPORT_SCALE);
    }

    private void exportSvg() {
        if (!validPreview || exportInProgress || renderer == null || rendererUnavailable) {
            return;
        }
        Path dir = exportDirectory();
        String base = currentFile == null ? I18n.t("file.defaultBase") : DocumentFile.baseName(currentFile);
        Path target = chooseExportFile(I18n.t("chooser.exportSvg.title"), base + ".svg", "svg", dir);
        if (target == null) {
            return;
        }
        beginExport(target, ExportKind.SVG);
        statusBar.setMessage(I18n.t("status.exportingSvg"));
        renderer.exportSvg();
    }

    private void beginExport(Path target, ExportKind kind) {
        exportInProgress = true;
        exportTarget = target;
        exportKind = kind;
        updatePreviewActions();
    }

    private void endExport() {
        exportInProgress = false;
        exportTarget = null;
        exportKind = null;
        updatePreviewActions();
    }

    private Path exportDirectory() {
        Path dir = prefs.lastExportDirectory();
        if (dir != null && Files.isDirectory(dir)) {
            return dir;
        }
        Path fallback = prefs.lastDirectory();
        return Files.isDirectory(fallback) ? fallback : Path.of(System.getProperty("user.home", "."));
    }

    private void loadExample(String resource) {
        if (!confirmSaveIfDirty()) {
            return;
        }
        String content = readResource(resource);
        if (content == null) {
            showErrorDialog(I18n.t("dialog.exampleUnavailable.title"),
                    I18n.t("dialog.exampleUnavailable.message", resource));
            return;
        }
        renderTimer.stop();
        setDocument(content, null, false);
        renderCurrent();
        editorPanel.getEditor().requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // Chiusura e preferenze
    // ------------------------------------------------------------------

    private void exitApplication() {
        if (closing) {
            return;
        }
        if (!confirmSaveIfDirty()) {
            return;
        }
        closing = true;
        persistWindowState();
        prefs.flush();
        if (renderer != null) {
            renderer.shutdown();
        }
        dispose();
        System.exit(0);
    }

    private void persistWindowState() {
        boolean maximized = (getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
        prefs.setWindowMaximized(maximized);
        if (!maximized) {
            prefs.setWindowBounds(getBounds());
        }
        int dividerSize = splitPane.getWidth();
        if (dividerSize > 0) {
            prefs.setDividerFraction(splitPane.getDividerLocation() / (double) dividerSize);
        }
    }

    // ------------------------------------------------------------------
    // Dialoghi di aiuto
    // ------------------------------------------------------------------

    private void showGuideDialog() {
        if (guideWindow != null && guideWindow.isDisplayable()) {
            guideWindow.toFront();
            guideWindow.requestFocus();
            return;
        }
        guideWindow = new GuideWindow(this, theme, this::insertGuideCode);
        guideWindow.setVisible(true);
    }

    private boolean insertGuideCode(String code) {
        RSyntaxTextArea editor = editorPanel.getEditor();
        boolean hasSelection = editor.getSelectionStart() != editor.getSelectionEnd();
        String text = editor.getText();
        if (!hasSelection && !text.isBlank()) {
            int choice = JOptionPane.showConfirmDialog(this, I18n.t("guide.replaceConfirm"),
                    I18n.t("guide.window.title"), JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return false;
            }
            editor.setText(code);
            editor.setCaretPosition(code.length());
        } else {
            editor.replaceSelection(code);
        }
        toFront();
        editor.requestFocusInWindow();
        return true;
    }

    private void showShortcutsDialog() {
        boolean mac = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() == InputEvent.META_DOWN_MASK;
        String mod = mac ? "\u2318" : "Ctrl+";
        String shift = mac ? "\u21e7" : I18n.t("shortcuts.shift");
        String secondary = AppTheme.hex(theme.secondaryText());
        int width = UiFonts.scaled(390);
        String html = "<html><body style='width: " + width + "px; font-family: sans-serif;'>"
                + "<table cellpadding='5' cellspacing='0'>"
                + shortcutRow(I18n.t("shortcuts.newOpenSave"),
                mod + "N &nbsp; " + mod + "O &nbsp; " + mod + "S", secondary)
                + shortcutRow(I18n.t("shortcuts.saveAs"), mod + shift + "S", secondary)
                + shortcutRow(I18n.t("shortcuts.export"),
                mod + "E &nbsp; " + mod + shift + "E", secondary)
                + shortcutRow(I18n.t("shortcuts.undoRedo"), mod + "Z &nbsp; " + mod + "Y", secondary)
                + shortcutRow(I18n.t("shortcuts.fitActual"), mod + "0 &nbsp; " + mod + "1", secondary)
                + shortcutRow(I18n.t("shortcuts.zoom"), mod + "= &nbsp; " + mod + "-", secondary)
                + shortcutRow(I18n.t("shortcuts.theme"), mod + shift + "T", secondary)
                + shortcutRow(I18n.t("shortcuts.guide"), "F1", secondary)
                + shortcutRow(I18n.t("shortcuts.autocomplete"), I18n.t("shortcuts.autocompleteKeys"), secondary)
                + shortcutRow(I18n.t("shortcuts.exit"), mod + "Q", secondary)
                + "</table>"
                + "<p style='color: " + secondary + "; margin-bottom: 0;'>" + I18n.t("shortcuts.note") + "</p>"
                + "</body></html>";
        JOptionPane.showOptionDialog(this, html, I18n.t("shortcuts.title"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new Object[]{I18n.t("button.close")}, I18n.t("button.close"));
    }

    private static String shortcutRow(String label, String keys, String secondaryColor) {
        return "<tr><td style='padding-right: 16px;'>" + label + "</td>"
                + "<td style='color: " + secondaryColor + "; font-family: monospace;'>" + keys + "</td></tr>";
    }

    private void showAboutDialog() {
        String secondary = AppTheme.hex(theme.secondaryText());
        int width = UiFonts.scaled(350);
        int titleSize = Math.round(UiFonts.fontSize(5f));
        int subtitleSize = Math.round(UiFonts.fontSize(0f));
        String html = "<html><body style='width: " + width + "px; font-family: sans-serif;'>"
                + "<div style='font-size: " + titleSize + "px; font-weight: bold;'>"
                + APP_NAME + " " + APP_VERSION + "</div>"
                + "<div style='color: " + secondary + "; font-size: " + subtitleSize
                + "px; margin-top: 2px;'>" + I18n.t("about.subtitle") + "</div>"
                + "<p>" + I18n.t("about.description") + "</p>"
                + "<p style='color: " + secondary + "; margin-top: 0;'>"
                + I18n.t("about.disclaimer") + "</p>"
                + "<p style='color: " + secondary + "; margin-bottom: 0;'>"
                + I18n.t("about.engine") + "<br>"
                + I18n.t("about.interface") + "<br>"
                + I18n.t("about.edition", Runtime.version().feature()) + "</p>"
                + "</body></html>";
        JLabel text = new JLabel(html);
        JLabel icon = new JLabel(new ImageIcon(Icons.appIcon(UiFonts.scaled(64))));
        JPanel panel = new JPanel(new BorderLayout(UiFonts.scaled(16), 0));
        panel.setOpaque(false);
        panel.add(icon, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        JOptionPane.showOptionDialog(this, panel, I18n.t("about.title"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new Object[]{I18n.t("button.close")}, I18n.t("button.close"));
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Utility
    // ------------------------------------------------------------------

    private static String readResource(String resource) {
        try (InputStream in = MainFrame.class.getResourceAsStream(resource)) {
            if (in == null) {
                return null;
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return null;
        }
    }

    private static int extractErrorLine(String message) {
        if (message == null || message.isBlank()) {
            return -1;
        }
        Matcher matcher = ERROR_LINE_PATTERN.matcher(message);
        if (matcher.find()) {
            return parsePositiveInt(matcher.group(1));
        }
        matcher = FALLBACK_LINE_PATTERN.matcher(message);
        if (matcher.find()) {
            return parsePositiveInt(matcher.group(1));
        }
        return -1;
    }

    private static int parsePositiveInt(String value) {
        try {
            int line = Integer.parseInt(value);
            return line > 0 ? line : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static String pngDimensions(byte[] png) {
        if (png == null || png.length < 24) {
            return null;
        }
        if ((png[0] & 0xFF) != 0x89 || png[1] != 'P' || png[2] != 'N' || png[3] != 'G') {
            return null;
        }
        int width = ((png[16] & 0xFF) << 24) | ((png[17] & 0xFF) << 16)
                | ((png[18] & 0xFF) << 8) | (png[19] & 0xFF);
        int height = ((png[20] & 0xFF) << 24) | ((png[21] & 0xFF) << 16)
                | ((png[22] & 0xFF) << 8) | (png[23] & 0xFF);
        if (width <= 0 || height <= 0) {
            return null;
        }
        return width + " \u00d7 " + height + " px";
    }

    private static String shortMessage(Throwable t) {
        if (t == null) {
            return I18n.t("dialog.unknownError");
        }
        String message = t.getMessage();
        return (message == null || message.isBlank())
                ? t.getClass().getSimpleName() : message;
    }

    /**
     * Consente di trascinare (o incollare come elenco di file) un file di testo
     * sull'editor o sull'anteprima per aprirlo. Per il testo normale delega
     * al TransferHandler originale dell'editor, preservando copia/incolla.
     */
    private final class FileDropHandler extends TransferHandler {
        private final TransferHandler delegate;

        private FileDropHandler(TransferHandler delegate) {
            this.delegate = delegate;
        }

        private boolean isFileTransfer(TransferSupport support) {
            if (!support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                return false;
            }
            // Durante un drop i file vanno sempre aperti; negli appunti si apre solo
            // se non è disponibile anche testo normale (altrimenti si incolla il testo).
            return support.isDrop() || !support.isDataFlavorSupported(DataFlavor.stringFlavor);
        }

        @Override
        public boolean canImport(TransferSupport support) {
            if (closing) {
                return false;
            }
            if (isFileTransfer(support)) {
                return true;
            }
            return delegate != null && delegate.canImport(support);
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!closing && isFileTransfer(support)) {
                return importFile(support);
            }
            return delegate != null && delegate.importData(support);
        }

        private boolean importFile(TransferSupport support) {
            try {
                Object data = support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                if (data instanceof List<?> files) {
                    for (Object item : files) {
                        if (item instanceof File file && file.isFile()) {
                            Path path = file.toPath().toAbsolutePath().normalize();
                            EventQueue.invokeLater(() -> {
                                if (confirmSaveIfDirty()) {
                                    readAndLoad(path);
                                }
                            });
                            return true;
                        }
                    }
                }
            } catch (Exception ex) {
                showErrorDialog(I18n.t("dialog.dragError.title"),
                        I18n.t("dialog.dragError.message", shortMessage(ex)));
            }
            return false;
        }
    }
}
