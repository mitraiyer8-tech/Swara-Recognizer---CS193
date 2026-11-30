package swara;

/**
 * How well one raga explains the notes the user typed.
 *
 * @param matchedNotes distinct typed pitches that belong to the raga
 * @param typedNotes   distinct pitches the user typed
 * @param ragaNotes    distinct pitches in the raga
 */
public record MatchResult(Raga raga, int matchedNotes, int typedNotes, int ragaNotes) {

    // Share of the typed notes that fit this raga, 0.0 to 1.0.
    public double fit() {
        // Cast first: with two ints, 7 / 8 is 0, not 0.875.
        return (double) matchedNotes / typedNotes;
    }

    // Share of the raga's notes that the user actually typed, 0.0 to 1.0.
    public double coverage() {
        return (double) matchedNotes / ragaNotes;
    }

    public int fitPercent() {
        return (int) Math.round(fit() * 100);
    }
}