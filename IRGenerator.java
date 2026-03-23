import java.util.*;

/**
 * ============================================================
 *  IRGenerator.java  —  Phase 4 : Intermediate Code Generation
 * ============================================================
 *  Walks the AST and produces a linear list of 3-Address Code
 *  (TAC) instructions.
 *
 *  Strategy:
 *    • Every sub-expression gets a fresh temporary  t0, t1, ...
 *    • Branches use generated labels  L0, L1, ...
 *    • if-else is lowered to:
 *        ifgoto  (true-label)
 *        goto    (false-label)
 *        true-label:  (then block)
 *        goto    (end-label)
 *        false-label: (else block)
 *        end-label:
 * ============================================================
 */
public class IRGenerator {

    private final List<IRInstruction> ir         = new ArrayList<>();
    private int tempCount  = 0;
    private int labelCount = 0;

    // ── Public API ─────────────────────────────────────────

    public List<IRInstruction> generate(ASTNode root) {
        genNode(root);
        return Collections.unmodifiableList(ir);
    }

    // ── Code-generation visitor ────────────────────────────

    /** Returns the "place" where the result of this node lives
     *  (a temp name, a variable name, or a literal string). */
    private String genNode(ASTNode node) {

        // ── Program ───────────────────────────────────────
        if (node instanceof ASTNode.ProgramNode) {
            for (ASTNode decl : ((ASTNode.ProgramNode) node).declarations)
                genNode(decl);
            return null;
        }

        // ── Variable declaration ──────────────────────────
        if (node instanceof ASTNode.VarDeclNode) {
            ASTNode.VarDeclNode v = (ASTNode.VarDeclNode) node;
            String src = (v.init != null) ? genNode(v.init) : "0";
            emit("assign", v.name, null, src, null);
            return v.name;
        }

        // ── Assignment ────────────────────────────────────
        if (node instanceof ASTNode.AssignNode) {
            ASTNode.AssignNode a = (ASTNode.AssignNode) node;
            String src = genNode(a.value);
            emit("assign", a.name, null, src, null);
            return a.name;
        }

        // ── Binary operation ──────────────────────────────
        if (node instanceof ASTNode.BinOpNode) {
            ASTNode.BinOpNode b = (ASTNode.BinOpNode) node;
            String l = genNode(b.left);
            String r = genNode(b.right);
            String t = newTemp();
            emit("binop", t, b.op, l, r);
            return t;
        }

        // ── If statement ──────────────────────────────────
        if (node instanceof ASTNode.IfNode) {
            ASTNode.IfNode ifNode = (ASTNode.IfNode) node;

            String trueLabel  = newLabel();
            String falseLabel = newLabel();
            String endLabel   = newLabel();

            // Emit conditional branch
            if (ifNode.condition instanceof ASTNode.BinOpNode) {
                ASTNode.BinOpNode cond = (ASTNode.BinOpNode) ifNode.condition;
                String l = genNode(cond.left);
                String r = genNode(cond.right);
                emit("ifgoto", trueLabel, cond.op, l, r);
            } else {
                // Treat any non-zero value as true
                String c = genNode(ifNode.condition);
                emit("ifgoto", trueLabel, "!=", c, "0");
            }

            emit("goto",  falseLabel, null, null, null);
            emit("label", trueLabel,  null, null, null);
            genNode(ifNode.thenBranch);
            emit("goto",  endLabel,   null, null, null);
            emit("label", falseLabel, null, null, null);
            if (ifNode.elseBranch != null)
                genNode(ifNode.elseBranch);
            emit("label", endLabel,   null, null, null);
            return null;
        }

        // ── Block ─────────────────────────────────────────
        if (node instanceof ASTNode.BlockNode) {
            for (ASTNode stmt : ((ASTNode.BlockNode) node).stmts)
                genNode(stmt);
            return null;
        }

        // ── Return ────────────────────────────────────────
        if (node instanceof ASTNode.ReturnNode) {
            ASTNode.ReturnNode r = (ASTNode.ReturnNode) node;
            String val = (r.value != null) ? genNode(r.value) : null;
            emit("return", null, null, val, null);
            return null;
        }

        // ── Literals & identifiers ────────────────────────
        if (node instanceof ASTNode.NumberNode)
            return ((ASTNode.NumberNode) node).value;

        if (node instanceof ASTNode.IdentNode)
            return ((ASTNode.IdentNode) node).name;

        return null;
    }

    // ── Helpers ────────────────────────────────────────────

    private void emit(String kind, String result, String op,
                      String arg1, String arg2) {
        ir.add(new IRInstruction(kind, result, op, arg1, arg2));
    }

    private String newTemp()  { return "t" + (tempCount++);  }
    private String newLabel() { return "L" + (labelCount++); }
}
