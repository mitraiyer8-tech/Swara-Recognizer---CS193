package swara;

import java.util.ArrayList;
import java.util.List;

/** Parses a line of typed swaras like "S R2 G3 M1 P D2 N3 S". */
public final class SwaraParser {

    private SwaraParser() {
    }

    /**
     * @param line swaras separated by spaces and/or commas, any case
     * @return the swaras in the order typed
     * @throws IllegalArgumentException if the line is empty or holds an unknown swara
     */
    public static List<Swara> parse(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("No swaras entered");
        }
        List<Swara> swaras = new ArrayList<>();
        // Trim first: without it, leading spaces make split() return an empty
        // first token, which fromToken would reject as a bad swara.
        for (String token : line.trim().split("[\\s,]+")) {
            swaras.add(Swara.fromToken(token));
        }
        return swaras;
    }
}