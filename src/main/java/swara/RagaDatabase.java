package swara;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

// sll known ragas, loaded from the ragas.json file packaged with the program
public final class RagaDatabase {
    private static final String BUNDLED_FILE = "/ragas.json";

    private final List<Raga> ragas;

    private RagaDatabase(List<Raga> ragas) {
        this.ragas = List.copyOf(ragas);
    }

    //loads the ragas.json that Maven copies into the jar from src/main/resources. 
    public static RagaDatabase loadBundled() {
        InputStream stream = RagaDatabase.class.getResourceAsStream(BUNDLED_FILE);
        if (stream == null) {
            throw new RagaDataException("Could not find " + BUNDLED_FILE
                    + " inside the program. Rebuild with 'mvn package'.");
        }
        return load(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    public static RagaDatabase load(Reader json) {
        RagaFile file;
        try {
            file = new Gson().fromJson(json, RagaFile.class);
        } catch (JsonParseException e) {
            throw new RagaDataException("ragas.json is not valid JSON: " + e.getMessage(), e);
        }
        if (file == null || file.ragas == null || file.ragas.isEmpty()) {
            throw new RagaDataException("ragas.json contains no ragas");
        }
        file.ragas.forEach(RagaDatabase::validate);
        return new RagaDatabase(file.ragas);
    }

    public List<Raga> all() {
        return ragas;
    }

    //gson does not fail on a misspelled swara like "R4": it just stores it
    // null for unknown enum names, so a typo in the JSON has to be caught here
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

    //mirrors the top level of ragas.json: { "ragas": [ ... ] }. */
    private static final class RagaFile {
        private List<Raga> ragas;
    }
}