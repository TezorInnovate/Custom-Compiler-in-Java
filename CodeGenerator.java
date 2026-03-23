import java.util.*;

/**
 * ============================================================
 *  CodeGenerator.java  —  Phase 6 : Target Code Generation
 * ============================================================
 *  Translates the optimized 3-Address Code into x86-style
 *  pseudo-assembly with simple register allocation.
 *
 *  Output format:
 *    .data       — variable declarations
 *    .code       — instruction sequence
 *    main:       — entry point
 *    MOV Ri, v   — load immediate or from memory
 *    MOV [x], Ri — store to memory
 *    ADD/SUB/
 *    MUL/DIV Ri,Rj
 *    CMP Ri, Rj  — compare (sets flags)
 *    JE/JNE/JL/
 *    JG/JLE/JGE  — conditional jumps
 *    JMP label   — unconditional jump
 *    label:      — label definition
 *    MOV AX, v   — load return value into AX
 *    RET         — return
 *    HLT         — halt
 *
 *  Register allocator: each unique variable / temp gets its
 *  own symbolic register R0, R1, ... on first use.
 * ============================================================
 */
public class CodeGenerator {

    private final List<String>    code    = new ArrayList<>();
    private int                   regCount = 0;
    private final Map<String,String> varReg  = new LinkedHashMap<>();

    // ── Public API ─────────────────────────────────────────

    public List<String> generate(List<IRInstruction> ir) {

        // Collect all user-level variable names for .data section
        Set<String> vars = collectVars(ir);

        // .data section
        code.add("; ── Target Code (x86-like pseudo-assembly) ──────────────");
        code.add(".data");
        for (String v : vars)
            code.add("  " + v + "  DW  0");
        code.add("");
        code.add(".code");
        code.add("main:");

        // Translate each IR instruction
        for (IRInstruction ins : ir)
            translateInstruction(ins);

        code.add("  HLT");
        return Collections.unmodifiableList(code);
    }

    // ── Instruction translator ─────────────────────────────

    private void translateInstruction(IRInstruction ins) {
        switch (ins.kind) {

            case "label":
                code.add(ins.result + ":");
                break;

            case "assign": {
                String reg = allocReg(ins.result);
                if (isNumeric(ins.arg1)) {
                    // immediate load
                    code.add("  MOV " + reg + ", " + ins.arg1);
                } else {
                    // load from memory
                    code.add("  MOV " + reg + ", [" + ins.arg1 + "]");
                }
                // store to memory (only user vars, not temps)
                if (!ins.result.startsWith("t"))
                    code.add("  MOV [" + ins.result + "], " + reg);
                break;
            }

            case "binop": {
                String ra = allocReg(ins.arg1);
                String rb = allocReg(ins.arg2);
                String rt = "R" + regCount++;
                varReg.put(ins.result, rt);

                // Load both operands
                code.add("  MOV " + ra + ", " + operand(ins.arg1));
                code.add("  MOV " + rb + ", " + operand(ins.arg2));

                // Emit the arithmetic instruction
                String asmOp = arithmeticOp(ins.op);
                code.add("  " + asmOp + " " + ra + ", " + rb);
                code.add("  MOV " + rt + ", " + ra);
                break;
            }

            case "ifgoto": {
                String ra = "R" + regCount++;
                String rb = "R" + regCount++;
                code.add("  MOV " + ra + ", " + operand(ins.arg1));
                code.add("  MOV " + rb + ", " + operand(ins.arg2));
                code.add("  CMP " + ra + ", " + rb);
                code.add("  " + relToJmp(ins.op) + " " + ins.result);
                break;
            }

            case "goto":
                code.add("  JMP " + ins.result);
                break;

            case "return":
                if (ins.arg1 != null)
                    code.add("  MOV AX, " + operand(ins.arg1));
                code.add("  RET");
                break;
        }
    }

    // ── Helpers ────────────────────────────────────────────

    /** Collect variable names (non-temp names that are written). */
    private Set<String> collectVars(List<IRInstruction> ir) {
        Set<String> vars = new LinkedHashSet<>();
        for (IRInstruction ins : ir)
            if (ins.result != null
                    && !ins.result.startsWith("t")
                    && !ins.result.startsWith("L"))
                vars.add(ins.result);
        return vars;
    }

    /** Return either an immediate or a memory reference string. */
    private String operand(String s) {
        if (s == null)      return "0";
        if (isNumeric(s))   return s;           // immediate
        if (varReg.containsKey(s)) return varReg.get(s);  // already in a register
        return "[" + s + "]";                  // memory reference
    }

    private String allocReg(String name) {
        if (varReg.containsKey(name)) return varReg.get(name);
        String r = "R" + regCount++;
        varReg.put(name, r);
        return r;
    }

    private boolean isNumeric(String s) {
        if (s == null) return false;
        try { Double.parseDouble(s); return true; }
        catch (NumberFormatException e) { return false; }
    }

    private String arithmeticOp(String op) {
        switch (op) {
            case "+": return "ADD";
            case "-": return "SUB";
            case "*": return "MUL";
            case "/": return "DIV";
            default:  return "CMP";
        }
    }

    private String relToJmp(String op) {
        switch (op) {
            case "==": return "JE";
            case "!=": return "JNE";
            case "<":  return "JL";
            case ">":  return "JG";
            case "<=": return "JLE";
            case ">=": return "JGE";
            default:   return "JMP";
        }
    }
}
