# Third-party notices

**English** | [Italiano](THIRD_PARTY_NOTICES.it.md)

Mqf Diagram Editor includes, including in the all-inclusive JAR `mqf-diagram-editor-1.0.1-all.jar`,
the following third-party libraries. License texts are included in the JAR
(`licenses/` and `web/` folders) and in this repository.

- **Mermaid 11.12.0** — Copyright (c) 2014-2022 Knut Sveidqvist — MIT License.
  Files: `web/mermaid.min.js`, license `web/MERMAID-LICENSE.txt`.
  Source: https://github.com/mermaid-js/mermaid (tag `mermaid@11.12.0`).
- **OpenJFX / JavaFX 21.0.2** — Copyright (c) Oracle and contributors — GPL v2
  with Classpath Exception. License: `licenses/OpenJFX-LICENSE.txt`.
  Source: https://github.com/openjdk/jfx and Maven Central source artifacts
  (`org.openjfx:javafx-*-21.0.2-sources.jar`, e.g.
  https://repo1.maven.org/maven2/org/openjfx/javafx-web/21.0.2/javafx-web-21.0.2-sources.jar).
  The all-inclusive JAR redistributes OpenJFX binaries: anyone distributing it must
  retain the GPLv2+CE license and make the corresponding source available
  (link or written offer). The Classpath Exception allows the application to
  remain under a different license (e.g. MIT).
- **FlatLaf 3.5.4** — Copyright (c) FormDev Software GmbH — Apache License 2.0.
  License: `licenses/FlatLaf-LICENSE.txt`. https://www.formdev.com/flatlaf/
  Source: https://github.com/JFormDesigner/FlatLaf
- **RSyntaxTextArea 3.6.1** — Copyright (c) 2021, Robert Futrell — BSD 3-Clause License.
  License: `licenses/RSyntaxTextArea-LICENSE.txt`.
  Source: https://github.com/bobbylight/RSyntaxTextArea
- **AutoComplete 3.3.3** — Copyright (c) 2021, Robert Futrell — BSD 3-Clause License.
  License: `licenses/AutoComplete-LICENSE.txt`.
  Source: https://github.com/bobbylight/AutoComplete

## Java compiler and runtime

The project is compiled with an OpenJDK 21 derived JDK (for example
Eclipse Temurin), distributed under GPL v2 with Classpath Exception. The output of
the `javac` compiler is not covered by the GPL and may be distributed under the
license chosen for Mqf Diagram Editor. The JDK/JRE is not bundled in the JAR:
end users must have Java 21 or newer installed.
