#!/usr/bin/env bash
# Avvia Mqf Diagram Editor usando il jar all-inclusive (compila automaticamente se necessario).
set -euo pipefail
cd "$(dirname "$0")"

JAR="target/mqf-diagram-editor-1.0.0-all.jar"

if [ ! -f "$JAR" ] || [ -n "$(find src pom.xml -newer "$JAR" -print -quit 2>/dev/null)" ]; then
  if ! command -v mvn >/dev/null 2>&1; then
    echo "Maven (mvn) non trovato: installa Maven o compila il progetto prima di eseguire ./run.sh" >&2
    exit 1
  fi
  echo "Compilazione di Mqf Diagram Editor..."
  mvn -q -DskipTests package
fi

if ! command -v java >/dev/null 2>&1; then
  echo "Java non trovato: installa JDK 21 o superiore." >&2
  exit 1
fi

# Il jar -all contiene applicazione, Mermaid, JavaFX (con librerie native),
# FlatLaf e RSyntaxTextArea: non servono altri file accanto.
exec java -jar "$JAR" "$@"
