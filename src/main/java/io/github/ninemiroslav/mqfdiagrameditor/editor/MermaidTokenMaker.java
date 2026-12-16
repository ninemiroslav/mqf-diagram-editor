package io.github.ninemiroslav.mqfdiagrameditor.editor;

import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenMakerBase;
import org.fife.ui.rsyntaxtextarea.TokenTypes;

import javax.swing.text.Segment;
import java.util.Set;

/**
 * Tokenizer leggero per la sintassi Mermaid.
 *
 * <p>Evidenzia commenti, stringhe, parole chiave, numeri, operatori/frecce e
 * separatori. È volutamente basato su una singola scansione lineare per riga,
 * così il costo di evidenziazione resta trascurabile anche durante la digitazione.</p>
 */
public final class MermaidTokenMaker extends TokenMakerBase implements TokenTypes {

    private static final Set<String> KEYWORDS = Set.of(
            // Tipi di diagramma
            "flowchart", "flowchart-elk", "graph", "sequenceDiagram", "classDiagram", "classDiagram-v2",
            "stateDiagram", "stateDiagram-v2", "erDiagram", "journey", "gantt", "pie",
            "requirementDiagram", "gitGraph", "C4Context", "C4Container", "C4Component", "C4Dynamic",
            "C4Deployment", "mindmap", "timeline", "quadrantChart", "xychart-beta", "sankey-beta",
            "block-beta", "packet-beta", "architecture-beta", "kanban", "zenuml",
            // Struttura
            "subgraph", "end", "direction", "classDef", "class", "style", "linkStyle", "click",
            "callback", "call", "href", "participant", "actor", "create", "destroy", "autonumber",
            "activate", "deactivate", "note", "loop", "alt", "else", "opt", "par", "and", "critical",
            "break", "rect", "box", "title", "section", "dateFormat", "axisFormat", "excludes",
            "includes", "todayMarker", "tickInterval", "weekday", "weekend", "accTitle", "accDescr",
            "showData", "commit", "branch", "checkout", "merge", "cherry-pick", "reset", "switch",
            "order", "namespace", "requirement", "element", "satisfies", "derives", "refines",
            "traces", "copies", "verifies", "contains", "concern", "fork", "join", "as", "elseif",
            "option", "properties", "details", "link", "space"
    );

    @Override
    public Token getTokenList(Segment text, int initialTokenType, int startOffset) {
        resetTokenList();

        char[] array = text.array;
        int offset = text.offset;
        int end = offset + text.count;
        if (text.count <= 0) {
            addNullToken();
            return firstToken;
        }

        int firstNonWs = offset;
        while (firstNonWs < end && Character.isWhitespace(array[firstNonWs])) {
            firstNonWs++;
        }
        if (firstNonWs == end) {
            add(array, offset, end - 1, WHITESPACE, startOffset, offset);
            addNullToken();
            return firstToken;
        }

        // Commenti e direttive occupano l'intera riga.
        if (startsWith(array, firstNonWs, end, "%%{")) {
            add(array, offset, firstNonWs - 1, WHITESPACE, startOffset, offset);
            add(array, firstNonWs, end - 1, PREPROCESSOR, startOffset, offset);
            addNullToken();
            return firstToken;
        }
        if (startsWith(array, firstNonWs, end, "%%")) {
            add(array, offset, firstNonWs - 1, WHITESPACE, startOffset, offset);
            add(array, firstNonWs, end - 1, COMMENT_EOL, startOffset, offset);
            addNullToken();
            return firstToken;
        }

        int i = offset;

        // La prima parola della riga può essere una parola chiave (anche con trattino, es. stateDiagram-v2).
        int kwStart = firstNonWs;
        int kwEnd = kwStart;
        while (kwEnd < end && (isWordChar(array[kwEnd]) || array[kwEnd] == '-')) {
            kwEnd++;
        }
        if (kwEnd > kwStart && KEYWORDS.contains(new String(array, kwStart, kwEnd - kwStart))) {
            add(array, offset, kwStart - 1, WHITESPACE, startOffset, offset);
            add(array, kwStart, kwEnd - 1, RESERVED_WORD, startOffset, offset);
            i = kwEnd;
        }

        while (i < end) {
            char c = array[i];
            int start = i;
            int type;

            if (c == '"') {
                i++;
                while (i < end) {
                    char q = array[i];
                    if (q == '\\' && i + 1 < end) {
                        i += 2;
                    } else if (q == '"') {
                        i++;
                        break;
                    } else {
                        i++;
                    }
                }
                type = LITERAL_STRING_DOUBLE_QUOTE;
            } else if (c == '%' && i + 1 < end && array[i + 1] == '%') {
                i = end;
                type = COMMENT_EOL;
            } else if (Character.isWhitespace(c)) {
                i++;
                while (i < end && Character.isWhitespace(array[i])) {
                    i++;
                }
                type = WHITESPACE;
            } else if (isOperatorChar(c)) {
                i++;
                while (i < end && isOperatorChar(array[i])) {
                    i++;
                }
                type = OPERATOR;
            } else if (Character.isDigit(c)) {
                i++;
                while (i < end && (Character.isDigit(array[i]) || array[i] == '.' || array[i] == '%')) {
                    i++;
                }
                type = LITERAL_NUMBER_DECIMAL_INT;
            } else if (isSeparator(c)) {
                i++;
                type = SEPARATOR;
            } else if (isWordChar(c)) {
                i++;
                while (i < end && isWordChar(array[i])) {
                    i++;
                }
                type = IDENTIFIER;
            } else {
                i++;
                type = IDENTIFIER;
            }

            add(array, start, i - 1, type, startOffset, offset);
        }

        addNullToken();
        return firstToken;
    }

    @Override
    public String[] getLineCommentStartAndEnd(int languageIndex) {
        return new String[]{"%%", null};
    }

    @Override
    public boolean isIdentifierChar(int languageIndex, char ch) {
        return isWordChar(ch);
    }

    private void add(char[] array, int start, int endInclusive, int type, int startOffset, int segmentOffset) {
        if (endInclusive < start) {
            return;
        }
        addToken(array, start, endInclusive, type, startOffset + (start - segmentOffset));
    }

    private static boolean startsWith(char[] array, int start, int end, String prefix) {
        if (start + prefix.length() > end) {
            return false;
        }
        for (int k = 0; k < prefix.length(); k++) {
            if (array[start + k] != prefix.charAt(k)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static boolean isOperatorChar(char c) {
        return switch (c) {
            case '-', '.', '=', '>', '<', '~', '+', '*', '!', '/', '\\', '@', '?', '^', '$', '%', '#' -> true;
            default -> false;
        };
    }

    private static boolean isSeparator(char c) {
        return switch (c) {
            case '[', ']', '(', ')', '{', '}', '|', ':', ';', ',', '&' -> true;
            default -> false;
        };
    }
}
