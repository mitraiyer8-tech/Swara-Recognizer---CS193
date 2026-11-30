package swara;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** All known ragas, loaded from the ragas.json file packaged with the program. */
public final class RagaDatabase {
    private static final String BUNDLED_FILE = "/ragas.json";

    private final List<Raga> ragas;

    private RagaDatabase(List<Raga> ragas) {
        this.ragas = List.copyOf(ragas);
    }

    /** Loads the ragas.json that Maven copies into the jar from src/main/resources. */
    public static RagaDatabase loadBundled() {
        InputStream stream = RagaDatabase.class.getResourceAsStream(BUNDLED_FILE);
        if (stream == null) {
            throw new RagaDataException("Could not find " + BUNDLED_FILE
                    + " inside the program. Rebuild with 'mvn package'.");
        }
        return load(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    // Separate from loadBundled so tests can pass in small JSON strings
    // instead of needing a real file.
    public static RagaDatabase load(Reader json) {
        RagaFile file;
        try {
            file = new Gson().fromJson(json, RagaFile.class);
        } catch (JsonParseException e) {
            throw new RagaDataException("ragas.json is not valid JSON: " + e.getMessage(), e);
        }
        // Gson returns null (instead of throwing) for an empty file.
        if (file == null || file.ragas == null || file.ragas.isEmpty()) {
            throw new RagaDataException("ragas.json contains no ragas");
        }
        file.ragas.forEach(RagaDatabase::validate);
        return new RagaDatabase(file.ragas);
    }

    public List<Raga> all() {
        return ragas;
    }

    /**
     * Finds a raga by its name or one of its aliases. Spelling of Carnatic
     * names in English varies a lot ("Shankarabharanam", "Sankarabharanam",
     * "Shankara bharanam"), so case, spaces and punctuation are ignored.
     */
    public Optional<Raga> findByName(String name) {
        String wanted = normalize(name);
        if (wanted.isEmpty()) {
            return Optional.empty();
        }
        for (Raga raga : ragas) {
            if (normalize(raga.name()).equals(wanted)) {
                return Optional.of(raga);
            }
            for (String alias : raga.aliases()) {
                if (normalize(alias).equals(wanted)) {
                    return Optional.of(raga);
                }
            }
        }
        return Optional.empty();
    }

    /** Raga names that share the first few letters of a name that was not found. */
    public List<String> suggestionsFor(String name, int limit) {
        String wanted = normalize(name);
        String prefix = wanted.substring(0, Math.min(3, wanted.length()));
        List<String> suggestions = new ArrayList<>();
        if (prefix.isEmpty()) {
            return suggestions;
        }
        for (Raga raga : ragas) {
            if (suggestions.size() == limit) {
                break;
            }
            if (normalize(raga.name()).startsWith(prefix)) {
                suggestions.add(raga.name());
            }
        }
        return suggestions;
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    // Gson does not fail on a misspelled swara like "R4": it silently stores
    // null for unknown enum names, so a typo in the JSON has to be caught here.
    private static void validate(Raga raga) {
        if (raga.name() == null || raga.name().isBlank()) {
            throw new RagaDataException("A raga in ragas.json has no name");
        }
        if (raga.arohanam() == null || raga.arohanam().isEmpty()
                || raga.avarohanam() == null || raga.avarohanam().isEmpty()) {
            throw new RagaDataException(raga.name() + " is missing its arohanam or avarohanam");
        }
        if (raga.arohanam().contains(null) || raga.avarohanam().contains(null)) {
            throw new RagaDataException(raga.name() + " has a swara name that is not recognized");
        }
    }

    /** Mirrors the top level of ragas.json: { "ragas": [ ... ] }. */
    private static final class RagaFile {
        private List<Raga> ragas;
    }
}