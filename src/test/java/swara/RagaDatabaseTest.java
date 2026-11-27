package swara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.StringReader;
import java.util.List;
import org.junit.Test;

public class RagaDatabaseTest {

    @Test
    public void bundledFileHasAll72Melakartas() {
        List<Raga> ragas = RagaDatabase.loadBundled().all();
        long melakartas = ragas.stream().filter(r -> r.melakarta() != null).count();
        assertEquals(72, melakartas);
    }

    @Test
    public void mayamalavagowlaHasTheExpectedNotes() {
        Raga raga = RagaDatabase.loadBundled().all().get(14);
        assertEquals("Mayamalavagowla", raga.name());
        assertEquals("S R1 G3 M1 P D1 N3 S", Raga.formatNotes(raga.arohanam()));
    }

    /**
     * The JSON was typed from a chart, so check every melakarta against the
     * rule that generates them: 1-36 use M1 and 37-72 use M2; within each
     * half, blocks of six (chakras) fix R/G and the position in the block
     * fixes D/N.
     */
    @Test
    public void everyMelakartaFollowsTheGeneratingRule() {
        Swara[][] rg = {{Swara.R1, Swara.G1}, {Swara.R1, Swara.G2}, {Swara.R1, Swara.G3},
                {Swara.R2, Swara.G2}, {Swara.R2, Swara.G3}, {Swara.R3, Swara.G3}};
        Swara[][] dn = {{Swara.D1, Swara.N1}, {Swara.D1, Swara.N2}, {Swara.D1, Swara.N3},
                {Swara.D2, Swara.N2}, {Swara.D2, Swara.N3}, {Swara.D3, Swara.N3}};
        for (Raga raga : RagaDatabase.loadBundled().all()) {
            if (raga.melakarta() == null) {
                continue;
            }
            int number = raga.melakarta();
            int positionInHalf = (number - 1) % 36;
            Swara madhyamam = number <= 36 ? Swara.M1 : Swara.M2;
            Swara[] rAndG = rg[positionInHalf / 6];
            Swara[] dAndN = dn[positionInHalf % 6];
            List<Swara> expected = List.of(Swara.S, rAndG[0], rAndG[1], madhyamam,
                    Swara.P, dAndN[0], dAndN[1], Swara.S);
            assertEquals(raga.name(), expected, raga.arohanam());
        }
    }

    @Test
    public void misspelledSwaraInJsonIsReported() {
        String json = "{\"ragas\": [{\"name\": \"Broken\", \"melakarta\": 1,"
                + " \"arohanam\": [\"S\", \"R4\"], \"avarohanam\": [\"S\"]}]}";
        RagaDataException e = assertThrows(RagaDataException.class,
                () -> RagaDatabase.load(new StringReader(json)));
        assertTrue(e.getMessage().contains("Broken"));
    }

    @Test
    public void malformedJsonIsReported() {
        assertThrows(RagaDataException.class,
                () -> RagaDatabase.load(new StringReader("{\"ragas\": [")));
    }

    @Test
    public void emptyFileIsReported() {
        assertThrows(RagaDataException.class, () -> RagaDatabase.load(new StringReader("")));
    }

    @Test
    public void findsRagaIgnoringCaseAndSpaces() {
        Raga raga = RagaDatabase.loadBundled().findByName("maya malava gowla").orElseThrow();
        assertEquals(15, (int) raga.melakarta());
    }

    @Test
    public void findsRagaByAlias() {
        RagaDatabase database = RagaDatabase.loadBundled();
        assertEquals("Mechakalyani", database.findByName("Kalyani").orElseThrow().name());
        assertEquals("Dheerasankarabharanam",
                database.findByName("Shankarabharanam").orElseThrow().name());
    }

    @Test
    public void unknownNameIsEmptyWithSuggestions() {
        RagaDatabase database = RagaDatabase.loadBundled();
        assertTrue(database.findByName("Kharahara").isEmpty());
        assertTrue(database.suggestionsFor("Kharahara", 5).contains("Kharaharapriya"));
        assertTrue(database.findByName("  ").isEmpty());
    }
}