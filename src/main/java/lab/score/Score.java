package lab.score;

import java.util.Random;

public class Score {
    private static final Random RANDOM = new Random();
    private String nickName;
    private int score;

    public Score(String nickName, int score) {
        this.nickName = nickName;
        this.score = score;
    }

    public static Score generate() {
        String[] nicks = {"RatKing", "CheeseHunter", "Viper", "Shadow", "Biscuit"};
        String nick = nicks[RANDOM.nextInt(nicks.length)] + RANDOM.nextInt(100);
        return new Score(nick, RANDOM.nextInt(50, 1000));
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
