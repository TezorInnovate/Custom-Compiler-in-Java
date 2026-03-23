import java.util.*;

/**
 * ============================================================
 *  Lexer.java  —  Phase 1 : Lexical Analysis
 * ============================================================
 *  Reads raw source code character-by-character and produces
 *  a flat list of Token objects.
 *
 *  Handles:
 *    • 5 keywords  : int  float  if  else  return
 *    • Identifiers : a-z, A-Z, _, digits (after first char)
 *    • Literals    : integer (42) and float (3.14)
 *    • Operators   : + - * / = == != < > <= >=
 *    • Punctuation : ( ) { } ; ,
 *    • Comments    : // single-line
 * ============================================================
 */
public class Lexer {

    private final String src;
    private int pos  = 0;
    private int line = 1;

    /** Reserved keyword → TokenType mapping */
    private static final Map<String, TokenType> KEYWORDS = new LinkedHashMap<>();
    static {
        KEYWORDS.put("int",    TokenType.INT);
        KEYWORDS.put("float",  TokenType.FLOAT);
        KEYWORDS.put("if",     TokenType.IF);
        KEYWORDS.put("else",   TokenType.ELSE);
        KEYWORDS.put("return", TokenType.RETURN);
    }

    public Lexer(String src) {
        this.src = src;
    }

    // ── Public API ─────────────────────────────────────────

    /**
     * Scan the entire source and return all tokens.
     * Always ends with a single EOF token.
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < src.length()) {
            skipWhitespaceAndComments();
            if (pos >= src.length()) break;

            char c = peek();

            if (Character.isDigit(c))
                tokens.add(readNumber());
            else if (Character.isLetter(c) || c == '_')
                tokens.add(readIdentOrKeyword());
            else
                tokens.add(readOperatorOrPunct());
        }

        tokens.add(new Token(TokenType.EOF, "EOF", line));
        return tokens;
    }

    // ── Helpers ────────────────────────────────────────────

    private char peek() {
        return pos < src.length() ? src.charAt(pos) : '\0';
    }

    private char peekNext() {
        return (pos + 1) < src.length() ? src.charAt(pos + 1) : '\0';
    }

    private char advance() {
        return src.charAt(pos++);
    }

    private void skipWhitespaceAndComments() {
        while (pos < src.length()) {
            char c = peek();
            if (c == '\n') {
                line++;
                pos++;
            } else if (Character.isWhitespace(c)) {
                pos++;
            } else if (c == '/' && peekNext() == '/') {
                // single-line comment — skip until newline
                while (pos < src.length() && peek() != '\n') pos++;
            } else {
                break;
            }
        }
    }

    private Token readNumber() {
        int start = pos;
        boolean hasDot = false;

        while (pos < src.length() && (Character.isDigit(peek()) || peek() == '.')) {
            if (peek() == '.') {
                if (hasDot) break;   // second dot → stop
                hasDot = true;
            }
            pos++;
        }

        String num = src.substring(start, pos);
        TokenType type = hasDot ? TokenType.FLOAT_LITERAL : TokenType.INTEGER_LITERAL;
        return new Token(type, num, line);
    }

    private Token readIdentOrKeyword() {
        int start = pos;
        while (pos < src.length() && (Character.isLetterOrDigit(peek()) || peek() == '_'))
            pos++;

        String word = src.substring(start, pos);
        TokenType type = KEYWORDS.getOrDefault(word, TokenType.IDENTIFIER);
        return new Token(type, word, line);
    }

    private Token readOperatorOrPunct() {
        char c = advance();
        switch (c) {
            case '+': return new Token(TokenType.PLUS,      "+",  line);
            case '-': return new Token(TokenType.MINUS,     "-",  line);
            case '*': return new Token(TokenType.MULTIPLY,  "*",  line);
            case '/': return new Token(TokenType.DIVIDE,    "/",  line);
            case '(': return new Token(TokenType.LPAREN,    "(",  line);
            case ')': return new Token(TokenType.RPAREN,    ")",  line);
            case '{': return new Token(TokenType.LBRACE,    "{",  line);
            case '}': return new Token(TokenType.RBRACE,    "}",  line);
            case ';': return new Token(TokenType.SEMICOLON, ";",  line);
            case ',': return new Token(TokenType.COMMA,     ",",  line);
            case '=':
                if (peek() == '=') { pos++; return new Token(TokenType.EQ,  "==", line); }
                return new Token(TokenType.ASSIGN, "=", line);
            case '!':
                if (peek() == '=') { pos++; return new Token(TokenType.NEQ, "!=", line); }
                throw new RuntimeException("Unexpected character '!' at line " + line);
            case '<':
                if (peek() == '=') { pos++; return new Token(TokenType.LTE, "<=", line); }
                return new Token(TokenType.LT, "<", line);
            case '>':
                if (peek() == '=') { pos++; return new Token(TokenType.GTE, ">=", line); }
                return new Token(TokenType.GT, ">", line);
            default:
                throw new RuntimeException(
                    "Unknown character '" + c + "' at line " + line);
        }
    }
}
