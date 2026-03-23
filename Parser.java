import java.util.*;

/**
 * ============================================================
 *  Parser.java  —  Phase 2 : Syntax Analysis
 * ============================================================
 *  Consumes a flat Token list produced by the Lexer and builds
 *  a typed Abstract Syntax Tree (AST) using recursive-descent
 *  parsing.
 *
 *  Grammar (simplified):
 *
 *    program     → statement*  EOF
 *    statement   → varDecl | ifStmt | returnStmt | block | exprStmt
 *    varDecl     → ( 'int' | 'float' ) IDENTIFIER ( '=' expr )? ';'
 *    ifStmt      → 'if' '(' expr ')' statement ( 'else' statement )?
 *    returnStmt  → 'return' expr? ';'
 *    block       → '{' statement* '}'
 *    exprStmt    → ( IDENTIFIER '=' expr ';' ) | ( expr ';' )
 *    expr        → comparison
 *    comparison  → addSub ( ( '==' | '!=' | '<' | '>' | '<=' | '>=' ) addSub )*
 *    addSub      → mulDiv  ( ( '+' | '-' ) mulDiv  )*
 *    mulDiv      → primary ( ( '*' | '/' ) primary )*
 *    primary     → NUMBER | IDENTIFIER | '(' expr ')' | '-' primary
 * ============================================================
 */
public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ── Public API ─────────────────────────────────────────

    public ASTNode.ProgramNode parseProgram() {
        ASTNode.ProgramNode prog = new ASTNode.ProgramNode();
        while (!check(TokenType.EOF))
            prog.declarations.add(parseStatement());
        return prog;
    }

    // ── Statement parsers ──────────────────────────────────

    private ASTNode parseStatement() {
        if (isTypeKeyword())         return parseVarDecl();
        if (check(TokenType.IF))     return parseIf();
        if (check(TokenType.RETURN)) return parseReturn();
        if (check(TokenType.LBRACE)) return parseBlock();
        return parseExprStatement();
    }

    private ASTNode.VarDeclNode parseVarDecl() {
        String dtype = advance().value;                        // 'int' or 'float'
        String name  = expect(TokenType.IDENTIFIER).value;

        ASTNode init = null;
        if (check(TokenType.ASSIGN)) {
            advance();
            init = parseExpr();
        }
        expect(TokenType.SEMICOLON);
        return new ASTNode.VarDeclNode(dtype, name, init);
    }

    private ASTNode.IfNode parseIf() {
        expect(TokenType.IF);
        expect(TokenType.LPAREN);
        ASTNode cond = parseExpr();
        expect(TokenType.RPAREN);

        ASTNode then = parseStatement();
        ASTNode els  = null;
        if (check(TokenType.ELSE)) {
            advance();
            els = parseStatement();
        }
        return new ASTNode.IfNode(cond, then, els);
    }

    private ASTNode.ReturnNode parseReturn() {
        expect(TokenType.RETURN);
        ASTNode val = null;
        if (!check(TokenType.SEMICOLON))
            val = parseExpr();
        expect(TokenType.SEMICOLON);
        return new ASTNode.ReturnNode(val);
    }

    private ASTNode.BlockNode parseBlock() {
        expect(TokenType.LBRACE);
        ASTNode.BlockNode block = new ASTNode.BlockNode();
        while (!check(TokenType.RBRACE) && !check(TokenType.EOF))
            block.stmts.add(parseStatement());
        expect(TokenType.RBRACE);
        return block;
    }

    /** Either   IDENTIFIER = expr ;   or   expr ; */
    private ASTNode parseExprStatement() {
        if (check(TokenType.IDENTIFIER)) {
            Token id = advance();
            if (check(TokenType.ASSIGN)) {
                advance();
                ASTNode val = parseExpr();
                expect(TokenType.SEMICOLON);
                return new ASTNode.AssignNode(id.value, val);
            }
            // not an assignment — rewind and parse as expression
            pos--;
        }
        ASTNode expr = parseExpr();
        expect(TokenType.SEMICOLON);
        return expr;
    }

    // ── Expression parsers (precedence climbing) ───────────

    private ASTNode parseExpr() {
        return parseComparison();
    }

    private ASTNode parseComparison() {
        ASTNode left = parseAddSub();
        while (check(TokenType.EQ)  || check(TokenType.NEQ) ||
               check(TokenType.LT)  || check(TokenType.GT)  ||
               check(TokenType.LTE) || check(TokenType.GTE)) {
            String op = advance().value;
            left = new ASTNode.BinOpNode(op, left, parseAddSub());
        }
        return left;
    }

    private ASTNode parseAddSub() {
        ASTNode left = parseMulDiv();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            String op = advance().value;
            left = new ASTNode.BinOpNode(op, left, parseMulDiv());
        }
        return left;
    }

    private ASTNode parseMulDiv() {
        ASTNode left = parsePrimary();
        while (check(TokenType.MULTIPLY) || check(TokenType.DIVIDE)) {
            String op = advance().value;
            left = new ASTNode.BinOpNode(op, left, parsePrimary());
        }
        return left;
    }

    private ASTNode parsePrimary() {
        if (check(TokenType.INTEGER_LITERAL) || check(TokenType.FLOAT_LITERAL))
            return new ASTNode.NumberNode(advance().value);

        if (check(TokenType.IDENTIFIER))
            return new ASTNode.IdentNode(advance().value);

        if (check(TokenType.LPAREN)) {
            advance();
            ASTNode expr = parseExpr();
            expect(TokenType.RPAREN);
            return expr;
        }

        // Unary minus  -expr  →  (-1) * expr
        if (check(TokenType.MINUS)) {
            advance();
            return new ASTNode.BinOpNode("*",
                    new ASTNode.NumberNode("-1"), parsePrimary());
        }

        throw new RuntimeException(
            "Unexpected token: " + peek() + " at line " + peek().line);
    }

    // ── Utility ────────────────────────────────────────────

    private boolean isTypeKeyword() {
        return check(TokenType.INT) || check(TokenType.FLOAT);
    }

    private Token peek()    { return tokens.get(pos); }
    private Token advance() { return tokens.get(pos++); }

    private boolean check(TokenType t) {
        return peek().type == t;
    }

    private Token expect(TokenType t) {
        if (!check(t))
            throw new RuntimeException(
                "Syntax Error: Expected " + t
                + " but got '" + peek().value
                + "' at line " + peek().line);
        return advance();
    }
}
