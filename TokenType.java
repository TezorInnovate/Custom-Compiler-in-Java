/**
 * ============================================================
 *  TokenType.java  —  All token categories for the Mini Compiler
 * ============================================================
 *  Keywords  : int, float, if, else, return
 *  Operators : + - * / = == != < > <= >=
 *  Literals  : integer, float
 * ============================================================
 */
public enum TokenType {

    // ── 5 Keywords ─────────────────────────────────────────
    INT, FLOAT, IF, ELSE, RETURN,

    // ── Literals ───────────────────────────────────────────
    INTEGER_LITERAL,
    FLOAT_LITERAL,

    // ── Identifiers (a, b, c, x, y, ...) ──────────────────
    IDENTIFIER,

    // ── Arithmetic Operators ───────────────────────────────
    PLUS, MINUS, MULTIPLY, DIVIDE,

    // ── Relational / Assignment Operators ──────────────────
    ASSIGN,   // =
    EQ,       // ==
    NEQ,      // !=
    LT,       // <
    GT,       // >
    LTE,      // <=
    GTE,      // >=

    // ── Punctuation ────────────────────────────────────────
    LPAREN, RPAREN,     // ( )
    LBRACE, RBRACE,     // { }
    SEMICOLON,          // ;
    COMMA,              // ,

    // ── Special ────────────────────────────────────────────
    EOF
}
