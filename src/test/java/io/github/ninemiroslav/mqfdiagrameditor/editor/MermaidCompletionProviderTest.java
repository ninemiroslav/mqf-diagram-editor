package io.github.ninemiroslav.mqfdiagrameditor.editor;

import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import org.fife.ui.autocomplete.BasicCompletion;
import org.fife.ui.autocomplete.Completion;
import org.fife.ui.autocomplete.ShorthandCompletion;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MermaidCompletionProviderTest {

    @Test
    void emptyPrefixAtLineStartOffersDiagramSnippets() throws Exception {
        onEdt(() -> {
            MermaidCompletionProvider provider = new MermaidCompletionProvider();
            RSyntaxTextArea area = areaWith("");
            List<Completion> completions = completions(provider, area);
            ShorthandCompletion flow = (ShorthandCompletion) find(completions, "flow");
            assertNotNull(flow, "Manca lo snippet 'flow'");
            assertTrue(flow.getReplacementText().startsWith("flowchart TD"));
            assertTrue(flow.toString().contains("Flowchart") || flow.toString().contains("Diagramma di flusso"));
        });
    }

    @Test
    void prefixFiltersAcrossSnippetsKeywordsAndShapes() throws Exception {
        onEdt(() -> {
            I18n.setLocale(I18n.ENGLISH);
            MermaidCompletionProvider provider = new MermaidCompletionProvider();

            Completion subgraph = find(completions(provider, areaWith("sub")), "subgraph");
            assertNotNull(subgraph, "Manca lo snippet 'subgraph'");
            assertTrue(subgraph instanceof ShorthandCompletion);
            assertTrue(subgraph.toString().contains("Subgraph"));

            Completion diamond = find(completions(provider, areaWith("diamond")), "diamond");
            assertNotNull(diamond, "Manca il template forma 'diamond'");
            assertEquals("N{Label}", ((ShorthandCompletion) diamond).getReplacementText());

            Completion alt = find(completions(provider, areaWith("sequenceDiagram\n    alt")), "alt");
            assertNotNull(alt, "Manca la parola chiave 'alt'");
            assertTrue(alt instanceof BasicCompletion);
            assertEquals("alt", ((BasicCompletion) alt).getReplacementText());
        });
    }

    @Test
    void emptyPrefixInsideLineOffersKeywordsSnippetsAndShapes() throws Exception {
        onEdt(() -> {
            MermaidCompletionProvider provider = new MermaidCompletionProvider();
            List<Completion> completions = completions(provider, areaWith("flowchart TD\n    A --> "));
            assertNotNull(find(completions, "end"));
            assertNotNull(find(completions, "rectangle"));
            assertNotNull(find(completions, "classDef"));
        });
    }

    @Test
    void noCompletionsInsideCommentsOrStrings() throws Exception {
        onEdt(() -> {
            MermaidCompletionProvider provider = new MermaidCompletionProvider();
            assertTrue(completions(provider, areaWith("%% flow")).isEmpty());
            assertTrue(completions(provider, areaWith("flowchart TD\n    A[foo] --> B %% flow")).isEmpty());
            assertTrue(completions(provider, areaWith("flowchart TD\n    A[\"flo")).isEmpty());
            assertTrue(completions(provider, areaWith("%%{init: {'theme': 'dark'}}%%")).isEmpty());
        });
    }

    @Test
    void descriptionsFollowCurrentLanguage() throws Exception {
        java.util.Locale previous = I18n.locale();
        try {
            onEdt(() -> {
                MermaidCompletionProvider provider = new MermaidCompletionProvider();
                I18n.setLocale(I18n.ITALIAN);
                provider.reload();
                Completion it = find(completions(provider, areaWith("flow")), "flow");
                assertNotNull(it);
                assertTrue(it.toString().contains("Diagramma di flusso"));

                I18n.setLocale(I18n.ENGLISH);
                provider.reload();
                Completion en = find(completions(provider, areaWith("flow")), "flow");
                assertNotNull(en);
                assertTrue(en.toString().contains("Flowchart"));
            });
        } finally {
            I18n.setLocale(previous);
        }
    }

    private static RSyntaxTextArea areaWith(String text) {
        RSyntaxTextArea area = new RSyntaxTextArea(text);
        area.setCaretPosition(text.length());
        return area;
    }

    private static List<Completion> completions(MermaidCompletionProvider provider, RSyntaxTextArea area) {
        List<Completion> result = provider.getCompletions(area);
        return result == null ? List.of() : result;
    }

    private static Completion find(List<Completion> completions, String inputText) {
        for (Completion completion : completions) {
            if (inputText.equals(completion.getInputText())) {
                return completion;
            }
        }
        return null;
    }

    private static void onEdt(Runnable action) throws Exception {
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof Error error) {
                throw error;
            }
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw ex;
        }
    }
}
