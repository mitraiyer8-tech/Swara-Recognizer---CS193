package swara;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * One raga: its name and the ascending (arohanam) and descending
 * (avarohanam) note order. Instances are created by Gson from ragas.json.
 */
public final class Raga {
    private String name;
    private Integer melakarta;
    private List<String> aliases;
    private List<Swara> arohanam;
    private List<Swara> avarohanam;

    public String name() {
        return name;
    }

    // The melakarta number 1-72
    public Integer melakarta() {
        return melakarta;
    }

    // Other common names, e.g. "Kalyani" for Mechakalyani. Ragas without
    // "aliases" in the JSON get null from Gson, so return an empty list
    // instead and callers never need a null check.
    public List<String> aliases() {
        return aliases == null ? List.of() : aliases;
    }

    // arohanam - scale going UP
    public List<Swara> arohanam() {
        return arohanam;
    }

    // avarohanam - scale going DOWN
    public List<Swara> avarohanam() {
        return avarohanam;
    }

    // Every pitch the raga uses, going up or down. Pitches (not names) are
    // used so that typing G1 still matches a raga written with R2.
    public Set<Integer> pitches() {
        Set<Integer> pitches = new TreeSet<>();
        for (Swara swara : arohanam) {
            pitches.add(swara.semitone());
        }
        for (Swara swara : avarohanam) {
            pitches.add(swara.semitone());
        }
        return pitches;
    }

    // Short description for result tables, e.g. "melakarta 15"
    public String type() {
        return "melakarta " + melakarta;
    }

    // Turns a list of notes back into text, e.g. "S R1 G3 M1"
    static String formatNotes(List<Swara> swaras) {
        StringBuilder text = new StringBuilder();
        for (Swara swara : swaras) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(swara.name());
        }
        return text.toString();
    }
}