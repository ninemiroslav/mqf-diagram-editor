package io.github.ninemiroslav.mqfdiagrameditor.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentFileTest {

    @TempDir
    Path tempDir;

    @Test
    void writeAndReadRoundTripUtf8() throws IOException {
        Path file = tempDir.resolve("diagramma.mmd");
        String content = "flowchart TD\n    A[Avvio] --> B{Scelta}\n    B -->|Sì| C[Fai qualcosa]\n";

        DocumentFile.write(file, content);

        assertEquals(content, DocumentFile.read(file));
        assertEquals(content, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void readStripsUtf8Bom() throws IOException {
        Path file = tempDir.resolve("bom.mmd");
        Files.write(file, ("\uFEFFflowchart LR\n    A --> B").getBytes(StandardCharsets.UTF_8));

        assertEquals("flowchart LR\n    A --> B", DocumentFile.read(file));
    }

    @Test
    void writeNullContentWritesEmptyFile() throws IOException {
        Path file = tempDir.resolve("vuoto.mmd");

        DocumentFile.write(file, null);

        assertEquals("", DocumentFile.read(file));
    }

    @Test
    void readFailsOnInvalidUtf8() throws IOException {
        Path file = tempDir.resolve("binario.mmd");
        Files.write(file, new byte[]{(byte) 0xFF, (byte) 0xFE, 0x41, 0x42});

        assertThrows(IOException.class, () -> DocumentFile.read(file));
    }

    @Test
    void withDefaultExtensionAddsExtensionOnlyWhenMissing() {
        Path dir = Path.of("/tmp");
        assertEquals(dir.resolve("diagramma.mmd"), DocumentFile.withDefaultExtension(dir.resolve("diagramma"), "mmd"));
        assertEquals(dir.resolve("diagramma.txt"), DocumentFile.withDefaultExtension(dir.resolve("diagramma.txt"), "mmd"));
        assertEquals(dir.resolve(".nascosto.mmd"), DocumentFile.withDefaultExtension(dir.resolve(".nascosto"), "mmd"));
    }

    @Test
    void withExtensionForcesRequestedExtension() {
        Path dir = Path.of("/tmp");
        assertEquals(dir.resolve("schema.png"), DocumentFile.withExtension(dir.resolve("schema"), "png"));
        assertEquals(dir.resolve("schema.PNG"), DocumentFile.withExtension(dir.resolve("schema.PNG"), "png"));
        assertEquals(dir.resolve("schema.jpg.png"), DocumentFile.withExtension(dir.resolve("schema.jpg"), "png"));
    }

    @Test
    void baseNameAndFileName() {
        assertEquals("diagramma", DocumentFile.baseName(Path.of("/tmp/diagramma.mmd")));
        assertEquals("senza_estensione", DocumentFile.baseName(Path.of("/tmp/senza_estensione")));
        assertEquals("diagramma", DocumentFile.baseName(null));
        assertEquals("flow.mmd", DocumentFile.fileName(Path.of("/tmp/flow.mmd")));
        assertEquals("Senza titolo", DocumentFile.fileName(null));
    }
}
