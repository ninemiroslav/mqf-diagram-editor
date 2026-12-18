@echo off
setlocal
cd /d "%~dp0"

set "JAR=target\mqf-diagram-editor-1.0.1-all.jar"

if not exist "%JAR%" (
  where mvn >nul 2>nul
  if errorlevel 1 (
    echo Maven non trovato: installa Maven o compila il progetto prima di eseguire run.bat
    exit /b 1
  )
  echo Compilazione di Mqf Diagram Editor...
  call mvn -q -DskipTests package
  if errorlevel 1 exit /b 1
)

rem Il jar -all contiene tutte le librerie (JavaFX, FlatLaf, RSyntaxTextArea, Mermaid).
java -jar "%JAR%" %*
