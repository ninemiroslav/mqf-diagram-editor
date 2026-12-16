package io.github.ninemiroslav.mqfdiagrameditor.editor;

import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenTypes;
import org.junit.jupiter.api.Test;

import javax.swing.text.Segment;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MermaidTokenMakerTest {

    private static List<Token> tokenize(String line) {
        MermaidTokenMaker tokenMaker = new MermaidTokenMaker();
        Segment segment = new Segment(line.toCharArray(), 0, line.length());
        Token token = tokenMaker.getTokenList(segment, TokenTypes.NULL, 0);
        List<Token> tokens = new ArrayList<>();
        while (token != null && token.getType() != TokenTypes.NULL) {
            tokens.add(token);
            token = token.getNextToken();
        }
        return tokens;
    }

    private static Token single(String line, int index) {
        return tokenize(line).get(index);
    }

    @Test
    void emptyAndWhitespaceLinesProduceNoCrash() {
        assertTrue(tokenize("").isEmpty());
        List<Token> spaces = tokenize("    ");
        assertEquals(1, spaces.size());
        assertEquals(TokenTypes.WHITESPACE, spaces.get(0).getType());
    }

    @Test
    void diagramTypeIsHighlightedAsKeyword() {
        List<Token> tokens = tokenize("flowchart TD");
        assertEquals(3, tokens.size());
        assertEquals(TokenTypes.RESERVED_WORD, tokens.get(0).getType());
        assertEquals("flowchart", tokens.get(0).getLexeme());
        assertEquals(TokenTypes.WHITESPACE, tokens.get(1).getType());
        assertEquals(TokenTypes.IDENTIFIER, tokens.get(2).getType());
        assertEquals("TD", tokens.get(2).getLexeme());
    }

    @Test
    void keywordWithHyphenIsRecognized() {
        List<Token> tokens = tokenize("stateDiagram-v2");
        assertEquals(1, tokens.size());
        assertEquals(TokenTypes.RESERVED_WORD, tokens.get(0).getType());
        assertEquals("stateDiagram-v2", tokens.get(0).getLexeme());
    }

    @Test
    void commentsAndDirectives() {
        List<Token> comment = tokenize("  %% questo è un commento");
        assertEquals(TokenTypes.WHITESPACE, comment.get(0).getType());
        assertEquals(TokenTypes.COMMENT_EOL, comment.get(1).getType());
        assertEquals("%% questo è un commento", comment.get(1).getLexeme());

        List<Token> directive = tokenize("%%{init: {\"theme\": \"dark\"}}%%");
        assertEquals(1, directive.size());
        assertEquals(TokenTypes.PREPROCESSOR, directive.get(0).getType());

        List<Token> inlineComment = tokenize("A --> B %% nota");
        assertEquals(TokenTypes.COMMENT_EOL, inlineComment.get(inlineComment.size() - 1).getType());
    }

    @Test
    void stringsOperatorsAndSeparators() {
        List<Token> tokens = tokenize("    A[\"Testo con spazi\"] --> B");
        assertEquals(TokenTypes.WHITESPACE, tokens.get(0).getType());
        assertEquals(TokenTypes.IDENTIFIER, tokens.get(1).getType());
        assertEquals(TokenTypes.SEPARATOR, tokens.get(2).getType());
        assertEquals(TokenTypes.LITERAL_STRING_DOUBLE_QUOTE, tokens.get(3).getType());
        assertEquals("\"Testo con spazi\"", tokens.get(3).getLexeme());
        assertEquals(TokenTypes.SEPARATOR, tokens.get(4).getType());
        assertEquals(TokenTypes.WHITESPACE, tokens.get(5).getType());
        assertEquals(TokenTypes.OPERATOR, tokens.get(6).getType());
        assertEquals("-->", tokens.get(6).getLexeme());
        assertEquals(TokenTypes.IDENTIFIER, tokens.get(8).getType());
    }

    @Test
    void accentedIdentifiersAndEdgeLabels() {
        List<Token> tokens = tokenize("B -->|Sì| C");
        assertTrue(tokens.stream().anyMatch(t -> t.getType() == TokenTypes.IDENTIFIER && "Sì".equals(t.getLexeme())));
        assertTrue(tokens.stream().anyMatch(t -> t.getType() == TokenTypes.OPERATOR && "-->".equals(t.getLexeme())));
    }

    @Test
    void classMemberLines() {
        List<Token> tokens = tokenize("+metodo(parametro) : void");
        assertEquals(TokenTypes.OPERATOR, tokens.get(0).getType());
        assertEquals("+", tokens.get(0).getLexeme());
        assertEquals(TokenTypes.IDENTIFIER, tokens.get(1).getType());
        assertEquals("metodo", tokens.get(1).getLexeme());
    }

    @Test
    void unterminatedStringDoesNotThrow() {
        List<Token> tokens = tokenize("A[\"testo non chiuso");
        assertFalse(tokens.isEmpty());
        assertEquals(TokenTypes.LITERAL_STRING_DOUBLE_QUOTE, tokens.get(tokens.size() - 1).getType());
    }

    @Test
    void hexColorsAndNumbersAreTokenized() {
        List<Token> tokens = tokenize("classDef c fill:#ede9fe,stroke-width:2px;");
        assertTrue(tokens.stream().anyMatch(t -> t.getType() == TokenTypes.LITERAL_NUMBER_DECIMAL_INT && "2".equals(t.getLexeme())));
        assertEquals(TokenTypes.RESERVED_WORD, tokens.get(0).getType());
        assertEquals("classDef", tokens.get(0).getLexeme());
    }

    @Test
    void keywordOnlyAtStartOfLine() {
        List<Token> tokens = tokenize("A --> class");
        assertEquals(TokenTypes.IDENTIFIER, tokens.get(0).getType());
        assertEquals(TokenTypes.IDENTIFIER, single("A --> class", 4).getType());
        assertEquals("class", single("A --> class", 4).getLexeme());
    }
}
