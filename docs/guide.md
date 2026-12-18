# Mermaid Guide — Mqf Diagram Editor

**English** | [Italiano](guide.it.md) · [README](../README.md)

> This is the textual version of the guide built into the application. Open **Help → Mermaid language guide** (or press **F1** in the app) for the interactive version with search, clickable cross-links, syntax-highlighted examples and one-click **Copy** / **Insert into editor**.

## Contents

- **Getting started**
  - [Introduction to Mermaid](#overview)
  - [Subgraphs and direction](#structure)
- **Diagram types**
  - [Flowchart](#flowchart)
  - [Sequence diagram](#sequence)
  - [Class diagram](#class)
  - [State diagram](#state)
  - [Entity-relationship diagram (ER)](#er)
  - [Gantt](#gantt)
  - [Pie chart](#pie)
  - [Mindmap](#mindmap)
  - [Timeline](#timeline)
  - [Git graph (gitGraph)](#gitgraph)
  - [User journey](#journey)
  - [Quadrant chart](#quadrant)
  - [XY chart](#xychart)
  - [Sankey diagram](#sankey)
  - [Block diagram](#block)
- **Structure & styling**
  - [Styling, themes and comments](#styling)

## Getting started

<a id="overview"></a>

### Introduction to Mermaid

Mermaid turns text into diagrams. The first line declares the diagram type (for example `flowchart TD`); the following lines describe nodes and links.

- Comments start with `%%`.
- Labels can be quoted to include spaces or special characters.
- Indentation is only cosmetic: Mermaid ignores leading spaces and blank lines.

In the editor press **Ctrl+Space** for autocomplete and **F1** to reopen this guide.

```mermaid
flowchart LR
    A[Text] --> B{Diagram}
    B --> C([Output])
```

**See also:** [Flowchart](#flowchart) · [Subgraphs and direction](#structure) · [Styling, themes and comments](#styling)

[Official Mermaid documentation](https://mermaid.js.org/intro/)

<a id="structure"></a>

### Subgraphs and direction

Subgraphs group related nodes inside a box.

- `subgraph id [Title]` opens the group, `end` closes it.
- `direction TB` (or `LR`, `RL`, `BT`) sets the internal direction.
- Nodes inside the subgraph can link to external nodes.

```mermaid
flowchart LR
    subgraph Frontend
        direction TB
        A[Editor] --> B[Preview]
    end
    B --> C[(Storage)]
```

**See also:** [Flowchart](#flowchart) · [Styling, themes and comments](#styling)

[Official Mermaid documentation](https://mermaid.js.org/syntax/flowchart.html#subgraphs)

## Diagram types

<a id="flowchart"></a>

### Flowchart

The most common diagram: declare the direction with `flowchart TD` (top-down), `LR` (left-right), `BT` or `RL`.

- Shapes: `A[Text]`, `B{Decision}`, `C([Stadium])`, `D((Circle))`, `E[(Database)]`.
- Arrows: `-->`, `---`, `-.->`, `==>`; label with `-->|text|`.
- Subgraphs and styling are covered in their own sections.

```mermaid
flowchart TD
    A([Start]) --> B[Read input]
    B --> C{Valid?}
    C -- Yes --> D[Process]
    C -- No --> E[Show error]
    E --> B
    D --> F([Done])
```

**See also:** [Introduction to Mermaid](#overview) · [Subgraphs and direction](#structure) · [Styling, themes and comments](#styling) · [Sequence diagram](#sequence)

[Official Mermaid documentation](https://mermaid.js.org/syntax/flowchart.html)

<a id="sequence"></a>

### Sequence diagram

Shows messages exchanged over time between participants.

- Declare `participant` or `actor` with an alias: `participant A as App`.
- Arrows: `->>` (solid), `-->>` (dashed), `->`, `-->`.
- Blocks: `alt`/`else`/`end`, `loop`, `opt`, `par`, `Note`.
- `autonumber` numbers messages; `activate`/`deactivate` show activation bars.

```mermaid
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
```

**See also:** [Flowchart](#flowchart) · [Class diagram](#class) · [State diagram](#state)

[Official Mermaid documentation](https://mermaid.js.org/syntax/sequenceDiagram.html)

<a id="class"></a>

### Class diagram

Describes object-oriented classes and relationships.

- Members: `+` public, `-` private, `#` protected, `~` package.
- Relations: `<|--` inheritance, `*--` composition, `o--` aggregation, `-->` association, `..>` dependency.
- Labels and cardinality: `A "1" --> "*" B : contains`.

```mermaid
classDiagram
    class Animal {
      +String name
      +eat()
    }
    class Dog {
      +bark()
    }
    Animal <|-- Dog : extends
```

**See also:** [Sequence diagram](#sequence) · [State diagram](#state) · [Entity-relationship diagram (ER)](#er)

[Official Mermaid documentation](https://mermaid.js.org/syntax/classDiagram.html)

<a id="state"></a>

### State diagram

Represents a state machine with `stateDiagram-v2`.

- `[*]` marks the start or end state.
- Transitions are `A --> B : label`.
- Composite states use `state Name { ... }`; notes use `note right of Name : text`.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Loading : start
    Loading --> Ready : success
    Loading --> Error : failure
    Error --> Idle : retry
    Ready --> [*]
```

**See also:** [Flowchart](#flowchart) · [Sequence diagram](#sequence)

[Official Mermaid documentation](https://mermaid.js.org/syntax/stateDiagram.html)

<a id="er"></a>

### Entity-relationship diagram (ER)

Models a database with entities, attributes and relationships.

- Relations: `||--o{` one-to-many, `}o--||` many-to-one, `||--|{` one-or-more.
- Solid lines for identifying relationships, dashed (`..`) for non-identifying ones.
- Attributes are listed inside the `ENTITY { type name PK }` block.

```mermaid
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
```

**See also:** [Class diagram](#class) · [Flowchart](#flowchart)

[Official Mermaid documentation](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)

<a id="gantt"></a>

### Gantt

Schedules tasks over time with `gantt`.

- `dateFormat` and `axisFormat` control dates and axes.
- Task states: `done`, `active`, `crit`, `milestone`.
- Dependencies: `after a1`; duration in days: `5d`.
- `section` groups tasks; `excludes` skips days.

```mermaid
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
```

**See also:** [Timeline](#timeline) · [User journey](#journey)

[Official Mermaid documentation](https://mermaid.js.org/syntax/gantt.html)

<a id="pie"></a>

### Pie chart

Creates a pie chart with `pie`.

- `pie showData` shows values next to labels.
- Each slice is `"Label" : value`; values are proportional and need not add up to 100.
- `title` adds the chart title.

```mermaid
pie showData
    title Browser share
    "Chrome" : 65
    "Firefox" : 20
    "Other" : 15
```

**See also:** [Quadrant chart](#quadrant) · [XY chart](#xychart)

[Official Mermaid documentation](https://mermaid.js.org/syntax/pie.html)

<a id="mindmap"></a>

### Mindmap

A `mindmap` uses indentation to build the hierarchy.

- The root can have a shape: `root((Title))`.
- Children are more indented lines; each level can use shapes: `[Text]`, `(Text)`, `{{Text}}`.
- No arrows are needed: structure comes from indentation.

```mermaid
mindmap
  root((Project))
    Editor
      Syntax
      Shortcuts
    Preview
      Zoom
      Themes
```

**See also:** [Timeline](#timeline) · [Flowchart](#flowchart)

[Official Mermaid documentation](https://mermaid.js.org/syntax/mindmap.html)

<a id="timeline"></a>

### Timeline

Shows events along a timeline with `timeline`.

- Each line is `period : event`; separate multiple events with `:`.
- `title` and `section` organise the content.

```mermaid
timeline
    title Release history
    2024 : First prototype
    2025 : Beta release
    2026 : Version 1.0
```

**See also:** [Gantt](#gantt) · [User journey](#journey)

[Official Mermaid documentation](https://mermaid.js.org/syntax/timeline.html)

<a id="gitgraph"></a>

### Git graph (gitGraph)

Visualises a Git repository history with `gitGraph`.

- `commit` adds a commit (optionally with `id` or `tag`).
- `branch name` creates and checks out a branch; `checkout name` switches branch.
- `merge name` merges a branch; `cherry-pick id` applies a single commit.

```mermaid
gitGraph
    commit id: "init"
    branch feature
    checkout feature
    commit id: "editor"
    commit id: "export"
    checkout main
    merge feature
```

**See also:** [Timeline](#timeline)

[Official Mermaid documentation](https://mermaid.js.org/syntax/gitgraph.html)

<a id="journey"></a>

### User journey

Describes a user experience with `journey`.

- `section` groups stages.
- Each task is `Task: score: actor` with a score from 1 to 5.
- Useful for mapping experiences and pain points.

```mermaid
journey
    title Daily workflow
    section Morning
      Open app: 5: User
      Write diagram: 4: User
    section Evening
      Export SVG: 5: User
```

**See also:** [Timeline](#timeline) · [Gantt](#gantt)

[Official Mermaid documentation](https://mermaid.js.org/syntax/userJourney.html)

<a id="quadrant"></a>

### Quadrant chart

Compares items on two axes with `quadrantChart`.

- `x-axis` and `y-axis` define the extremes with `-->`.
- `quadrant-1` … `quadrant-4` name the quadrants (clockwise from top-right).
- Points are `Name: [x, y]` with values between 0 and 1.

```mermaid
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
```

**See also:** [Pie chart](#pie) · [XY chart](#xychart)

[Official Mermaid documentation](https://mermaid.js.org/syntax/quadrantChart.html)

<a id="xychart"></a>

### XY chart

Draws bar or line charts with `xychart-beta`.

- `x-axis` accepts categories `[a, b, c]` or a range.
- `y-axis "Title" min --> max` defines scale and title.
- `bar [...]` and `line [...]` add series.

```mermaid
xychart-beta
    title "Performance"
    x-axis [flowchart, sequence, class]
    y-axis "Time (ms)" 0 --> 150
    bar [85, 80, 90]
    line [85, 80, 90]
```

**See also:** [Quadrant chart](#quadrant) · [Pie chart](#pie)

[Official Mermaid documentation](https://mermaid.js.org/syntax/xyChart.html)

<a id="sankey"></a>

### Sankey diagram

Shows flows with `sankey-beta`.

- Each row is `source,target,value`.
- The first row may be empty or contain CSV headers.
- Numeric values determine flow thickness.

```mermaid
sankey-beta

A,B,10
B,C,6
B,D,4
```

**See also:** [Flowchart](#flowchart) · [Block diagram](#block)

[Official Mermaid documentation](https://mermaid.js.org/syntax/sankey.html)

<a id="block"></a>

### Block diagram

Arranges blocks on a grid with `block-beta`.

- `columns N` sets the number of columns.
- A labelled block is declared as `a["Text"]`.
- Blocks can be linked with arrows like a flowchart.

```mermaid
block-beta
  columns 3
  a["Editor"] b["Preview"] c["Export"]
```

**See also:** [Flowchart](#flowchart) · [Sankey diagram](#sankey)

[Official Mermaid documentation](https://mermaid.js.org/syntax/block.html)

## Structure & styling

<a id="styling"></a>

### Styling, themes and comments

Customise colours and themes.

- `classDef name fill:...,stroke:...;` defines a style class and `class Node name;` assigns it.
- `style Node fill:...;` applies inline styles; `linkStyle 0 stroke:...;` styles link index 0.
- `%%{init: {'theme': 'dark'}}%%` sets global options; the app manages the theme here.
- Comments start with `%%`.

```mermaid
%%{init: {'theme': 'default'}}%%
flowchart TD
    A[Start] --> B[End]
    classDef accent fill:#ede9fe,stroke:#6c5ce7,color:#2e1065;
    class A accent;
    style B stroke:#16a34a,stroke-width:2px;
    linkStyle 0 stroke:#6c5ce7,stroke-width:2px;
```

**See also:** [Flowchart](#flowchart) · [Subgraphs and direction](#structure)

[Official Mermaid documentation](https://mermaid.js.org/syntax/flowchart.html#styling-and-classes)
