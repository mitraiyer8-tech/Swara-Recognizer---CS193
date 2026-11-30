package swara;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The command-line front end. Swaras given as arguments are recognized once;
 * with no arguments the user gets a prompt and can check scale after scale.
 */
public final class RecognizerCli {
    static final int EXIT_OK = 0;
    static final int EXIT_BAD_INPUT = 1;

    private static final Set<String> QUIT_WORDS = Set.of("q", "quit", "exit");

    private static final int SUGGESTIONS_SHOWN = 5;

    private final RagaDatabase database;
    private final RagaMatcher matcher;
    private final BufferedReader in;
    private final PrintStream out;
    private final PrintStream err;
    private final ResultPrinter printer;

    public RecognizerCli(RagaDatabase database, BufferedReader in, PrintStream out, PrintStream err) {
        this.database = database;
        this.matcher = new RagaMatcher(database.all());
        this.in = in;
        this.out = out;
        this.err = err;
        this.printer = new ResultPrinter(out);
    }

    /** @return the process exit code */
    public int run(String[] args) {
        if (args.length == 0) {
            return runInteractive();
        }
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        switch (args[0]) {
            case "-h", "--help" -> {
                printUsage();
                return EXIT_OK;
            }
            case "--lookup" -> {
                return lookUp(String.join(" ", rest));
            }
            default -> {
                return recognize(String.join(" ", args)) ? EXIT_OK : EXIT_BAD_INPUT;
            }
        }
    }

    private int lookUp(String name) {
        if (name.isBlank()) {
            err.println("Error: --lookup needs a raga name, e.g. --lookup Kalyani");
            return EXIT_BAD_INPUT;
        }
        Optional<Raga> raga = database.findByName(name);
        if (raga.isPresent()) {
            printer.printRaga(raga.get());
            return EXIT_OK;
        }
        err.println("Error: no raga named '" + name + "'");
        List<String> suggestions = database.suggestionsFor(name, SUGGESTIONS_SHOWN);
        if (!suggestions.isEmpty()) {
            err.println("Did you mean: " + String.join(", ", suggestions) + "?");
        }
        return EXIT_BAD_INPUT;
    }

    private int runInteractive() {
        out.println("Swara Recognizer - type swaras (e.g. S R2 G3 M1 P D2 N3 S), or q to quit.");
        while (true) {
            out.print("swaras> ");
            // print() without a newline may sit in a buffer; flush so the
            // prompt shows before the program waits for input.
            out.flush();
            String line;
            try {
                line = in.readLine();
            } catch (IOException e) {
                err.println("Could not read input: " + e.getMessage());
                return EXIT_BAD_INPUT;
            }
            // readLine returns null on Ctrl-D / end of a piped file.
            if (line == null || QUIT_WORDS.contains(line.trim().toLowerCase())) {
                out.println();
                return EXIT_OK;
            }
            if (!line.isBlank()) {
                // The result is ignored on purpose: a bad line just shows its
                // error and the prompt comes back.
                recognize(line);
                out.println();
            }
        }
    }

    /** @return false if the line could not be parsed (the error is already printed) */
    private boolean recognize(String line) {
        List<Swara> typed;
        try {
            typed = SwaraParser.parse(line);
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            return false;
        }
        printer.printMatches(typed, matcher.rank(typed));
        return true;
    }

    private void printUsage() {
        out.println("Usage:");
        out.println("  java -jar target/swara-recognizer.jar                 interactive prompt");
        out.println("  java -jar target/swara-recognizer.jar S R2 G3 M1 P    recognize one scale");
        out.println("  java -jar target/swara-recognizer.jar --lookup NAME   show a raga's notes");
        out.println();
        out.println("Swaras: S, R1-R3, G1-G3, M1-M2, P, D1-D3, N1-N3 (any case, spaces or commas)");
    }
}