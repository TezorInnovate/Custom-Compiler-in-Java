/**
 * ============================================================
 *  Token.java  —  A single lexical token
 * ============================================================
 *  Holds the token's type, its raw string value, and the
 *  source-line where it was found (for error messages).
 * ============================================================
 */
public class Token {

    public final TokenType type;
    public final String    value;
    public final int       line;

    public Token(TokenType type, String value, int line) {
        this.type  = type;
        this.value = value;
        this.line  = line;
    }

    @Override
    public String toString() {
        return String.format("Token(%-20s  %-14s  line %d)",
                type, "\"" + value + "\"", line);
    }
}
