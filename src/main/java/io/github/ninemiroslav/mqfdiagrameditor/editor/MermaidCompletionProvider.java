package io.github.ninemiroslav.mqfdiagrameditor.editor;

import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import org.fife.ui.autocomplete.BasicCompletion;
import org.fife.ui.autocomplete.Completion;
import org.fife.ui.autocomplete.DefaultCompletionProvider;
import org.fife.ui.autocomplete.ShorthandCompletion;

import javax.swing.text.JTextComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Provider di autocompletamento per Mermaid: scheletri di diagramma, parole
 * chiave strutturali, snippet di stile e template di forme nodo.
 */
public final class MermaidCompletionProvider extends DefaultCompletionProvider {

    private static final String[] KEYWORDS = {
            "end", "direction", "participant", "actor", "autonumber",
            "activate", "deactivate", "loop", "alt", "else", "opt", "par", "and",
            "critical", "break", "rect", "box", "create", "destroy",
            "title", "section", "dateFormat", "axisFormat", "excludes", "todayMarker",
            "showData", "click", "commit", "branch", "checkout", "merge", "cherry-pick"
    };

    private static final String[][] EXTRA_SNIPPETS = {
            {"subgraph", "subgraph group [Title]\n    A --> B\nend"},
            {"classDef", "classDef accent fill:#ede9fe,stroke:#6c5ce7,color:#2e1065;"},
            {"style", "style A fill:#ede9fe,stroke:#6c5ce7,color:#2e1065;"},
            {"linkStyle", "linkStyle 0 stroke:#6c5ce7,stroke-width:2px;"},
            {"comment", "%% comment"},
            {"directive", "%%{init: {'theme': 'default'}}%%"},
            {"note", "Note right of A: text"}
    };

    private static final String[][] SHAPES = {
            {"rectangle", "N[Label]"},
            {"round", "N(Label)"},
            {"stadium", "N([Label])"},
            {"subroutine", "N[[Label]]"},
            {"cylinder", "N[(Label)]"},
            {"circle", "N((Label))"},
            {"diamond", "N{Label}"},
            {"hexagon", "N{{Label}}"},
            {"flag", "N>Label]"}
    };

    private final List<Completion> diagramCompletions = new ArrayList<>();
    private final List<Completion> bodyCompletions = new ArrayList<>();

    public MermaidCompletionProvider() {
        // Attivazione automatica dopo lettere; niente attivazione dopo soli spazi o simboli.
        setAutoActivationRules(true, null);
        reload();
    }

    /**
     * Ricostruisce le descrizioni localizzate (da richiamare al cambio lingua).
     */
    public void reload() {
        diagramCompletions.clear();
        bodyCompletions.clear();

        for (GuideCatalog.Topic topic : GuideCatalog.diagramSnippets()) {
            diagramCompletions.add(new ShorthandCompletion(this, topic.trigger(), topic.code(),
                    I18n.t(topic.titleKey()), I18n.t(topic.tipKey())));
        }
        for (String[] snippet : EXTRA_SNIPPETS) {
            String trigger = snippet[0];
            bodyCompletions.add(new ShorthandCompletion(this, trigger, snippet[1],
                    I18n.t("completion.snippet." + trigger + ".name"),
                    I18n.t("completion.snippet." + trigger + ".desc")));
        }
        for (String[] shape : SHAPES) {
            String trigger = shape[0];
            bodyCompletions.add(new ShorthandCompletion(this, trigger, shape[1],
                    I18n.t("completion.shape." + trigger + ".name"),
                    I18n.t("completion.shape." + trigger + ".desc")));
        }
        for (String keyword : KEYWORDS) {
            bodyCompletions.add(new BasicCompletion(this, keyword, null,
                    I18n.t("completion.keyword." + keyword + ".desc")));
        }
    }

    @Override
    protected List<Completion> getCompletionsImpl(JTextComponent tc) {
        if (insideCommentOrString(tc)) {
            return new ArrayList<>();
        }
        String entered = getAlreadyEnteredText(tc);
        String prefix = entered == null ? "" : entered.toLowerCase(Locale.ROOT);
        boolean lineStart = isAtLineStart(tc);

        List<Completion> candidates;
        if (!prefix.isEmpty()) {
            candidates = new ArrayList<>(diagramCompletions.size() + bodyCompletions.size());
            candidates.addAll(diagramCompletions);
            candidates.addAll(bodyCompletions);
        } else if (lineStart) {
            candidates = diagramCompletions;
        } else {
            candidates = bodyCompletions;
        }

        List<Completion> result = new ArrayList<>();
        for (Completion completion : candidates) {
            String input = completion.getInputText();
            if (input == null) {
                continue;
            }
            if (prefix.isEmpty() || input.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                result.add(completion);
            }
        }
        return result;
    }

    @Override
    public boolean isAutoActivateOkay(JTextComponent tc) {
        return !insideCommentOrString(tc) && super.isAutoActivateOkay(tc);
    }

    private static boolean isAtLineStart(JTextComponent tc) {
        String prefix = textBeforeCaretOnLine(tc);
        return prefix == null || prefix.trim().isEmpty();
    }

    private static boolean insideCommentOrString(JTextComponent tc) {
        String prefix = textBeforeCaretOnLine(tc);
        if (prefix == null) {
            return false;
        }
        boolean inString = false;
        for (int i = 0; i < prefix.length(); i++) {
            char c = prefix.charAt(i);
            if (c == '"') {
                inString = !inString;
            } else if (!inString && c == '%' && i + 1 < prefix.length() && prefix.charAt(i + 1) == '%') {
                return true;
            }
        }
        return inString;
    }

    private static String textBeforeCaretOnLine(JTextComponent tc) {
        try {
            int caret = tc.getCaretPosition();
            if (caret <= 0) {
                return "";
            }
            String all = tc.getText();
            int lineStart = all.lastIndexOf('\n', caret - 1) + 1;
            return all.substring(lineStart, caret);
        } catch (RuntimeException ex) {
            return null;
        }
    }
}
