package swara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.List;
import org.junit.Test;

public class RagaMatcherTest {

    private final List<Raga> ragas = RagaDatabase.loadBundled().all();
    private final RagaMatcher matcher = new RagaMatcher(ragas);

    private MatchResult best(String notes) {
        return matcher.rank(SwaraParser.parse(notes)).get(0);
    }

    @Test
    public void fullScaleFindsItsMelakarta() {
        MatchResult top = best("S R2 G3 M1 P D2 N3 S");
        assertEquals("Dheerasankarabharanam", top.raga().name());
        assertEquals(100, top.fitPercent());
    }

    @Test
    public void descendingInputMatchesTheSameRaga() {
        assertEquals("Mayamalavagowla", best("S N3 D1 P M1 G3 R1 S").raga().name());
    }

    @Test
    public void enharmonicSpellingStillMatches() {
        // G1 is the same pitch as R2, so this is Kharaharapriya spelled oddly.
        assertEquals("Kharaharapriya", best("S G1 G2 M1 P D2 N2 S").raga().name());
    }

    @Test
    public void wrongNoteLowersTheFit() {
        // Kalyani's notes plus a stray M1: 7 of 8 typed pitches fit.
        MatchResult top = best("S R2 G3 M2 P D2 N3 M1");
        assertEquals(88, top.fitPercent());
    }

    @Test
    public void everyRagaIsRanked() {
        assertEquals(ragas.size(), matcher.rank(SwaraParser.parse("S P")).size());
    }

    @Test
    public void emptyInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> matcher.rank(List.of()));
    }
}