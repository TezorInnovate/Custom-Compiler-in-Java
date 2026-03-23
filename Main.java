import java.util.*;

public class Main {

    // ── Entry point ────────────────────────────────────────
    public static void main(String[] args) {

        printHeader();

        // ══════════════════════════════════════════════════
        //  USER INPUT (instead of fixed SOURCE_CODE)
        // ══════════════════════════════════════════════════
        Scanner scanner = new Scanner(System.in);
        StringBuilder sourceBuilder = new StringBuilder();

        System.out.println("Enter your source code line by line.");
        System.out.println("Type DONE on a new line when finished.\n");

        while (true) {
            String line = scanner.nextLine();
            if (line.equalsIgnoreCase("DONE")) break;
            sourceBuilder.append(line).append("\n");
        }

        String SOURCE_CODE = sourceBuilder.toString();

        System.out.println();
        System.out.println("▶  SOURCE CODE");
        System.out.println("─".repeat(64));
        System.out.println(SOURCE_CODE);

        // ══════════════════════════════════════════════════
        //  PHASE 1 — Lexical Analysis
        // ══════════════════════════════════════════════════
        banner(1, "LEXICAL ANALYSIS");

        Lexer lexer = new Lexer(SOURCE_CODE);
        List<Token> tokens = lexer.tokenize();

        System.out.println("  Token Stream:");
        System.out.println("  ┌──────────────────────────────────────────────────────────┐");
        for (Token t : tokens)
            System.out.println("  │  " + t + "  │");
        System.out.println("  └──────────────────────────────────────────────────────────┘");

        // Token frequency summary
        Map<TokenType, Integer> freq = new LinkedHashMap<>();
        for (Token t : tokens) freq.merge(t.type, 1, Integer::sum);
        System.out.println("\n  Token Frequency Summary:");
        for (Map.Entry<TokenType, Integer> e : freq.entrySet())
            System.out.printf("    %-22s : %d%n", e.getKey(), e.getValue());
        System.out.println("  Total tokens : " + tokens.size());

        // ══════════════════════════════════════════════════
        //  PHASE 2 — Syntax Analysis
        // ══════════════════════════════════════════════════
        banner(2, "SYNTAX ANALYSIS  (Abstract Syntax Tree)");

        Parser parser = new Parser(tokens);
        ASTNode.ProgramNode ast = parser.parseProgram();

        System.out.println("  Parse / Syntax Tree:");
        System.out.println();
        ast.print("  ", true);

        // ══════════════════════════════════════════════════
        //  PHASE 3 — Semantic Analysis
        // ══════════════════════════════════════════════════
        banner(3, "SEMANTIC ANALYSIS");

        SemanticAnalyzer semantic  = new SemanticAnalyzer();
        SemanticAnalyzer.SymbolTable symTable = semantic.analyze(ast);

        System.out.println("  Symbol Table:");
        symTable.print();

        List<String> warnings = semantic.getWarnings();
        if (warnings.isEmpty()) {
            System.out.println("  ✔  No semantic errors or warnings.");
        } else {
            System.out.println("  Warnings (" + warnings.size() + "):");
            for (String w : warnings)
                System.out.println("    ⚠  " + w);
        }

        // ══════════════════════════════════════════════════
        //  PHASE 4 — Intermediate Code Generation
        // ══════════════════════════════════════════════════
        banner(4, "INTERMEDIATE CODE GENERATION  (3-Address Code)");

        IRGenerator irGen = new IRGenerator();
        List<IRInstruction> ir = irGen.generate(ast);

        System.out.println("  3-Address Code (TAC):");
        printInstructions(ir);

        // ══════════════════════════════════════════════════
        //  PHASE 5 — Code Optimization
        // ══════════════════════════════════════════════════
        banner(5, "CODE OPTIMIZATION");

        System.out.println("  Applying optimizations ...");
        System.out.println();
        Optimizer optimizer = new Optimizer();
        List<IRInstruction> optimized = optimizer.optimize(ir);

        System.out.println();
        System.out.println("  Optimized 3-Address Code:");
        printInstructions(optimized);
        System.out.printf("  Instructions: %d  →  %d  (saved %d)%n",
                ir.size(), optimized.size(), ir.size() - optimized.size());

        // ══════════════════════════════════════════════════
        //  PHASE 6 — Target Code Generation
        // ══════════════════════════════════════════════════
        banner(6, "TARGET CODE GENERATION  (x86-like Assembly)");

        CodeGenerator codeGen = new CodeGenerator();
        List<String> asm = codeGen.generate(optimized);

        System.out.println("  Generated Assembly:");
        System.out.println("  ┌──────────────────────────────────────────────────────────┐");
        for (String line : asm)
            System.out.printf("  │  %-58s│%n", line);
        System.out.println("  └──────────────────────────────────────────────────────────┘");

        // ── Done ──────────────────────────────────────────
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║         ✔  Compilation completed successfully!              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        scanner.close();
    }

    // ── Display helpers ────────────────────────────────────

    private static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║               MINI COMPILER  —  All 6 Phases               ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║  Keywords  : int  float  if  else  return                  ║");
        System.out.println("║  Variables : a  b  c  x  y  (and any identifier)           ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void banner(int phase, String title) {
        System.out.println();
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.printf( "│  PHASE %d — %-51s│%n", phase, title);
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    private static void printInstructions(List<IRInstruction> list) {
        System.out.println("  ┌──────────────────────────────────────────────────────────┐");
        for (int i = 0; i < list.size(); i++)
            System.out.printf("  │  [%2d]  %-52s│%n", i + 1, list.get(i));
        System.out.println("  └──────────────────────────────────────────────────────────┘");
    }
}