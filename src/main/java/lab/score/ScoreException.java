package lab.score;

public class ScoreException extends Exception {
    private final int line;

    public ScoreException(String message, int line) {
        super(message);
        this.line = line;
    }

    public ScoreException(String message, int line, Throwable cause) {
        super(message, cause);
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}
