import java.util.*;

/**
 * ============================================================
 *  SemanticAnalyzer.java  —  Phase 3 : Semantic Analysis
 * ============================================================
 *  Walks the AST and performs:
 *    1. Symbol-table construction  (name → type)
 *    2. Use-before-declaration detection
 *    3. Duplicate-declaration detection
 *    4. Type-compatibility checking  (warns on mismatch)
 *
 *  Inner class SymbolTable is also used by IRGenerator.
 * ============================================================
 */
public class SemanticAnalyzer {

    // ══════════════════════════════════════════════════════
    //  SymbolTable  (also imported by IRGenerator)
    // ══════════════════════════════════════════════════════
    public static class SymbolTable {

        private final Map<String, String> table = new LinkedHashMap<>();

        /** Declare a new variable; throws on duplicate. */
        public void declare(String name, String type) {
            if (table.containsKey(name))
                throw new RuntimeException(
                    "Semantic Error: Variable '" + name + "' is already declared.");
            table.put(name, type);
        }

        /** Return the type of a declared variable; throws on missing. */
        public String lookup(String name) {
            if (!table.containsKey(name))
                throw new RuntimeException(
                    "Semantic Error: Variable '" + name + "' used before declaration.");
            return table.get(name);
        }

        public boolean exists(String name) {
            return table.containsKey(name);
        }

        /** Pretty-print the symbol table. */
        public void print() {
            System.out.println("  ┌─────────────────┬─────────────┐");
            System.out.println("  │ Name            │ Type        │");
            System.out.println("  ├─────────────────┼─────────────┤");
            for (Map.Entry<String, String> e : table.entrySet())
                System.out.printf("  │ %-15s │ %-11s │%n", e.getKey(), e.getValue());
            System.out.println("  └─────────────────┴─────────────┘");
        }
    }

    // ══════════════════════════════════════════════════════
    //  SemanticAnalyzer
    // ══════════════════════════════════════════════════════

    private final SymbolTable  symTable = new SymbolTable();
    private final List<String> warnings = new ArrayList<>();

    /** Run semantic analysis; returns the populated symbol table. */
    public SymbolTable analyze(ASTNode root) {
        visit(root);
        return symTable;
    }

    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    // ── AST visitor ────────────────────────────────────────

    private String visit(ASTNode node) {

        if (node instanceof ASTNode.ProgramNode) {
            for (ASTNode decl : ((ASTNode.ProgramNode) node).declarations)
                visit(decl);
            return "void";
        }

        if (node instanceof ASTNode.VarDeclNode) {
            ASTNode.VarDeclNode v = (ASTNode.VarDeclNode) node;
            symTable.declare(v.name, v.dataType);
            if (v.init != null) {
                String exprType = visit(v.init);
                if (!typesCompatible(v.dataType, exprType))
                    warn("Type mismatch: assigning " + exprType
                         + " to " + v.dataType + " variable '" + v.name + "'");
            }
            return "void";
        }

        if (node instanceof ASTNode.AssignNode) {
            ASTNode.AssignNode a = (ASTNode.AssignNode) node;
            String varType  = symTable.lookup(a.name);
            String exprType = visit(a.value);
            if (!typesCompatible(varType, exprType))
                warn("Type mismatch in assignment to '" + a.name + "': "
                     + exprType + " → " + varType);
            return "void";
        }

        if (node instanceof ASTNode.IfNode) {
            ASTNode.IfNode i = (ASTNode.IfNode) node;
            visit(i.condition);
            visit(i.thenBranch);
            if (i.elseBranch != null) visit(i.elseBranch);
            return "void";
        }

        if (node instanceof ASTNode.BlockNode) {
            for (ASTNode stmt : ((ASTNode.BlockNode) node).stmts)
                visit(stmt);
            return "void";
        }

        if (node instanceof ASTNode.ReturnNode) {
            ASTNode.ReturnNode r = (ASTNode.ReturnNode) node;
            return r.value != null ? visit(r.value) : "void";
        }

        if (node instanceof ASTNode.BinOpNode) {
            ASTNode.BinOpNode b = (ASTNode.BinOpNode) node;
            String lt = visit(b.left);
            String rt = visit(b.right);
            // float wins over int
            return (lt.equals("float") || rt.equals("float")) ? "float" : "int";
        }

        if (node instanceof ASTNode.IdentNode) {
            return symTable.lookup(((ASTNode.IdentNode) node).name);
        }

        if (node instanceof ASTNode.NumberNode) {
            String v = ((ASTNode.NumberNode) node).value;
            return v.contains(".") ? "float" : "int";
        }

        return "void";
    }

    // ── Helpers ────────────────────────────────────────────

    private boolean typesCompatible(String declared, String actual) {
        if (declared.equals(actual)) return true;
        // assigning int to float is acceptable (widening)
        if (declared.equals("float") && actual.equals("int")) return true;
        return false;
    }

    private void warn(String msg) {
        warnings.add(msg);
        System.out.println("  ⚠  Warning: " + msg);
    }
}
