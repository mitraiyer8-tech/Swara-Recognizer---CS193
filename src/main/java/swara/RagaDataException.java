package swara;

//thrown when ragas.json is missing or does not describe valid ragas
public class RagaDataException extends RuntimeException {
    public RagaDataException(String message) {
        super(message);
    }

    public RagaDataException(String message, Throwable cause) {
        super(message, cause);
    }
}