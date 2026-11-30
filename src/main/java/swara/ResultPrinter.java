package swara;

import java.io.PrintStream;
import java.util.List;

// Formats ranked matches as a small table for the terminal
final class ResultPrinter {
    private static final int MATCHES_SHOWN = 5;
    private static final String ROW_FORMAT = "%2s  %-24s %-16s %4s  %s%n";

    private final PrintStream out;

    ResultPrinter(PrintStream out) {
        this.out = out;
    }

    void printMatches(List<Swara> typed, List<MatchResult> ranked) {
        out.println("You played: " + Raga.formatNotes(typed));
        out.println();
        out.printf(ROW_FORMAT, "#", "Raga", "Type", "Fit", "Raga notes played");
        for (int rank = 1; rank <= Math.min(MATCHES_SHOWN, ranked.size()); rank++) {
            MatchResult result = ranked.get(rank - 1);
            out.printf(ROW_FORMAT, rank, result.raga().name(), result.raga().type(),
                    result.fitPercent() + "%",
                    result.matchedNotes() + " of " + result.ragaNotes());
        }

        MatchResult best = ranked.get(0);
        out.println();
        if (best.fit() < 1.0) {
            out.println("No raga contains every note you played - check for a wrong note.");
        }
        int tied = countTiedWithBest(ranked);
        if (tied > 1) {
            out.println(tied + " ragas fit these notes equally well - play more notes to narrow it down.");
        }
        out.print("Best match: ");
        printRaga(best.raga());
    }

    // Shared by the results table and --lookup so a raga always prints the same way
    void printRaga(Raga raga) {
        out.println(raga.name() + " (" + raga.type() + ")");
        if (!raga.aliases().isEmpty()) {
            out.println("  Also called: " + String.join(", ", raga.aliases()));
        }
        out.println("  Arohanam:   " + Raga.formatNotes(raga.arohanam()));
        out.println("  Avarohanam: " + Raga.formatNotes(raga.avarohanam()));
    }

    // Comparing doubles with == is normally risky, but tied results come
    // from identical divisions (e.g. 4/7 and 4/7), so they are exactly equal.
    private static int countTiedWithBest(List<MatchResult> ranked) {
        MatchResult best = ranked.get(0);
        int tied = 0;
        for (MatchResult result : ranked) {
            if (result.fit() == best.fit() && result.coverage() == best.coverage()) {
                tied++;
            }
        }
        return tied;
    }
}