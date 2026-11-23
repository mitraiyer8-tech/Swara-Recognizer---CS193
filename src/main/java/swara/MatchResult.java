package swara;

/**
 * how well one raga explains the notes the user typed.
 *
 * @param matchedNotes distinct typed pitches that belong to the raga
 * @param typedNotes   distinct pitches the user typed
 * @param ragaNotes    distinct pitches in the raga
 */
public record MatchResult(Raga raga, int matchedNotes, int typedNotes, int ragaNotes) {

    //share of the typed notes that fit this raga, 0.0 to 1.0. */
    public double fit() {
        return (double) matchedNotes / typedNotes;
    }

    //share of the raga's notes that the user actually typed, 0.0 to 1.0. */
    public double coverage() {
        return (double) matchedNotes / ragaNotes;
    }

    public int fitPercent() {
        return (int) Math.round(fit() * 100);
    }
}