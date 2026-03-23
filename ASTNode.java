import java.util.*;

/**
 * ============================================================
 *  ASTNode.java  —  Abstract Syntax Tree node hierarchy
 * ============================================================
 *  All node types used by the Parser (Phase 2) and consumed
 *  by Semantic Analysis (Phase 3) and IR Generation (Phase 4).
 *
 *  Nodes:
 *    ProgramNode   — root, list of statements
 *    VarDeclNode   — type name = expr ;
 *    AssignNode    — name = expr ;
 *    IfNode        — if ( cond ) then [ else ]
 *    ReturnNode    — return expr ;
 *    BlockNode     — { stmts... }
 *    BinOpNode     — expr op expr
 *    NumberNode    — integer or float literal
 *    IdentNode     — identifier reference
 * ============================================================
 */
public abstract class ASTNode {

    public abstract String getType();
    public abstract void   print(String indent, boolean last);

    // ── Tree-drawing helpers ────────────────────────────────
    protected String branch(boolean last) { return last ? "└── " : "├── "; }
    protected String next(boolean last)   { return last ? "    " : "│   "; }

    // ══════════════════════════════════════════════════════
    //  Concrete node classes
    // ══════════════════════════════════════════════════════

    /** Root node — holds all top-level declarations / statements */
    public static class ProgramNode extends ASTNode {
        public List<ASTNode> declarations = new ArrayList<>();

        public String getType() { return "Program"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Program");
            for (int i = 0; i < declarations.size(); i++)
                declarations.get(i).print(
                    indent + next(last), i == declarations.size() - 1);
        }
    }

    // ──────────────────────────────────────────────────────

    /** Variable declaration:  int x = expr; */
    public static class VarDeclNode extends ASTNode {
        public String  dataType;
        public String  name;
        public ASTNode init;     // may be null

        public VarDeclNode(String dataType, String name, ASTNode init) {
            this.dataType = dataType;
            this.name     = name;
            this.init     = init;
        }

        public String getType() { return "VarDecl"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last)
                + "VarDecl [" + dataType + " " + name + "]");
            if (init != null)
                init.print(indent + next(last), true);
        }
    }

    // ──────────────────────────────────────────────────────

    /** Assignment statement:  x = expr; */
    public static class AssignNode extends ASTNode {
        public String  name;
        public ASTNode value;

        public AssignNode(String name, ASTNode value) {
            this.name  = name;
            this.value = value;
        }

        public String getType() { return "Assign"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Assign [" + name + "]");
            value.print(indent + next(last), true);
        }
    }

    // ──────────────────────────────────────────────────────

    /** if ( condition ) thenBranch [ else elseBranch ] */
    public static class IfNode extends ASTNode {
        public ASTNode condition;
        public ASTNode thenBranch;
        public ASTNode elseBranch;   // may be null

        public IfNode(ASTNode condition, ASTNode thenBranch, ASTNode elseBranch) {
            this.condition  = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }

        public String getType() { return "If"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "If");
            condition.print(  indent + next(last), false);
            thenBranch.print( indent + next(last), elseBranch == null);
            if (elseBranch != null)
                elseBranch.print(indent + next(last), true);
        }
    }

    // ──────────────────────────────────────────────────────

    /** return [ expr ]; */
    public static class ReturnNode extends ASTNode {
        public ASTNode value;   // may be null

        public ReturnNode(ASTNode value) {
            this.value = value;
        }

        public String getType() { return "Return"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Return");
            if (value != null)
                value.print(indent + next(last), true);
        }
    }

    // ──────────────────────────────────────────────────────

    /** { stmt; stmt; ... } */
    public static class BlockNode extends ASTNode {
        public List<ASTNode> stmts = new ArrayList<>();

        public String getType() { return "Block"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Block");
            for (int i = 0; i < stmts.size(); i++)
                stmts.get(i).print(
                    indent + next(last), i == stmts.size() - 1);
        }
    }

    // ──────────────────────────────────────────────────────

    /** Binary operation:  left op right */
    public static class BinOpNode extends ASTNode {
        public String  op;
        public ASTNode left;
        public ASTNode right;

        public BinOpNode(String op, ASTNode left, ASTNode right) {
            this.op    = op;
            this.left  = left;
            this.right = right;
        }

        public String getType() { return "BinOp"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "BinOp [" + op + "]");
            left.print( indent + next(last), false);
            right.print(indent + next(last), true);
        }
    }

    // ──────────────────────────────────────────────────────

    /** Numeric literal — integer or float */
    public static class NumberNode extends ASTNode {
        public String value;

        public NumberNode(String value) {
            this.value = value;
        }

        public String getType() { return "Number"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Number [" + value + "]");
        }
    }

    // ──────────────────────────────────────────────────────

    /** Identifier reference (variable use) */
    public static class IdentNode extends ASTNode {
        public String name;

        public IdentNode(String name) {
            this.name = name;
        }

        public String getType() { return "Ident"; }

        public void print(String indent, boolean last) {
            System.out.println(indent + branch(last) + "Ident [" + name + "]");
        }
    }
}
