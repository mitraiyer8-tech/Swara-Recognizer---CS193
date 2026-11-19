package swara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

//test cases for the swara parser, which takes in a string of swaras and returns a list of swaras
public class SwaraParserTest {

    @Test
    public void parsesAFullScaleInOrder() {
        List<Swara> swaras = SwaraParser.parse("S R2 G3 M1 P D2 N3 S");
        assertEquals(List.of(Swara.S, Swara.R2, Swara.G3, Swara.M1,
                Swara.P, Swara.D2, Swara.N3, Swara.S), swaras);
    }

    @Test
    public void acceptsLowercaseCommasAndExtraSpaces() {
        assertEquals(List.of(Swara.S, Swara.R1, Swara.G3),
                SwaraParser.parse("  s, r1   g3 "));
    }

    @Test
    public void enharmonicNamesShareAPitch() {
        assertEquals(Swara.R2.semitone(), Swara.G1.semitone());
        assertEquals(Swara.D3.semitone(), Swara.N2.semitone());
    }

    @Test
    public void rejectsEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> SwaraParser.parse("   "));
        assertThrows(IllegalArgumentException.class, () -> SwaraParser.parse(null));
    }

    @Test
    public void bareRGivesAHelpfulMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> SwaraParser.parse("S R G3"));
        assertTrue(e.getMessage().contains("R1, R2 or R3"));
    }

    @Test
    public void rejectsUnknownNotes() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> SwaraParser.parse("S X9"));
        assertTrue(e.getMessage().contains("'X9' is not a swara"));
    }
}