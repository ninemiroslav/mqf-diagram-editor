package io.github.ninemiroslav.mqfdiagrameditor.guide;

import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog.Category;
import io.github.ninemiroslav.mqfdiagrameditor.guide.GuideCatalog.Topic;
import io.github.ninemiroslav.mqfdiagrameditor.i18n.I18n;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuideCatalogTest {

    @Test
    void catalogCoversAllCategoriesAndMainDiagramTypes() {
        assertTrue(GuideCatalog.topics().size() >= 18);
        Set<String> ids = new HashSet<>();
        for (Category category : GuideCatalog.CATEGORIES) {
            assertFalse(GuideCatalog.inCategory(category).isEmpty(), "Categoria vuota: " + category.key());
        }
        for (Topic topic : GuideCatalog.topics()) {
            assertTrue(ids.add(topic.id()), "ID duplicato: " + topic.id());
            assertTrue(GuideCatalog.CATEGORIES.contains(topic.category()));
            assertFalse(topic.code().isBlank());
            assertTrue(topic.docsUrl().startsWith("https://mermaid.js.org/"));
            for (String related : topic.related()) {
                assertTrue(GuideCatalog.find(related).isPresent(),
                        "Argomento correlato inesistente: " + related + " in " + topic.id());
            }
        }
        Set<String> required = Set.of("overview", "flowchart", "sequence", "class", "state", "er",
                "gantt", "pie", "mindmap", "timeline", "gitgraph", "journey", "quadrant",
                "xychart", "sankey", "block", "structure", "styling");
        assertTrue(ids.containsAll(required));
    }

    @Test
    void diagramTriggersAreUniqueAndNonBlank() {
        Set<String> triggers = new HashSet<>();
        for (Topic topic : GuideCatalog.diagramSnippets()) {
            assertFalse(topic.trigger().isBlank(), "Trigger vuoto per " + topic.id());
            assertTrue(triggers.add(topic.trigger()), "Trigger duplicato: " + topic.trigger());
        }
        assertTrue(triggers.containsAll(List.of("flow", "seq", "class", "state", "er", "gantt", "pie")));
    }

    @Test
    void everyTopicIsLocalizedInBothLanguages() {
        LocaleGuard guard = new LocaleGuard();
        try {
            for (var locale : List.of(I18n.ENGLISH, I18n.ITALIAN)) {
                I18n.setLocale(locale);
                for (Category category : GuideCatalog.CATEGORIES) {
                    assertFalse(I18n.t(category.key()).isBlank());
                }
                for (Topic topic : GuideCatalog.topics()) {
                    assertFalse(I18n.t(topic.titleKey()).isBlank(), topic.titleKey());
                    assertFalse(I18n.t(topic.tipKey()).isBlank(), topic.tipKey());
                    assertFalse(I18n.t(topic.bodyKey()).isBlank(), topic.bodyKey());
                }
            }
        } finally {
            guard.restore();
        }
    }

    @Test
    void topicsAreGroupedInTheDeclaredCategories() {
        int total = 0;
        for (Category category : GuideCatalog.CATEGORIES) {
            total += GuideCatalog.inCategory(category).size();
        }
        assertEquals(GuideCatalog.topics().size(), total);
    }

    private static final class LocaleGuard {
        private final java.util.Locale previous = I18n.locale();

        void restore() {
            I18n.setLocale(previous);
        }
    }
}
