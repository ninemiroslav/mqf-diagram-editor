# Mqf Diagram Editor

**Italiano** | [English](README.md)

Semplice applicazione desktop in **Java Swing** per scrivere, visualizzare ed esportare diagrammi **Mermaid**.
Un'area di testo con evidenziazione sintattica e un'anteprima grafica si aggiornano in tempo reale; i diagrammi si possono aprire da file di testo, salvare, esportare in **PNG** ad alta risoluzione o in **SVG** vettoriale.

![Schermata di Mqf Diagram Editor](docs/screenshot.png)

## Caratteristiche

- **Editor Mermaid** con numeri di riga, evidenziazione sintattica personalizzata (parole chiave, commenti, stringhe, frecce, numeri), undo/redo, rientro automatico e corrispondenza delle parentesi.
- **Autocompletamento e guida ipertestuale**: completamento contestuale (`Ctrl+Spazio` o automatico durante la digitazione) con scheletri di diagramma, parole chiave, snippet di stile e template di forme nodo; `F1` apre la **Guida al linguaggio Mermaid** con ricerca, collegamenti, copia e "Inserisci nell'editor". La stessa guida è disponibile in forma testuale in [`docs/guide.it.md`](docs/guide.it.md).
- **Errori di sintassi** mostrati in modo leggibile, con la riga interessata evidenziata da sfondo, barra laterale e sottolineatura persistenti anche quando il cursore si trova su quella riga.
- **Anteprima live** con rendering reale tramite Mermaid 11.12.0, eseguito in locale e senza connessione a Internet. Gli stati vuoto/errore sono responsive e il dettaglio dell'errore va a capo senza tagliare il testo.
- **Zoom e spostamento**: pulsanti `−` / `+`, `Adatta` (con stato attivo evidenziato), `1:1`, rotellina per scorrere, `Ctrl + rotellina` per lo zoom, trascinamento per spostarsi nel diagramma.
- **Toolbar chiara**: azioni principali con icona e etichetta (`Nuovo`, `Apri`, `Salva`), un unico pulsante `Esporta` con menu `PNG (2x)` / `SVG (vettoriale)` e interruttore `Tema scuro` sincronizzato con il menu `Visualizza`.
- **Gestione file**: Nuovo, Apri, Salva, Salva con nome; apertura anche tramite trascinamento di un file sull'editor o sull'anteprima. Lettura e scrittura in UTF-8 (il BOM iniziale viene rimosso).
- **Esportazione immagini**:
  - **PNG a 2x** (sfondo del tema attivo, immagine nitida);
  - **SVG vettoriale** con sfondo, apribile in browser ed editor vettoriali.
- **Tema chiaro/scuro** sincronizzato tra interfaccia, editor e diagramma Mermaid, con colori di contrasto verificato per testi secondari, numeri di riga e commenti.
- **Interfaccia bilingue italiano / English**: menu `Lingua` / `Language`, cambio lingua a runtime senza riavvio (anche esempi e messaggi), preferenza salvata. All'avvio usa l'italiano se il sistema è in italiano, altrimenti l'inglese.
- **Interfaccia scalabile**: font, header, controlli zoom e icone seguono il font di default di FlatLaf (funziona anche con `-Dflatlaf.uiScale=1.5`).
- **7 esempi integrati** nel menu `Esempi`, disponibili in italiano e inglese: flowchart, sequenza, classi, stati, ER, Gantt e torta.
- **Finestra e preferenze persistenti**: posizione/dimensione, divisore, tema, lingua e ultime cartelle usate.

## Jar all-inclusive

Il file pronto all'uso è:

```text
target/mqf-diagram-editor-1.0.1-all.jar
```

Contiene **tutto il necessario a runtime**, in un unico file:

- classi e risorse dell'applicazione (inclusi viewer HTML, Mermaid 11.12.0 ed esempi);
- **JavaFX 21.0.2** (WebView, Swing e dipendenze) con le **librerie native** della piattaforma;
- **FlatLaf 3.5.4**;
- **RSyntaxTextArea 3.6.1**;
- **AutoComplete 3.3.3**;
- i testi delle licenze di terze parti.

Non servono `target/lib/`, Maven, Node, browser o connessione a Internet: basta **Java 21 o superiore**. Il jar può essere copiato ovunque e avviato con:

```bash
java -jar mqf-diagram-editor-1.0.1-all.jar
```

> **Nota:** all'avvio JavaFX stampa sul terminale l'avviso
> `Unsupported JavaFX configuration: classes were loaded from 'unnamed module ...'`.
> È atteso e innocuo quando JavaFX è incorporato nel jar unico: l'applicazione funziona normalmente.

Il jar all-inclusive è **specifico per piattaforma**: questo build contiene le librerie native Linux x86-64. Su Windows o macOS bisogna ricompilare con `mvn clean package` sulla piattaforma desiderata.

## Requisiti

- **JDK 21** o superiore per eseguire il jar.
- **Maven 3.8+** e connessione a Internet solo per compilare la prima volta (scarica JavaFX, FlatLaf, RSyntaxTextArea, AutoComplete, JUnit e il plugin Shade).

## Avvio rapido

```bash
./run.sh
```

Su Windows:

```bat
run.bat
```

Gli script compilano automaticamente il progetto se il jar all-inclusive non esiste o se i sorgenti sono più recenti, poi eseguono `java -jar` sul jar unico.

In alternativa, dopo `mvn clean package`:

```bash
java -jar target/mqf-diagram-editor-1.0.1-all.jar
```

### Build senza avviso JavaFX (opzionale)

Il build produce anche il jar sottile `target/mqf-diagram-editor-1.0.1.jar` e le dipendenze in `target/lib/`. Per un avvio modulare senza l'avviso di JavaFX:

```bash
mvn clean package
java --module-path target/lib --add-modules javafx.web,javafx.swing \
  -cp "target/mqf-diagram-editor-1.0.1.jar:target/lib/flatlaf-3.5.4.jar:target/lib/rsyntaxtextarea-3.6.1.jar:target/lib/autocomplete-3.3.3.jar" \
  io.github.ninemiroslav.mqfdiagrameditor.App
```

## Test

```bash
mvn test
```

Sono inclusi test JUnit 5 per il tokenizer Mermaid, il provider di autocompletamento, il catalogo della guida, la lettura/scrittura dei file e la completezza dei bundle di traduzione (31 test).

## Scorciatoie da tastiera

| Azione | Scorciatoia |
|---|---|
| Nuovo / Apri / Salva | `Ctrl+N` / `Ctrl+O` / `Ctrl+S` |
| Salva con nome | `Ctrl+Shift+S` |
| Esporta PNG (2x) / SVG | `Ctrl+E` / `Ctrl+Shift+E` |
| Annulla / Ripristina | `Ctrl+Z` / `Ctrl+Y` |
| Taglia / Copia / Incolla / Seleziona tutto | `Ctrl+X` / `Ctrl+C` / `Ctrl+V` / `Ctrl+A` |
| Adatta al pannello / Dimensione reale | `Ctrl+0` / `Ctrl+1` |
| Zoom avanti / indietro | `Ctrl+=` / `Ctrl+-` |
| Cambia tema | `Ctrl+Shift+T` |
| Guida al linguaggio Mermaid | `F1` |
| Autocompletamento | `Ctrl+Spazio` |
| Esci | `Ctrl+Q` |

Su macOS il modificatore di menu è `⌘` al posto di `Ctrl`.

## Struttura del progetto

```text
mqf-diagram-editor/
├── pom.xml
├── LICENSE                             # licenza MIT
├── run.sh / run.bat
├── README.md                          # documentazione principale (inglese)
├── README.it.md                       # questa versione italiana
├── THIRD_PARTY_NOTICES.md            # notice di terze parti (inglese)
├── THIRD_PARTY_NOTICES.it.md         # questa versione italiana
├── docs/
│   ├── screenshot.png
│   ├── guide.md                       # guida Mermaid testuale (inglese)
│   └── guide.it.md                    # versione italiana
├── target/
│   ├── mqf-diagram-editor-1.0.1-all.jar   # jar unico all-inclusive (pronto all'uso)
│   ├── mqf-diagram-editor-1.0.1.jar       # jar sottile (solo applicazione)
│   └── lib/                               # dipendenze runtime (per avvio modulare)
└── src/
    ├── main/
    │   ├── java/io/github/ninemiroslav/mqfdiagrameditor/
    │   │   ├── App.java                  # avvio e installazione FlatLaf
    │   │   ├── AppTheme.java             # palette editor + tema Mermaid + colori semantici
    │   │   ├── AppPreferences.java       # preferenze utente (tema, lingua, finestra)
    │   │   ├── i18n/I18n.java            # bundle e cambio lingua a runtime
    │   │   ├── editor/MermaidTokenMaker.java
    │   │   ├── editor/MermaidCompletionProvider.java  # provider di autocompletamento
    │   │   ├── editor/MermaidSyntaxScheme.java         # colori sintattici condivisi
    │   │   ├── guide/GuideCatalog.java   # argomenti guida, collegamenti e snippet
    │   │   ├── io/DocumentFile.java      # lettura/scrittura UTF-8
    │   │   ├── render/MermaidRenderer.java  # JFXPanel + WebView + bridge JS
    │   │   ├── render/WebAssets.java     # estrazione cache asset locali
    │   │   └── ui/                       # MainFrame, EditorPanel, PreviewPanel, GuideWindow, StatusBar, Icons, UiFonts
    │   └── resources/
    │       ├── i18n/messages*.properties # traduzioni inglese (base) e italiano
    │       ├── licenses/                 # licenze FlatLaf, OpenJFX, RSyntaxTextArea, AutoComplete
    │       ├── samples/*.mmd             # esempi italiani
    │       ├── samples/en/*.mmd          # esempi inglesi
    │       └── web/viewer.html, mermaid.min.js, MERMAID-LICENSE.txt
    └── test/java/...                     # test JUnit 5
```

## Scelte tecniche e ottimizzazioni

- **Jar unico con Maven Shade**: `maven-shade-plugin` unisce applicazione e dipendenze in `mqf-diagram-editor-1.0.1-all.jar`, rimuovendo `module-info.class`, firme e configurazioni GraalVM non necessarie. Le librerie native JavaFX restano nel jar e vengono estratte automaticamente da JavaFX in `~/.openjfx/cache/` al primo avvio.
- **Rendering reale e offline**: l'anteprima usa un `JFXPanel` con `WebView` JavaFX; `viewer.html` e `mermaid.min.js` sono risorse locali. Quando l'app gira da jar, gli asset vengono estratti in `~/.cache/mqf-diagram-editor/` con una chiave basata sull'impronta di `viewer.html`, così non si riutilizzano copie obsolete.
- **Aggiornamento intelligente**: ogni modifica riavvia un timer di debounce di 300 ms; il rendering è asincrono e serializzato. Mentre Mermaid elabora un diagramma, le richieste successive vengono accodate tenendo solo l'ultima; i risultati obsoleti vengono scartati. Il `WebView` viene creato una sola volta e riutilizzato.
- **UI responsive e leggibile**: le card vuoto/errore calcolano la larghezza dal pannello (max 560 px scalati), il suggerimento usa un wrapping centrato basato su `FontMetrics` e il dettaglio errore va a capo con scroll solo verticale. I colori per testi secondari, gutter e commenti hanno contrasto WCAG AA (≥ 4,5:1) in entrambi i temi.
- **Evidenziazione errori persistente**: la riga errata usa uno sfondo dedicato quando non è la riga corrente e una barra laterale + sottolineatura disegnate sopra il testo dall'editor, quindi restano visibili anche con il cursore sulla riga.
- **Azioni coerenti**: zoom ed export sono abilitati/disabilitati insieme tra toolbar, header dell'anteprima e menu `Visualizza`; Annulla/Ripristina/Taglia/Copia seguono cronologia e selezione; il pulsante `Adatta` è un toggle che riflette la modalità fit.
- **Tipografia scalabile**: `UiFonts` deriva font e dimensioni dal font di default di FlatLaf; a `-Dflatlaf.uiScale=1.5` crescono in modo coerente menu, header, editor, controlli zoom, icone e card.
- **Zoom nitido**: l'SVG viene ridimensionato in larghezza/altezza CSS (non con una trasformazione bitmap), quindi resta vettoriale a ogni livello di zoom. In modalità `Adatta` il diagramma si ricentra automaticamente al ridimensionamento del pannello e può crescere fino a 2x.
- **Errori precisi**: Mermaid riporta a volte una riga in più nel messaggio. Il viewer usa `hash.loc.first_line` (errori di parsing) o `hash.line + 1` (errori lessicali) e allinea anche il testo mostrato; in Java resta un ulteriore parsing del messaggio come fallback.
- **Export**: l'SVG viene clonato dall'anteprima e arricchito con un rettangolo di sfondo del tema; il PNG viene rasterizzato in un canvas offscreen a 2x. Per evitare esaurimento memoria, l'export PNG rifiuta diagrammi oltre 10.000 px per lato o 40 megapixel.
- **Autocompletamento e guida**: `MermaidCompletionProvider` fornisce completamenti contestuali (scheletri di diagramma a inizio riga, parole chiave/snippet/template di forme nel corpo) e tace dentro commenti e stringhe; `AutoCompletion` mostra il popup con descrizioni alla digitazione o con `Ctrl+Spazio`. `GuideCatalog` è la fonte unica dei 18 argomenti della guida, dei collegamenti incrociati e dei 15 snippet di diagramma; `GuideWindow` li presenta con ricerca, link ipertestuali, esempi colorati, copia e inserimento. La versione testuale statica è in `docs/guide.md` / `docs/guide.it.md`.
- **Internazionalizzazione**: `I18n` usa `ResourceBundle` con bundle base inglese (`messages.properties`) e italiano (`messages_it.properties`), senza fallback alla lingua di sistema (così l'inglese resta inglese anche su sistemi italiani). Il cambio lingua aggiorna menu, toolbar, pannelli, stato, dialoghi ed esempi senza ricreare la finestra.
- **File**: `DocumentFile` legge e scrive in UTF-8, rimuove il BOM, gestisce le estensioni predefinite (`.mmd`, `.png`, `.svg`) e segnala file non UTF-8.
- **Look & feel**: FlatLaf 3.5.4 con accento viola `#6C5CE7`; le icone sono vettoriali Java2D e si adattano al tema.

## Note

- Mermaid 11.12.0 supporta molti tipi di diagramma (flowchart, sequenza, classi, stati, ER, Gantt, torta, mindmap, timeline, gitGraph, journey, quadrant, sankey, xychart, block e altri). L'applicazione è stata verificata su tutti gli esempi inclusi e su ulteriori tipi (mindmap, timeline, gitGraph, journey, quadrantChart, sankey-beta, xychart-beta, block-beta) in entrambi i temi, con export PNG e SVG.
- Il file di anteprima viene caricato da `file://` con `securityLevel: 'strict'` di Mermaid: nessuna risorsa remota viene richiesta durante il normale utilizzo.
- Il jar all-inclusive può essere eseguito anche su macchine dove non è installato Maven, purché sia presente Java 21+.
- La guida Mermaid è integrata nell'app (Aiuto → Guida al linguaggio Mermaid, `F1`) ed è disponibile anche in forma testuale in [`docs/guide.it.md`](docs/guide.it.md).
- **Marchi**: Mqf Diagram Editor è un progetto indipendente, non affiliato né approvato da Mermaid Chart, Inc. o dal progetto open source Mermaid. "Mermaid" è un marchio dei rispettivi titolari ed è citato solo a scopo descrittivo per indicare il supporto alla sintassi Mermaid.

## Licenza e autore

Il codice del progetto è distribuito sotto licenza **MIT** — Copyright (c) 2026 **Mirko Quaglietta** ([@ninemiroslav](https://github.com/ninemiroslav)). Vedi [LICENSE](LICENSE).

Le librerie di terze parti sono elencate in [THIRD_PARTY_NOTICES.it.md](THIRD_PARTY_NOTICES.it.md) (inglese: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)); i testi delle licenze sono inclusi nel jar all-inclusive (file `LICENSE` e cartelle `web/` e `licenses/`).
