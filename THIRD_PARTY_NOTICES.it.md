# Third-party notices

**Italiano** | [English](THIRD_PARTY_NOTICES.md)

Mqf Diagram Editor include, anche nel jar all-inclusive `mqf-diagram-editor-1.0.1-all.jar`,
le seguenti librerie di terze parti. I testi delle licenze sono inclusi nel jar
(cartelle `licenses/` e `web/`) e nel repository.

- **Mermaid 11.12.0** — Copyright (c) 2014-2022 Knut Sveidqvist — licenza MIT.
  File: `web/mermaid.min.js`, licenza `web/MERMAID-LICENSE.txt`.
  Sorgenti: https://github.com/mermaid-js/mermaid (tag `mermaid@11.12.0`).
- **OpenJFX / JavaFX 21.0.2** — Copyright (c) Oracle e contributori — licenza
  GPL v2 con Classpath Exception. Licenza: `licenses/OpenJFX-LICENSE.txt`.
  Sorgenti: https://github.com/openjdk/jfx e artefatti sorgente Maven Central
  (`org.openjfx:javafx-*-21.0.2-sources.jar`, es.
  https://repo1.maven.org/maven2/org/openjfx/javafx-web/21.0.2/javafx-web-21.0.2-sources.jar).
  Il jar all-inclusive ridistribuisce binari OpenJFX: chi lo distribuisce deve
  mantenere la licenza GPLv2+CE e rendere disponibile il sorgente corrispondente
  (link o offerta scritta). Il Classpath Exception consente all'applicazione di
  restare sotto una licenza diversa (es. MIT).
- **FlatLaf 3.5.4** — Copyright (c) FormDev Software GmbH — licenza Apache 2.0.
  Licenza: `licenses/FlatLaf-LICENSE.txt`. https://www.formdev.com/flatlaf/
  Sorgenti: https://github.com/JFormDesigner/FlatLaf
- **RSyntaxTextArea 3.6.1** — Copyright (c) 2021, Robert Futrell — licenza BSD 3-Clause.
  Licenza: `licenses/RSyntaxTextArea-LICENSE.txt`.
  Sorgenti: https://github.com/bobbylight/RSyntaxTextArea
- **AutoComplete 3.3.3** — Copyright (c) 2021, Robert Futrell — licenza BSD 3-Clause.
  Licenza: `licenses/AutoComplete-LICENSE.txt`.
  Sorgenti: https://github.com/bobbylight/AutoComplete

## Compilatore e runtime Java

Il progetto viene compilato con un JDK OpenJDK derivato da OpenJDK 21 (ad esempio
Eclipse Temurin), distribuito sotto GPL v2 con Classpath Exception. L'output del
compilatore `javac` non è coperto da GPL e può essere distribuito sotto la licenza
scelta per Mqf Diagram Editor. Il JDK/JRE non è incluso nel jar: l'utente finale deve
avere Java 21 o superiore installato.
