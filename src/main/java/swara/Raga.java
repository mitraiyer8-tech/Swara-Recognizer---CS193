package swara;

import java.util.List;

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