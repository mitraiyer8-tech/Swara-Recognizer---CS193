package swara;

import java.util.ArrayList;
import java.util.List;

/** parses a line of typed swaras like "S R2 G3 M1 P D2 N3 S". */
public final class SwaraParser {

    private SwaraParser() {
    }

    /**
     * @param line swaras separated by spaces and/or commas, any case
     * @return the swaras in the order typed 
     * @throws IllegalArgumentException if the line is empty or holds an unknown swara
     */
    public static List<Swara> parse(String line) {
        if (line == null || line.isBlank()) { //if line is empty/invalid
            throw new IllegalArgumentException("No swaras entered");
        }
        List<Swara> swaras = new ArrayList<>(); // creates a list of the swaras (notes) entered
        for (String token : line.trim().split("[\\s,]+")) { //splits the list by commas/spaces and trims the list to remove any whitespace
            swaras.add(Swara.fromToken(token));
        }
        return swaras;
    }
}