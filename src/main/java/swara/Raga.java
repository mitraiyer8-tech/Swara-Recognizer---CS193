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
    private List<Swara> arohanam;
    private List<Swara> avarohanam;

    public String name() {
        return name;
    }

    //The melakarta number 1-72
    public Integer melakarta() {
        return melakarta;
    }
    //arohanam - scale going UP
    public List<Swara> arohanam() {
        return arohanam;
    }
    //avarohanama - scale going DOWN
    public List<Swara> avarohanam() {
        return avarohanam;
    }
    
      //Every pitch the raga uses, going up or down. Pitches (not names) are
      //used so that typing G1 still matches a raga written with R2.
     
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
        // short description for result tables, e.g. "melakarta 15". */
    public String type() {
        return "melakarta " + melakarta;
    }

    //turns lists of notes back into test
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