# Mqf Diagram Editor

**English** | [Italiano](README.it.md)

A simple desktop application built with **Java Swing** to write, preview and export **Mermaid** diagrams.
A text editor with syntax highlighting and a graphical preview update in real time; diagrams can be opened from plain text files, saved, and exported as high-resolution **PNG** or vector **SVG**.

![Mqf Diagram Editor screenshot](docs/screenshot.png)

## Features

- **Mermaid editor** with line numbers, custom syntax highlighting (keywords, comments, strings, arrows, numbers), undo/redo, auto-indent and bracket matching.
- **Autocomplete and hypertext guide**: contextual completion (`Ctrl+Space` or automatic while typing) with diagram skeletons, keywords, styling snippets and node-shape templates; press `F1` to open the searchable, hypertext **Mermaid language guide** with cross-links, copy and "insert into editor". The same guide is available as text in [`docs/guide.md`](docs/guide.md).
- **Syntax errors** shown in a readable way, with the offending line highlighted by a background, a side bar and an underline that remain visible even when the caret is on that line.
- **Live preview** rendered by Mermaid 11.12.0, running locally with no Internet connection. Empty and error states are responsive and long error details wrap without clipping.
- **Zoom and pan**: `−` / `+` buttons, `Fit` (highlighted when active), `1:1`, mouse wheel to pan, `Ctrl + wheel` to zoom, click-and-drag to move around the diagram.
- **Clear toolbar**: labelled icon buttons (`New`, `Open`, `Save`), a single `Export` button with a `PNG (2x)` / `SVG (vector)` menu, and a `Dark theme` toggle kept in sync with the `View` menu.
- **File management**: New, Open, Save, Save As; files can also be dropped onto the editor or the preview. UTF-8 reading/writing (initial BOM is stripped).
- **Image export**:
  - **2x PNG** (uses the active theme background, crisp output);
  - **vector SVG** with background, suitable for browsers and vector editors.
- **Light/dark theme** synchronised across UI, editor and Mermaid diagram, with verified contrast for secondary text, line numbers and comments.
- **Bilingual UI — English / Italian**: `Language` / `Lingua` menu, runtime language switch without restarting (including examples and messages), preference saved. At startup the app uses Italian on Italian systems and English otherwise.
- **Scalable UI**: fonts, headers, zoom controls and icons follow the FlatLaf default font (also works with `-Dflatlaf.uiScale=1.5`).
- **7 built-in examples** in the `Examples` menu, available in both English and Italian: flowchart, sequence, class, state, ER, Gantt and pie chart.
- **Persistent window and preferences**: position/size, divider, theme, language and last-used folders.

## All-inclusive JAR

The ready-to-run file is:

```text
target/mqf-diagram-editor-1.0.1-all.jar
```

It contains **everything needed at runtime** in a single file:

- application classes and resources (including the HTML viewer, Mermaid 11.12.0 and examples);
- **JavaFX 21.0.2** (WebView, Swing and dependencies) with the platform **native libraries**;
- **FlatLaf 3.5.4**;
- **RSyntaxTextArea 3.6.1**;
- **AutoComplete 3.3.3**;
- third-party license texts.

No `target/lib/`, Maven, Node, browser or Internet connection is required: only **Java 21 or newer**. The JAR can be copied anywhere and started with:

```bash
java -jar mqf-diagram-editor-1.0.1-all.jar
```

> **Note:** at startup JavaFX prints
> `Unsupported JavaFX configuration: classes were loaded from 'unnamed module ...'`.
> This is expected and harmless when JavaFX is bundled into a single JAR: the application works normally.

The all-inclusive JAR is **platform-specific**: this build contains Linux x86-64 native libraries. On Windows or macOS, rebuild with `mvn clean package` on the target platform.

## Requirements

- **JDK 21** or newer to run the JAR.
- **Maven 3.8+** and an Internet connection only for the first build (downloads JavaFX, FlatLaf, RSyntaxTextArea, AutoComplete, JUnit and the Shade plugin).

## Quick start

```bash
./run.sh
```

On Windows:

```bat
run.bat
```

The scripts automatically build the project when the all-inclusive JAR is missing or sources are newer, then run `java -jar` on the single JAR.

Alternatively, after `mvn clean package`:

```bash
java -jar target/mqf-diagram-editor-1.0.1-all.jar
```

### Build without the JavaFX warning (optional)

The build also produces the thin JAR `target/mqf-diagram-editor-1.0.1.jar` and its dependencies in `target/lib/`. For a modular launch without the JavaFX warning:

```bash
mvn clean package
java --module-path target/lib --add-modules javafx.web,javafx.swing \
  -cp "target/mqf-diagram-editor-1.0.1.jar:target/lib/flatlaf-3.5.4.jar:target/lib/rsyntaxtextarea-3.6.1.jar:target/lib/autocomplete-3.3.3.jar" \
  io.github.ninemiroslav.mqfdiagrameditor.App
```

## Tests

```bash
mvn test
```

Includes JUnit 5 tests for the Mermaid tokenizer, completion provider, guide catalog, file reading/writing and translation bundle completeness (31 tests).

## Keyboard shortcuts

| Action | Shortcut |
|---|---|
| New / Open / Save | `Ctrl+N` / `Ctrl+O` / `Ctrl+S` |
| Save As | `Ctrl+Shift+S` |
| Export PNG (2x) / SVG | `Ctrl+E` / `Ctrl+Shift+E` |
| Undo / Redo | `Ctrl+Z` / `Ctrl+Y` |
| Cut / Copy / Paste / Select all | `Ctrl+X` / `Ctrl+C` / `Ctrl+V` / `Ctrl+A` |
| Fit to panel / Actual size | `Ctrl+0` / `Ctrl+1` |
| Zoom in / out | `Ctrl+=` / `Ctrl+-` |
| Toggle theme | `Ctrl+Shift+T` |
| Mermaid language guide | `F1` |
| Autocomplete | `Ctrl+Space` |
| Quit | `Ctrl+Q` |

On macOS, the menu modifier is `⌘` instead of `Ctrl`.

## Project structure

```text
mqf-diagram-editor/
├── pom.xml
├── LICENSE                             # MIT license
├── run.sh / run.bat
├── README.md                          # main documentation (English)
├── README.it.md                       # Italian version
├── THIRD_PARTY_NOTICES.md            # third-party notices (English)
├── THIRD_PARTY_NOTICES.it.md         # Italian version
├── docs/
│   ├── screenshot.png
│   ├── guide.md                       # textual Mermaid guide (English)
│   └── guide.it.md                    # Italian version
├── target/
│   ├── mqf-diagram-editor-1.0.1-all.jar   # all-inclusive single JAR (ready to use)
│   ├── mqf-diagram-editor-1.0.1.jar       # thin JAR (application only)
│   └── lib/                               # runtime dependencies (for modular launch)
└── src/
    ├── main/
    │   ├── java/io/github/ninemiroslav/mqfdiagrameditor/
    │   │   ├── App.java                  # entry point and FlatLaf setup
    │   │   ├── AppTheme.java             # editor palette + Mermaid theme + semantic colors
    │   │   ├── AppPreferences.java       # user preferences (theme, language, window)
    │   │   ├── i18n/I18n.java            # bundles and runtime language switching
    │   │   ├── editor/MermaidTokenMaker.java
    │   │   ├── editor/MermaidCompletionProvider.java  # autocomplete catalog/provider
    │   │   ├── editor/MermaidSyntaxScheme.java         # shared syntax colors
    │   │   ├── guide/GuideCatalog.java   # guide topics, cross-links and snippets
    │   │   ├── io/DocumentFile.java      # UTF-8 reading/writing
    │   │   ├── render/MermaidRenderer.java  # JFXPanel + WebView + JS bridge
    │   │   ├── render/WebAssets.java     # local asset extraction/cache
    │   │   └── ui/                       # MainFrame, EditorPanel, PreviewPanel, GuideWindow, StatusBar, Icons, UiFonts
    │   └── resources/
    │       ├── i18n/messages*.properties # English (base) and Italian translations
    │       ├── licenses/                 # FlatLaf, OpenJFX, RSyntaxTextArea, AutoComplete licenses
    │       ├── samples/*.mmd             # Italian examples
    │       ├── samples/en/*.mmd          # English examples
    │       └── web/viewer.html, mermaid.min.js, MERMAID-LICENSE.txt
    └── test/java/...                     # JUnit 5 tests
```

## Technical choices and optimizations

- **Single JAR with Maven Shade**: `maven-shade-plugin` merges the application and dependencies into `mqf-diagram-editor-1.0.1-all.jar`, stripping `module-info.class`, signatures and unnecessary GraalVM configuration. JavaFX native libraries stay inside the JAR and are automatically extracted by JavaFX to `~/.openjfx/cache/` on first launch.
- **Real offline rendering**: the preview uses a JavaFX `JFXPanel` with a `WebView`; `viewer.html` and `mermaid.min.js` are local resources. When running from a JAR, assets are extracted to `~/.cache/mqf-diagram-editor/` using a key based on a fingerprint of `viewer.html`, so stale copies are never reused.
- **Smart updates**: every edit restarts a 300 ms debounce timer; rendering is asynchronous and serialized. While Mermaid processes a diagram, newer requests are queued keeping only the latest one, and stale results are discarded. The `WebView` is created once and reused.
- **Responsive, readable UI**: empty/error cards compute their width from the panel (max 560 scaled px), the hint uses centred `FontMetrics`-based wrapping and error details wrap with vertical-only scrolling. Secondary text, gutter and comment colors meet WCAG AA contrast (≥ 4.5:1) in both themes.
- **Persistent error highlighting**: the error line gets a dedicated background when it is not the current line, plus a side bar and underline painted over the text by the editor, so they stay visible with the caret on that line.
- **Consistent actions**: zoom and export are enabled/disabled together across the toolbar, preview header and `View` menu; Undo/Redo/Cut/Copy follow history and selection; the `Fit` button is a toggle reflecting fit mode.
- **Scalable typography**: `UiFonts` derives fonts and sizes from the FlatLaf default font; at `-Dflatlaf.uiScale=1.5`, menus, headers, editor, zoom controls, icons and cards grow consistently.
- **Crisp zoom**: the SVG is resized through CSS width/height (not a bitmap transform), so it stays vector-sharp at every zoom level. In `Fit` mode the diagram re-centres automatically when the panel is resized and can grow up to 2x.
- **Precise errors**: Mermaid sometimes reports an off-by-one line number. The viewer uses `hash.loc.first_line` (parse errors) or `hash.line + 1` (lexical errors) and aligns the displayed message too; Java keeps an additional message-parsing fallback.
- **Export**: the SVG is cloned from the preview and given a background rectangle matching the active theme; PNG is rasterized offscreen in a canvas at 2x. To avoid memory exhaustion, PNG export rejects diagrams larger than 10,000 px per side or 40 megapixels.
- **Autocomplete and guide**: `MermaidCompletionProvider` supplies context-aware completions (diagram skeletons at line start, keywords/snippets/node-shape templates in the body) and stays silent inside comments and strings; `AutoCompletion` shows a popup with descriptions on typing or `Ctrl+Space`. `GuideCatalog` is the single source for the 18 guide topics, cross-links and 15 diagram snippets; `GuideWindow` presents them with search, hyperlinks, syntax-highlighted examples, copy and insert actions. The static textual version lives in `docs/guide.md` / `docs/guide.it.md`.
- **Internationalization**: `I18n` uses `ResourceBundle` with an English base bundle (`messages.properties`) and an Italian bundle (`messages_it.properties`), without fallback to the system locale (so English stays English on Italian systems). Switching language updates menus, toolbar, panels, status bar, dialogs and examples without recreating the window.
- **Files**: `DocumentFile` reads and writes UTF-8, strips BOM, handles default extensions (`.mmd`, `.png`, `.svg`) and reports non-UTF-8 files.
- **Look & feel**: FlatLaf 3.5.4 with `#6C5CE7` purple accent; icons are Java2D vector icons that adapt to the active theme.

## Notes

- Mermaid 11.12.0 supports many diagram types (flowchart, sequence, class, state, ER, Gantt, pie, mindmap, timeline, gitGraph, journey, quadrant, sankey, xychart, block and more). The application has been verified on all bundled examples and on additional types (mindmap, timeline, gitGraph, journey, quadrantChart, sankey-beta, xychart-beta, block-beta) in both themes, with PNG and SVG export.
- The preview page is loaded from `file://` with Mermaid `securityLevel: 'strict'`: no remote resources are requested during normal use.
- The all-inclusive JAR can also run on machines without Maven installed, as long as Java 21+ is available.
- The Mermaid guide is bundled in the app (Help → Mermaid language guide, `F1`) and also available as plain text in [`docs/guide.md`](docs/guide.md).
- **Trademarks**: Mqf Diagram Editor is an independent project, not affiliated with or endorsed by Mermaid Chart, Inc. or the Mermaid open-source project. "Mermaid" is a trademark of its respective owners and is used descriptively only, to indicate support for Mermaid syntax.

## License and author

The project source code is released under the **MIT License** — Copyright (c) 2026 **Mirko Quaglietta** ([@ninemiroslav](https://github.com/ninemiroslav)). See [LICENSE](LICENSE).

Third-party libraries are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) (Italian: [THIRD_PARTY_NOTICES.it.md](THIRD_PARTY_NOTICES.it.md)); license texts are included in the all-inclusive JAR (`LICENSE` file and `web/` and `licenses/` folders).
