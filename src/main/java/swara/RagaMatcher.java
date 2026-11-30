package swara;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Scores typed swaras against every raga and ranks the ragas best first. */
public final class RagaMatcher {

    /*
     * Fit alone gives lots of ties: with only a few notes typed, many ragas
     * contain all of them. Coverage breaks those ties in favour of the raga
     * whose notes were mostly played, i.e. the smallest scale that still
     * explains the input. Sorting by name last keeps the order the same on
     * every run, so output and tests are predictable.
     */
    private static final Comparator<MatchResult> BEST_FIRST =
            Comparator.comparingDouble(MatchResult::fit).reversed()
                    .thenComparing(Comparator.comparingDouble(MatchResult::coverage).reversed())
                    .thenComparing(result -> result.raga().name());

    private final List<Raga> ragas;

    public RagaMatcher(List<Raga> ragas) {
        this.ragas = List.copyOf(ragas);
    }

    /** @param typed at least one swara, in the order played */
    public List<MatchResult> rank(List<Swara> typed) {
        if (typed.isEmpty()) {
            throw new IllegalArgumentException("No swaras to match");
        }
        Set<Integer> typedPitches = new HashSet<>();
        for (Swara swara : typed) {
            typedPitches.add(swara.semitone());
        }

        List<MatchResult> results = new ArrayList<>();
        for (Raga raga : ragas) {
            Set<Integer> ragaPitches = raga.pitches();
            // retainAll changes the set it is called on, so work on a copy;
            // typedPitches is needed again for the next raga.
            Set<Integer> shared = new HashSet<>(typedPitches);
            shared.retainAll(ragaPitches);
            results.add(new MatchResult(raga, shared.size(), typedPitches.size(), ragaPitches.size()));
        }
        results.sort(BEST_FIRST);
        return results;
    }
}