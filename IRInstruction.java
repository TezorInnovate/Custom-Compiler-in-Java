/**
 * ============================================================
 *  IRInstruction.java  —  A single 3-Address Code instruction
 * ============================================================
 *  Used by IRGenerator (Phase 4), Optimizer (Phase 5), and
 *  CodeGenerator (Phase 6).
 *
 *  Kinds:
 *    assign   result = arg1
 *    binop    result = arg1 op arg2
 *    ifgoto   if arg1 op arg2 goto result
 *    goto     goto result
 *    label    result:
 *    return   return arg1
 * ============================================================
 */
public class IRInstruction {

    public final String kind;    // "assign" | "binop" | "ifgoto" | "goto" | "label" | "return"
    public final String result;  // destination / label name
    public final String op;      // operator (null for assign/label/goto/return)
    public final String arg1;    // first operand
    public final String arg2;    // second operand (null for unary ops)

    public IRInstruction(String kind, String result, String op,
                         String arg1, String arg2) {
        this.kind   = kind;
        this.result = result;
        this.op     = op;
        this.arg1   = arg1;
        this.arg2   = arg2;
    }

    @Override
    public String toString() {
        switch (kind) {
            case "assign":  return result + " = " + arg1;
            case "binop":   return result + " = " + arg1 + " " + op + " " + arg2;
            case "ifgoto":  return "if " + arg1 + " " + op + " " + arg2 + " goto " + result;
            case "goto":    return "goto " + result;
            case "label":   return result + ":";
            case "return":  return "return" + (arg1 != null ? " " + arg1 : "");
            default:        return kind + " " + result;
        }
    }
}
