package swara;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Main {
    private static final int EXIT_DATA_ERROR = 2;

    public static void main(String[] args) {
        RagaDatabase database;
        try {
            database = RagaDatabase.loadBundled();
        } catch (RagaDataException e) {
            System.err.println("Error loading ragas: " + e.getMessage());
            System.exit(EXIT_DATA_ERROR);
            return;
        }
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        int exitCode = new RecognizerCli(database, in, System.out, System.err).run(args);
        System.exit(exitCode);
    }
}