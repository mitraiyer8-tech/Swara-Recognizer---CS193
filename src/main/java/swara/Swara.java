package swara;

import java.util.Locale;

/**
 * The 16 swara names used in Carnatic music, each tied to its position
 * (in semitones above Sa) within one octave.
 *
 * Carnatic theory has 16 names but only 12 pitches, so some names share a
 * pitch: R2 = G1, R3 = G2, D2 = N1, D3 = N2. Keeping both names lets the
 * program print notes the way a raga chart writes them, while matching
 * can still compare the actual pitches.
 */
public enum Swara {
    S(0),
    R1(1), R2(2), R3(3),
    G1(2), G2(3), G3(4),
    M1(5), M2(6),
    P(7),
    D1(8), D2(9), D3(10),
    N1(9), N2(10), N3(11);

    private final int semitone;

    Swara(int semitone) {
        this.semitone = semitone;
    }

    public int semitone() {
        return semitone;
    }

    /**
     * turns one typed input such as "r2" or "P" into a swara
     *
     * @throws IllegalArgumentException if the token isn't a valid swara name, e.g. "R" or "X1"
     */
    public static Swara fromToken(String token) {
        String cleaned = token.trim().toUpperCase(Locale.ROOT);
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Empty swara token");
        }
        try {
            return Swara.valueOf(cleaned);
        } catch (IllegalArgumentException notAnEnumName) {
            throw new IllegalArgumentException(explainBadToken(token.trim(), cleaned));
        }
    }

    //  users can input at bare swara "R" instead of a specific note "R2" so it
    // gets a specific hint instead of a generic "unknown swara" message
    private static String explainBadToken(String original, String cleaned) {
        if (cleaned.length() == 1 && "RGDN".contains(cleaned)) { 
            return "'" + original + "' needs a variant number, e.g. "
                    + cleaned + "1, " + cleaned + "2 or " + cleaned + "3";
        }
        if (cleaned.equals("M")) {
            return "'M' needs a variant number: M1 or M2"; //this tells users to enter a specific note rather than a bare note without specification
        }
        return "'" + original + "' is not a swara. Use S, R1-R3, G1-G3, M1-M2, P, D1-D3, N1-N3";
    }
}