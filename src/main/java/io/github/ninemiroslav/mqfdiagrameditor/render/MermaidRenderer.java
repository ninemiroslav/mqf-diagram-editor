package io.github.ninemiroslav.mqfdiagrameditor.render;

import io.github.ninemiroslav.mqfdiagrameditor.AppTheme;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import javax.swing.SwingUtilities;
import java.net.URL;
import java.util.Base64;
import java.util.Objects;

/**
 * Incapsula il motore di anteprima (JavaFX WebView + Mermaid.js) e lo espone
 * a Swing tramite un JFXPanel.
 *
 * <p>Il rendering è asincrono e serializzato: mentre Mermaid elabora un codice,
 * eventuali richieste successive vengono accodate tenendo solo l'ultima.
 * I risultati obsoleti vengono scartati e tutte le notifiche al chiamante
 * arrivano sull'Event Dispatch Thread di Swing.</p>
 */
public final class MermaidRenderer {

    public interface Listener {
        void onRendererReady();

        void onRenderSucceeded(long requestId, double width, double height, long elapsedMs);

        void onRenderFailed(long requestId, String message, int errorLine);

        void onZoomChanged(int percent, boolean fitMode);

        void onPngReady(byte[] png, String error);

        void onSvgReady(String svg, String error);

        void onRendererError(String message);
    }

    private record RenderRequest(long requestId, String code, AppTheme theme) {
    }

    private final Listener listener;
    private final JFXPanel fxPanel;
    private final Bridge bridge = new Bridge();
    private final Object lock = new Object();

    private WebView webView;
    private WebEngine engine;
    private JSObject window;

    private RenderRequest pending;
    private long latestRequestId;
    private long inflightId = -1;
    private boolean busy;
    private boolean ready;
    private boolean clearWhenIdle;
    private boolean discardInflight;
    private boolean disposed;
    private boolean engineFailed;

    /**
     * Deve essere invocato sull'EDT di Swing.
     */
    public MermaidRenderer(Listener listener) {
        this.listener = Objects.requireNonNull(listener, "listener");
        this.fxPanel = new JFXPanel();
        this.fxPanel.setFocusable(false);
        Platform.runLater(this::initializeFx);
    }

    public JFXPanel getComponent() {
        return fxPanel;
    }

    private void initializeFx() {
        try {
            Platform.setImplicitExit(false);
            webView = new WebView();
            webView.setContextMenuEnabled(false);
            webView.setFocusTraversable(false);
            engine = webView.getEngine();
            engine.setJavaScriptEnabled(true);

            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    verifyViewerLoaded();
                } else if (newState == Worker.State.FAILED) {
                    Throwable ex = engine.getLoadWorker().getException();
                    failEngine(ex != null && ex.getMessage() != null
                            ? I18n.t("renderer.loadFailed", ex.getMessage())
                            : I18n.t("renderer.loadFailedNoDetail"));
                }
            });

            URL viewer = WebAssets.viewerUrl();
            fxPanel.setScene(new Scene(webView));
            engine.load(viewer.toExternalForm());
        } catch (Throwable t) {
            failEngine(I18n.t("renderer.initFailed", shortMessage(t)));
        }
    }

    private void verifyViewerLoaded() {
        try {
            Object type = engine.executeScript("typeof window.MermaidViewer");
            if (!"object".equals(type)) {
                failEngine(I18n.t("renderer.viewerNotInitialized"));
                return;
            }
            // Il documento è cambiato con il load: il bridge va agganciato solo ora.
            window = (JSObject) engine.executeScript("window");
            window.setMember("mermaidBridge", bridge);
            engine.executeScript("window.MermaidViewer.attachBridge()");
        } catch (Throwable t) {
            failEngine(I18n.t("renderer.viewerNotInitializedDetail", shortMessage(t)));
        }
    }

    /**
     * Richiede il rendering del codice specificato. Se un rendering è in corso,
     * la richiesta resta in attesa e sostituisce quelle precedenti in coda.
     */
    public void render(long requestId, String code, AppTheme theme) {
        Objects.requireNonNull(theme, "theme");
        Runnable start = null;
        synchronized (lock) {
            if (disposed || engineFailed || requestId <= latestRequestId) {
                return;
            }
            latestRequestId = requestId;
            pending = new RenderRequest(requestId, code == null ? "" : code, theme);
            clearWhenIdle = false;
            discardInflight = false;
            if (ready && !busy) {
                start = prepareStartLocked();
            }
        }
        if (start != null) {
            Platform.runLater(start);
        }
    }

    /**
     * Svuota l'anteprima e annulla l'eventuale rendering in corso.
     */
    public void clear() {
        boolean runNow = false;
        synchronized (lock) {
            if (disposed || engineFailed) {
                return;
            }
            pending = null;
            clearWhenIdle = true;
            if (busy) {
                discardInflight = true;
            } else if (ready) {
                clearWhenIdle = false;
                runNow = true;
            }
        }
        if (runNow) {
            runViewerCommand("window.MermaidViewer.clear()");
        }
    }

    public void zoomIn() {
        runViewerCommand("window.MermaidViewer.zoomIn()");
    }

    public void zoomOut() {
        runViewerCommand("window.MermaidViewer.zoomOut()");
    }

    public void fitToWindow() {
        runViewerCommand("window.MermaidViewer.fit()");
    }

    public void actualSize() {
        runViewerCommand("window.MermaidViewer.actualSize()");
    }

    public void exportPng(int scale) {
        if (!isUsable()) {
            notifyListener(() -> listener.onPngReady(null, I18n.t("renderer.previewNotReady")));
            return;
        }
        Platform.runLater(() -> {
            try {
                engine.executeScript("window.MermaidViewer.exportPng(" + scale + ")");
            } catch (Throwable t) {
                notifyListener(() -> listener.onPngReady(null,
                        I18n.t("renderer.pngExportError", shortMessage(t))));
            }
        });
    }

    public void exportSvg() {
        if (!isUsable()) {
            notifyListener(() -> listener.onSvgReady(null, I18n.t("renderer.previewNotReady")));
            return;
        }
        Platform.runLater(() -> {
            try {
                Object result = engine.executeScript("window.MermaidViewer.getSvgExport()");
                if (result instanceof String svg && !svg.isBlank()) {
                    notifyListener(() -> listener.onSvgReady(svg, null));
                } else {
                    notifyListener(() -> listener.onSvgReady(null, I18n.t("renderer.noDiagramToExport")));
                }
            } catch (Throwable t) {
                notifyListener(() -> listener.onSvgReady(null,
                        I18n.t("renderer.svgExportError", shortMessage(t))));
            }
        });
    }

    public void shutdown() {
        synchronized (lock) {
            if (disposed) {
                return;
            }
            disposed = true;
            pending = null;
        }
        try {
            Platform.runLater(() -> {
                try {
                    if (engine != null) {
                        engine.load("about:blank");
                    }
                } catch (Throwable ignored) {
                    // Chiusura in corso.
                }
                try {
                    Platform.exit();
                } catch (Throwable ignored) {
                    // Toolkit già terminato.
                }
            });
        } catch (Throwable ignored) {
            // JavaFX non era stato avviato.
        }
    }

    private boolean isUsable() {
        synchronized (lock) {
            return ready && !disposed && !engineFailed;
        }
    }

    private Runnable prepareStartLocked() {
        RenderRequest request = pending;
        if (request == null) {
            return null;
        }
        pending = null;
        busy = true;
        inflightId = request.requestId();
        return () -> startRenderOnFx(request);
    }

    private void startRenderOnFx(RenderRequest request) {
        try {
            window.setMember("mmdIncomingCode", request.code());
            window.setMember("mmdIncomingTheme", request.theme().mermaidTheme());
            window.setMember("mmdIncomingBg", request.theme().previewBackgroundHex());
            engine.executeScript("window.MermaidViewer.render(" + request.requestId()
                    + ", window.mmdIncomingCode, window.mmdIncomingTheme, window.mmdIncomingBg);"
                    + " window.mmdIncomingCode = null;");
        } catch (Throwable t) {
            finishInternal(request.requestId(), false, 0, 0, 0,
                    I18n.t("renderer.internalError", shortMessage(t)), 0);
        }
    }

    private void runViewerCommand(String script) {
        if (!isUsable()) {
            return;
        }
        Platform.runLater(() -> {
            try {
                engine.executeScript(script);
            } catch (Throwable ignored) {
                // Comandi di zoom su un'anteprima non ancora pronta non sono critici.
            }
        });
    }

    private void finishInternal(long id, boolean success, double width, double height,
                                long elapsedMs, String error, int errorLine) {
        Runnable next = null;
        boolean deliver = false;
        boolean runClear = false;
        synchronized (lock) {
            if (disposed || id != inflightId) {
                return;
            }
            busy = false;
            inflightId = -1;
            boolean discarded = discardInflight;
            discardInflight = false;

            if (pending != null) {
                next = prepareStartLocked();
            } else if (clearWhenIdle) {
                clearWhenIdle = false;
                runClear = true;
            } else if (!discarded && id == latestRequestId) {
                deliver = true;
            }
        }

        if (next != null) {
            Platform.runLater(next);
            return;
        }
        if (runClear) {
            runViewerCommand("window.MermaidViewer.clear()");
            return;
        }
        if (!deliver) {
            return;
        }

        if (success) {
            double w = width;
            double h = height;
            long elapsed = elapsedMs;
            notifyListener(() -> listener.onRenderSucceeded(id, w, h, elapsed));
        } else {
            String message = (error == null || error.isBlank())
                    ? I18n.t("renderer.unknownSyntaxError") : error;
            int line = Math.max(0, errorLine);
            notifyListener(() -> listener.onRenderFailed(id, message, line));
        }
    }

    private void failEngine(String message) {
        synchronized (lock) {
            if (engineFailed || disposed) {
                return;
            }
            engineFailed = true;
            pending = null;
            busy = false;
            inflightId = -1;
        }
        notifyListener(() -> listener.onRendererError(message));
    }

    private void notifyListener(Runnable action) {
        SwingUtilities.invokeLater(action);
    }

    private static String shortMessage(Throwable t) {
        String message = t.getMessage();
        return (message == null || message.isBlank()) ? t.getClass().getSimpleName() : message;
    }

    /**
     * Oggetto richiamato da JavaScript. I metodi pubblici sono visibili a WebEngine.
     */
    public final class Bridge {

        public void onViewerReady() {
            Runnable start = null;
            boolean runClear = false;
            synchronized (lock) {
                if (disposed || engineFailed || ready) {
                    return;
                }
                ready = true;
                if (pending != null && !busy) {
                    start = prepareStartLocked();
                } else if (clearWhenIdle && !busy) {
                    clearWhenIdle = false;
                    runClear = true;
                }
            }
            notifyListener(listener::onRendererReady);
            if (start != null) {
                // Non rieseguire JavaScript dentro la callback JS->Java: accoda sul thread FX.
                Platform.runLater(start);
            } else if (runClear) {
                runViewerCommand("window.MermaidViewer.clear()");
            }
        }

        public void onRenderSuccess(double id, double width, double height, double elapsedMs) {
            finishInternal((long) id, true, width, height, Math.round(elapsedMs), null, 0);
        }

        public void onRenderFailed(double id, String message, double line) {
            finishInternal((long) id, false, 0, 0, 0, message, (int) line);
        }

        public void onZoomChanged(double percent, boolean fitMode) {
            int value = (int) Math.round(percent);
            notifyListener(() -> listener.onZoomChanged(value, fitMode));
        }

        public void onPngResult(String dataUrl, String error) {
            byte[] bytes = null;
            String err = error;
            if (err == null || err.isBlank()) {
                err = null;
                String prefix = "data:image/png;base64,";
                if (dataUrl == null || !dataUrl.startsWith(prefix)) {
                    err = I18n.t("renderer.invalidPngResponse");
                } else {
                    try {
                        bytes = Base64.getDecoder().decode(dataUrl.substring(prefix.length()));
                    } catch (IllegalArgumentException ex) {
                        err = I18n.t("renderer.pngDecodeError");
                    }
                }
            }
            final byte[] result = bytes;
            final String failure = err;
            notifyListener(() -> listener.onPngReady(result, failure));
        }
    }
}
