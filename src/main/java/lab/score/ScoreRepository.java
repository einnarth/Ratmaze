package lab.score;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ScoreRepository {
    private static final String FILE_NAME = "high-score.csv";

    // Ukladanie skóre do CSV
    public void save(List<Score> scores) throws ScoreException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Score score : scores) {
                writer.write(String.format("%s,%d", score.getNickName(), score.getScore()));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new ScoreException("During writing score to file an error occurred: " + e.getMessage(), -1, e);
        }
    }

    // Načítanie skóre z CSV
    public List<Score> load() throws ScoreException {
        List<Score> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            int lineNumber = 1;
            String line = reader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    String[] parts = line.split(",");
                    if (parts.length != 2) {
                        throw new ScoreException(
                            String.format("During loading score on line %d, should be two values but was %d", lineNumber, parts.length),
                            lineNumber
                        );
                    }
                    int parsedScore;
                    try {
                        parsedScore = Integer.parseInt(parts[1].trim());
                    } catch (NumberFormatException e) {
                        throw new ScoreException(
                            String.format("Score '%s' on line %d is not a number", parts[1], lineNumber),
                            lineNumber,
                            e
                        );
                    }
                    result.add(new Score(parts[0].trim(), parsedScore));
                }
                line = reader.readLine();
                lineNumber++;
            }
        } catch (IOException e) {
            throw new ScoreException("During score reading an error occurred: " + e.getMessage(), -1, e);
        }
        return result;
    }
}
