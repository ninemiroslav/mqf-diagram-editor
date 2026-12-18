# Guida a Mermaid — Mqf Diagram Editor

**Italiano** | [English](guide.md) · [README](../README.it.md)

> Questa è la versione testuale della guida integrata nell'applicazione. Apri **Aiuto → Guida al linguaggio Mermaid** (oppure premi **F1** nell'app) per la versione interattiva con ricerca, collegamenti ipertestuali, esempi colorati e pulsanti **Copia** / **Inserisci nell'editor**.

## Indice

- **Primi passi**
  - [Introduzione a Mermaid](#overview)
  - [Sottografi e direzione](#structure)
- **Tipi di diagramma**
  - [Diagramma di flusso (flowchart)](#flowchart)
  - [Diagramma di sequenza](#sequence)
  - [Diagramma delle classi](#class)
  - [Diagramma degli stati](#state)
  - [Diagramma entità-relazione (ER)](#er)
  - [Gantt](#gantt)
  - [Grafico a torta](#pie)
  - [Mappa mentale (mindmap)](#mindmap)
  - [Linea del tempo (timeline)](#timeline)
  - [Grafo Git (gitGraph)](#gitgraph)
  - [Percorso utente (journey)](#journey)
  - [Grafico a quadranti](#quadrant)
  - [Grafico XY (xychart)](#xychart)
  - [Diagramma di Sankey](#sankey)
  - [Diagramma a blocchi (block)](#block)
- **Struttura e stile**
  - [Stili, temi e commenti](#styling)

## Primi passi

<a id="overview"></a>

### Introduzione a Mermaid

Mermaid trasforma testo in diagrammi. La prima riga dichiara il tipo di diagramma (per esempio `flowchart TD`), le righe successive descrivono nodi e collegamenti.

- I commenti iniziano con `%%`.
- Le etichette possono essere tra virgolette per includere spazi o caratteri speciali.
- Il rientro è solo cosmetico: Mermaid ignora spazi iniziali e righe vuote.

Nell'editor premi **Ctrl+Spazio** per l'autocompletamento e **F1** per riaprire questa guida.

```mermaid
flowchart LR
    A[Text] --> B{Diagram}
    B --> C([Output])
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Sottografi e direzione](#structure) · [Stili, temi e commenti](#styling)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/intro/)

<a id="structure"></a>

### Sottografi e direzione

I sottografi raggruppano nodi correlati in un riquadro.

- `subgraph id [Titolo]` apre il gruppo, `end` lo chiude.
- `direction TB` (o `LR`, `RL`, `BT`) imposta la direzione interna.
- I nodi del sottografo possono essere collegati a nodi esterni.

```mermaid
flowchart LR
    subgraph Frontend
        direction TB
        A[Editor] --> B[Preview]
    end
    B --> C[(Storage)]
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Stili, temi e commenti](#styling)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/flowchart.html#subgraphs)

## Tipi di diagramma

<a id="flowchart"></a>

### Diagramma di flusso (flowchart)

Il diagramma più usato: dichiara la direzione con `flowchart TD` (dall'alto), `LR` (sinistra-destra), `BT` o `RL`.

- Forme: `A[Testo]`, `B{Decisione}`, `C([Stadio])`, `D((Cerchio))`, `E[(Database)]`.
- Frecce: `-->`, `---`, `-.->`, `==>`; etichetta con `-->|testo|`.
- Sottografi e stili sono descritti nelle sezioni dedicate.

```mermaid
flowchart TD
    A([Start]) --> B[Read input]
    B --> C{Valid?}
    C -- Yes --> D[Process]
    C -- No --> E[Show error]
    E --> B
    D --> F([Done])
```

**Vedi anche:** [Introduzione a Mermaid](#overview) · [Sottografi e direzione](#structure) · [Stili, temi e commenti](#styling) · [Diagramma di sequenza](#sequence)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/flowchart.html)

<a id="sequence"></a>

### Diagramma di sequenza

Mostra lo scambio di messaggi nel tempo tra partecipanti.

- Dichiara `participant` o `actor` con un alias: `participant A as App`.
- Frecce: `->>` (piena), `-->>` (tratteggiata), `->`, `-->`.
- Blocchi: `alt`/`else`/`end`, `loop`, `opt`, `par`, `Note`.
- `autonumber` numera i messaggi; `activate`/`deactivate` mostrano le barre di attività.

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

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Diagramma delle classi](#class) · [Diagramma degli stati](#state)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/sequenceDiagram.html)

<a id="class"></a>

### Diagramma delle classi

Descrive classi e relazioni orientate agli oggetti.

- Membri: `+` pubblico, `-` privato, `#` protetto, `~` package.
- Relazioni: `<|--` ereditarietà, `*--` composizione, `o--` aggregazione, `-->` associazione, `..>` dipendenza.
- Etichette e cardinalità: `A "1" --> "*" B : contains`.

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

**Vedi anche:** [Diagramma di sequenza](#sequence) · [Diagramma degli stati](#state) · [Diagramma entità-relazione (ER)](#er)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/classDiagram.html)

<a id="state"></a>

### Diagramma degli stati

Rappresenta una macchina a stati con `stateDiagram-v2`.

- `[*]` indica lo stato iniziale o finale.
- Le transizioni sono `A --> B : etichetta`.
- Gli stati composti si dichiarano con `state Nome { ... }`; le note con `note right of Nome : testo`.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Loading : start
    Loading --> Ready : success
    Loading --> Error : failure
    Error --> Idle : retry
    Ready --> [*]
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Diagramma di sequenza](#sequence)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/stateDiagram.html)

<a id="er"></a>

### Diagramma entità-relazione (ER)

Modella un database con entità, attributi e relazioni.

- Relazioni: `||--o{` uno-a-molti, `}o--||` molti-a-uno, `||--|{` uno-o-più.
- Linea continua per relazioni identificanti, tratteggiata (`..`) per quelle non identificanti.
- Gli attributi si elencano nel blocco `ENTITÀ { tipo nome PK }`.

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

**Vedi anche:** [Diagramma delle classi](#class) · [Diagramma di flusso (flowchart)](#flowchart)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)

<a id="gantt"></a>

### Gantt

Pianifica attività nel tempo con `gantt`.

- `dateFormat` e `axisFormat` controllano date e assi.
- Stati attività: `done`, `active`, `crit`, `milestone`.
- Dipendenze: `after a1`; durata in giorni: `5d`.
- `section` raggruppa le attività; `excludes` esclude giorni.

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

**Vedi anche:** [Linea del tempo (timeline)](#timeline) · [Percorso utente (journey)](#journey)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/gantt.html)

<a id="pie"></a>

### Grafico a torta

Crea un grafico a torta con `pie`.

- `pie showData` mostra i valori accanto alle etichette.
- Ogni voce è `"Etichetta" : valore`; i valori sono proporzionali, non devono sommare a 100.
- `title` aggiunge il titolo.

```mermaid
pie showData
    title Browser share
    "Chrome" : 65
    "Firefox" : 20
    "Other" : 15
```

**Vedi anche:** [Grafico a quadranti](#quadrant) · [Grafico XY (xychart)](#xychart)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/pie.html)

<a id="mindmap"></a>

### Mappa mentale (mindmap)

La `mindmap` usa il rientro per creare la gerarchia.

- La radice può avere una forma: `root((Titolo))`.
- I figli sono righe più rientrate; ogni livello può avere forme diverse: `[Testo]`, `(Testo)`, `{{Testo}}`.
- Non servono frecce: la struttura è data dall'indentazione.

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

**Vedi anche:** [Linea del tempo (timeline)](#timeline) · [Diagramma di flusso (flowchart)](#flowchart)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/mindmap.html)

<a id="timeline"></a>

### Linea del tempo (timeline)

Mostra eventi in sequenza temporale con `timeline`.

- Ogni riga è `periodo : evento`; più eventi si separano con `:`.
- `title` e `section` organizzano il contenuto.

```mermaid
timeline
    title Release history
    2024 : First prototype
    2025 : Beta release
    2026 : Version 1.0
```

**Vedi anche:** [Gantt](#gantt) · [Percorso utente (journey)](#journey)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/timeline.html)

<a id="gitgraph"></a>

### Grafo Git (gitGraph)

Visualizza la storia di un repository Git con `gitGraph`.

- `commit` aggiunge un commit (può avere `id` o `tag`).
- `branch nome` crea un ramo e lo seleziona; `checkout nome` cambia ramo.
- `merge nome` unisce un ramo; `cherry-pick id` applica un singolo commit.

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

**Vedi anche:** [Linea del tempo (timeline)](#timeline)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/gitgraph.html)

<a id="journey"></a>

### Percorso utente (journey)

Descrive l'esperienza utente con `journey`.

- `section` raggruppa le fasi.
- Ogni attività è `Attività: punteggio: attore` con punteggio da 1 a 5.
- Utile per mappare esperienze e punti critici.

```mermaid
journey
    title Daily workflow
    section Morning
      Open app: 5: User
      Write diagram: 4: User
    section Evening
      Export SVG: 5: User
```

**Vedi anche:** [Linea del tempo (timeline)](#timeline) · [Gantt](#gantt)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/userJourney.html)

<a id="quadrant"></a>

### Grafico a quadranti

Confronta elementi su due assi con `quadrantChart`.

- `x-axis` e `y-axis` definiscono gli estremi con `-->`.
- `quadrant-1` … `quadrant-4` nominano i quadranti (in senso orario da destra in alto).
- I punti sono `Nome: [x, y]` con valori tra 0 e 1.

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

**Vedi anche:** [Grafico a torta](#pie) · [Grafico XY (xychart)](#xychart)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/quadrantChart.html)

<a id="xychart"></a>

### Grafico XY (xychart)

Disegna grafici a barre o linee con `xychart-beta`.

- `x-axis` accetta categorie `[a, b, c]` o un intervallo.
- `y-axis "Titolo" min --> max` definisce scala e titolo.
- `bar [...]` e `line [...]` aggiungono serie.

```mermaid
xychart-beta
    title "Performance"
    x-axis [flowchart, sequence, class]
    y-axis "Time (ms)" 0 --> 150
    bar [85, 80, 90]
    line [85, 80, 90]
```

**Vedi anche:** [Grafico a quadranti](#quadrant) · [Grafico a torta](#pie)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/xyChart.html)

<a id="sankey"></a>

### Diagramma di Sankey

Mostra flussi con `sankey-beta`.

- Ogni riga è `sorgente,destinazione,valore`.
- La prima riga può essere vuota o contenere intestazioni CSV.
- I valori numerici determinano lo spessore dei flussi.

```mermaid
sankey-beta

A,B,10
B,C,6
B,D,4
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Diagramma a blocchi (block)](#block)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/sankey.html)

<a id="block"></a>

### Diagramma a blocchi (block)

Dispone blocchi su una griglia con `block-beta`.

- `columns N` imposta il numero di colonne.
- Un blocco con etichetta si dichiara `a["Testo"]`.
- I blocchi possono essere collegati con frecce come in un flowchart.

```mermaid
block-beta
  columns 3
  a["Editor"] b["Preview"] c["Export"]
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Diagramma di Sankey](#sankey)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/block.html)

## Struttura e stile

<a id="styling"></a>

### Stili, temi e commenti

Personalizza colori e temi.

- `classDef nome fill:...,stroke:...;` definisce una classe di stile e `class Nodo nome;` la assegna.
- `style Nodo fill:...;` applica stili inline; `linkStyle 0 stroke:...;` stilizza il collegamento con indice 0.
- `%%{init: {'theme': 'dark'}}%%` imposta opzioni globali; qui il tema è gestito dall'app.
- I commenti iniziano con `%%`.

```mermaid
%%{init: {'theme': 'default'}}%%
flowchart TD
    A[Start] --> B[End]
    classDef accent fill:#ede9fe,stroke:#6c5ce7,color:#2e1065;
    class A accent;
    style B stroke:#16a34a,stroke-width:2px;
    linkStyle 0 stroke:#6c5ce7,stroke-width:2px;
```

**Vedi anche:** [Diagramma di flusso (flowchart)](#flowchart) · [Sottografi e direzione](#structure)

[Documentazione ufficiale Mermaid](https://mermaid.js.org/syntax/flowchart.html#styling-and-classes)
