package io.github.ninemiroslav.mqfdiagrameditor.guide;

import java.util.List;
import java.util.Optional;

/**
 * Catalogo condiviso di argomenti della guida e snippet di autocompletamento.
 * I testi localizzati sono nei bundle i18n (guide.&lt;id&gt;.title/.tip/.body).
 */
public final class GuideCatalog {

    public record Category(String key) {
    }

    public record Topic(String id, Category category, String trigger, String code,
                        List<String> related, String docsUrl) {
        public Topic {
            code = code == null ? "" : code.strip();
            related = related == null ? List.of() : List.copyOf(related);
        }

        public String titleKey() {
            return "guide." + id + ".title";
        }

        public String tipKey() {
            return "guide." + id + ".tip";
        }

        public String bodyKey() {
            return "guide." + id + ".body";
        }
    }

    public static final Category BASICS = new Category("guide.category.basics");
    public static final Category DIAGRAMS = new Category("guide.category.diagrams");
    public static final Category STYLING = new Category("guide.category.styling");

    public static final List<Category> CATEGORIES = List.of(BASICS, DIAGRAMS, STYLING);

    private static final List<Topic> TOPICS = List.of(
            new Topic("overview", BASICS, null,
                    """
                flowchart LR
                    A[Text] --> B{Diagram}
                    B --> C([Output])
                """,
                    List.of("flowchart", "structure", "styling"),
                    "https://mermaid.js.org/intro/"),
            new Topic("flowchart", DIAGRAMS, "flow",
                    """
                flowchart TD
                    A([Start]) --> B[Read input]
                    B --> C{Valid?}
                    C -- Yes --> D[Process]
                    C -- No --> E[Show error]
                    E --> B
                    D --> F([Done])
                """,
                    List.of("overview", "structure", "styling", "sequence"),
                    "https://mermaid.js.org/syntax/flowchart.html"),
            new Topic("sequence", DIAGRAMS, "seq",
                    """
                sequenceDiagram
                    autonumber
                    actor U as User
                    participant A as App
                    participant S as Service
                    U->>A: Request
                    A->>S: Call API
                    alt Success
                        S-->>A: Data
                        A-->>U: Show result
                    else Failure
                        S-->>A: Error
                        A-->>U: Show error
                    end
                """,
                    List.of("flowchart", "class", "state"),
                    "https://mermaid.js.org/syntax/sequenceDiagram.html"),
            new Topic("class", DIAGRAMS, "class",
                    """
                classDiagram
                    class Animal {
                      +String name
                      +eat()
                    }
                    class Dog {
                      +bark()
                    }
                    Animal <|-- Dog : extends
                """,
                    List.of("sequence", "state", "er"),
                    "https://mermaid.js.org/syntax/classDiagram.html"),
            new Topic("state", DIAGRAMS, "state",
                    """
                stateDiagram-v2
                    [*] --> Idle
                    Idle --> Loading : start
                    Loading --> Ready : success
                    Loading --> Error : failure
                    Error --> Idle : retry
                    Ready --> [*]
                """,
                    List.of("flowchart", "sequence"),
                    "https://mermaid.js.org/syntax/stateDiagram.html"),
            new Topic("er", DIAGRAMS, "er",
                    """
                erDiagram
                    CUSTOMER ||--o{ ORDER : places
                    ORDER ||--|{ LINE_ITEM : contains
                    CUSTOMER {
                        int id PK
                        string name
                    }
                    ORDER {
                        int id PK
                        date created
                    }
                """,
                    List.of("class", "flowchart"),
                    "https://mermaid.js.org/syntax/entityRelationshipDiagram.html"),
            new Topic("gantt", DIAGRAMS, "gantt",
                    """
                gantt
                    title Project plan
                    dateFormat YYYY-MM-DD
                    axisFormat %d/%m
                    section Design
                    Requirements :done, a1, 2026-01-05, 4d
                    Prototype    :active, a2, after a1, 5d
                    section Release
                    Testing      :a3, after a2, 4d
                    Launch       :milestone, m1, after a3, 0d
                """,
                    List.of("timeline", "journey"),
                    "https://mermaid.js.org/syntax/gantt.html"),
            new Topic("pie", DIAGRAMS, "pie",
                    """
                pie showData
                    title Browser share
                    "Chrome" : 65
                    "Firefox" : 20
                    "Other" : 15
                """,
                    List.of("quadrant", "xychart"),
                    "https://mermaid.js.org/syntax/pie.html"),
            new Topic("mindmap", DIAGRAMS, "mind",
                    """
                mindmap
                  root((Project))
                    Editor
                      Syntax
                      Shortcuts
                    Preview
                      Zoom
                      Themes
                """,
                    List.of("timeline", "flowchart"),
                    "https://mermaid.js.org/syntax/mindmap.html"),
            new Topic("timeline", DIAGRAMS, "timeline",
                    """
                timeline
                    title Release history
                    2024 : First prototype
                    2025 : Beta release
                    2026 : Version 1.0
                """,
                    List.of("gantt", "journey"),
                    "https://mermaid.js.org/syntax/timeline.html"),
            new Topic("gitgraph", DIAGRAMS, "git",
                    """
                gitGraph
                    commit id: "init"
                    branch feature
                    checkout feature
                    commit id: "editor"
                    commit id: "export"
                    checkout main
                    merge feature
                """,
                    List.of("timeline"),
                    "https://mermaid.js.org/syntax/gitgraph.html"),
            new Topic("journey", DIAGRAMS, "journey",
                    """
                journey
                    title Daily workflow
                    section Morning
                      Open app: 5: User
                      Write diagram: 4: User
                    section Evening
                      Export SVG: 5: User
                """,
                    List.of("timeline", "gantt"),
                    "https://mermaid.js.org/syntax/userJourney.html"),
            new Topic("quadrant", DIAGRAMS, "quadrant",
                    """
                quadrantChart
                    title Priorities
                    x-axis Low effort --> High effort
                    y-axis Low impact --> High impact
                    quadrant-1 Plan
                    quadrant-2 Quick wins
                    quadrant-3 Skip
                    quadrant-4 Avoid
                    Preview: [0.3, 0.8]
                    Export: [0.45, 0.7]
                """,
                    List.of("pie", "xychart"),
                    "https://mermaid.js.org/syntax/quadrantChart.html"),
            new Topic("xychart", DIAGRAMS, "xychart",
                    """
                xychart-beta
                    title "Performance"
                    x-axis [flowchart, sequence, class]
                    y-axis "Time (ms)" 0 --> 150
                    bar [85, 80, 90]
                    line [85, 80, 90]
                """,
                    List.of("quadrant", "pie"),
                    "https://mermaid.js.org/syntax/xyChart.html"),
            new Topic("sankey", DIAGRAMS, "sankey",
                    """
                sankey-beta

                A,B,10
                B,C,6
                B,D,4
                """,
                    List.of("flowchart", "block"),
                    "https://mermaid.js.org/syntax/sankey.html"),
            new Topic("block", DIAGRAMS, "block",
                    """
                block-beta
                  columns 3
                  a["Editor"] b["Preview"] c["Export"]
                """,
                    List.of("flowchart", "sankey"),
                    "https://mermaid.js.org/syntax/block.html"),
            new Topic("structure", BASICS, null,
                    """
                flowchart LR
                    subgraph Frontend
                        direction TB
                        A[Editor] --> B[Preview]
                    end
                    B --> C[(Storage)]
                """,
                    List.of("flowchart", "styling"),
                    "https://mermaid.js.org/syntax/flowchart.html#subgraphs"),
            new Topic("styling", STYLING, null,
                    """
                %%{init: {'theme': 'default'}}%%
                flowchart TD
                    A[Start] --> B[End]
                    classDef accent fill:#ede9fe,stroke:#6c5ce7,color:#2e1065;
                    class A accent;
                    style B stroke:#16a34a,stroke-width:2px;
                    linkStyle 0 stroke:#6c5ce7,stroke-width:2px;
                """,
                    List.of("flowchart", "structure"),
                    "https://mermaid.js.org/syntax/flowchart.html#styling-and-classes")
    );

    private GuideCatalog() {
    }

    public static List<Topic> topics() {
        return TOPICS;
    }

    public static Optional<Topic> find(String id) {
        return TOPICS.stream().filter(t -> t.id().equals(id)).findFirst();
    }

    public static List<Topic> inCategory(Category category) {
        return TOPICS.stream().filter(t -> t.category().equals(category)).toList();
    }

    public static List<Topic> diagramSnippets() {
        return TOPICS.stream().filter(t -> t.trigger() != null).toList();
    }
}
