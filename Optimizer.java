import java.util.*;

/**
 * ============================================================
 *  Optimizer.java  —  Phase 5 : Code Optimization
 * ============================================================
 *  Applies two classical optimizations to the 3-Address Code:
 *
 *  1. Constant Folding
 *       If both operands of a binop are numeric constants,
 *       evaluate the expression at compile time.
 *       Example:  t0 = 3 + 4   →   t0 = 7
 *
 *  2. Dead-Code Elimination
 *       If a temporary variable is assigned but never read
 *       anywhere else in the IR, remove its assignment.
 *       (Only temporaries tN are candidates — user variables
 *        are kept because they may be observed externally.)
 *
 *  Each transformation is logged to stdout so the output of
 *  Phase 5 shows exactly what changed.
 * ============================================================
 */
public class Optimizer {

    // ── Public API ─────────────────────────────────────────

    /**
     * Run all optimizations in order and return the
     * (possibly shorter) optimized instruction list.
     */
    public List<IRInstruction> optimize(List<IRInstruction> ir) {
        List<IRInstruction> result = new ArrayList<>(ir);
        result = constantFolding(result);
        result = eliminateDeadCode(result);
        return result;
    }

    // ── Pass 1 : Constant Folding ──────────────────────────

    private List<IRInstruction> constantFolding(List<IRInstruction> ir) {
        List<IRInstruction> out = new ArrayList<>();

        for (IRInstruction ins : ir) {
            if ("binop".equals(ins.kind)
                    && isNumeric(ins.arg1)
                    && isNumeric(ins.arg2)) {

                double a = Double.parseDouble(ins.arg1);
                double b = Double.parseDouble(ins.arg2);
                Double folded = fold(ins.op, a, b);

                if (folded != null) {
                    String val = formatNumber(folded);
                    IRInstruction replacement =
                        new IRInstruction("assign", ins.result, null, val, null);
                    out.add(replacement);
                    System.out.printf("  [Constant Folding]  %-30s  →  %s%n",
                            ins, replacement);
                    continue;
                }
            }
            out.add(ins);
        }
        return out;
    }

    private Double fold(String op, double a, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b != 0 ? a / b : null;
            default:  return null;   // relational ops — leave alone
        }
    }

    // ── Pass 2 : Dead-Code Elimination ────────────────────

    private List<IRInstruction> eliminateDeadCode(List<IRInstruction> ir) {

        // Collect every variable/temp that is READ somewhere
        Set<String> used = new HashSet<>();
        for (IRInstruction ins : ir) {
            addIfUsed(used, ins.arg1);
            addIfUsed(used, ins.arg2);
            // return and ifgoto use result as a value, not a write target
            if ("return".equals(ins.kind) && ins.arg1 != null)
                used.add(ins.arg1);
            if ("ifgoto".equals(ins.kind)) {
                used.add(ins.arg1);
                used.add(ins.arg2);
            }
        }

        List<IRInstruction> out = new ArrayList<>();
        for (IRInstruction ins : ir) {
            boolean isWrite  = "assign".equals(ins.kind) || "binop".equals(ins.kind);
            boolean isTemp   = ins.result != null && ins.result.startsWith("t");
            boolean notUsed  = ins.result != null && !used.contains(ins.result);

            if (isWrite && isTemp && notUsed) {
                System.out.printf("  [Dead Code Elim  ]  %-30s  →  REMOVED%n", ins);
            } else {
                out.add(ins);
            }
        }
        return out;
    }

    // ── Helpers ────────────────────────────────────────────

    private void addIfUsed(Set<String> used, String s) {
        if (s != null && !isNumeric(s) && !s.startsWith("L"))
            used.add(s);
    }

    private boolean isNumeric(String s) {
        if (s == null) return false;
        try { Double.parseDouble(s); return true; }
        catch (NumberFormatException e) { return false; }
    }

    private String formatNumber(double d) {
        return (d == (long) d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
