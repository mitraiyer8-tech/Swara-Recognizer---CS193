package swara;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        RagaDatabase database = RagaDatabase.loadBundled();
        RagaMatcher matcher = new RagaMatcher(database.all());
        List<Swara> typed = SwaraParser.parse(String.join(" ", args));
        new ResultPrinter(System.out).printMatches(typed, matcher.rank(typed));
    }
}