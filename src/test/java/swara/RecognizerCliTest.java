package swara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class RecognizerCliTest {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String typedInput, String... args) {
        RecognizerCli cli = new RecognizerCli(RagaDatabase.loadBundled(),
                new BufferedReader(new StringReader(typedInput)),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        return cli.run(args);
    }

    private String output() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String errors() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void argumentsAreRecognizedOnce() {
        int code = run("", "S", "R1", "G3", "M1", "P", "D1", "N3", "S");
        assertEquals(RecognizerCli.EXIT_OK, code);
        assertTrue(output().contains("Best match: Mayamalavagowla"));
    }

    @Test
    public void badArgumentsGiveAnErrorAndNonZeroExit() {
        int code = run("", "S", "Q2");
        assertEquals(RecognizerCli.EXIT_BAD_INPUT, code);
        assertTrue(errors().contains("'Q2' is not a swara"));
    }

    @Test
    public void promptRecoversFromBadInputAndKeepsGoing() {
        run("S R G3\n\nS R2 G2 M1 P D2 N2 S\nq\n");
        assertTrue(errors().contains("R1, R2 or R3"));
        assertTrue(output().contains("Best match: Kharaharapriya"));
    }

    @Test
    public void promptEndsCleanlyAtEndOfInput() {
        assertEquals(RecognizerCli.EXIT_OK, run(""));
    }

    @Test
    public void fewNotesWarnAboutTies() {
        run("", "S", "R2", "G3", "P");
        assertTrue(output().contains("equally well"));
    }

    @Test
    public void lookupPrintsTheRagasNotes() {
        assertEquals(RecognizerCli.EXIT_OK, run("", "--lookup", "Kalyani"));
        assertTrue(output().contains("Mechakalyani (melakarta 65)"));
        assertTrue(output().contains("S R2 G3 M2 P D2 N3 S"));
    }

    @Test
    public void lookupOfUnknownNameFailsGracefully() {
        assertEquals(RecognizerCli.EXIT_BAD_INPUT, run("", "--lookup", "Kharahara"));
        assertTrue(errors().contains("Did you mean: Kharaharapriya?"));
    }

    @Test
    public void lookupWithoutNameIsAnError() {
        assertEquals(RecognizerCli.EXIT_BAD_INPUT, run("", "--lookup"));
    }
}