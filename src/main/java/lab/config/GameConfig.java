package lab.config;

public class GameConfig {
    private String levelFile = "levels/level1.txt";
    private double ratSpeed = 160.0;
    private double catSpeed = 95.0;
    private int lives = 3;

    public GameConfig() {
    }

    public GameConfig(String levelFile, double ratSpeed, double catSpeed, int lives) {
        this.levelFile = levelFile;
        this.ratSpeed = ratSpeed;
        this.catSpeed = catSpeed;
        this.lives = lives;
    }

    public String getLevelFile() {
        return levelFile;
    }

    public void setLevelFile(String levelFile) {
        this.levelFile = levelFile;
    }

    public double getRatSpeed() {
        return ratSpeed;
    }

    public void setRatSpeed(double ratSpeed) {
        this.ratSpeed = ratSpeed;
    }

    public double getCatSpeed() {
        return catSpeed;
    }

    public void setCatSpeed(double catSpeed) {
        this.catSpeed = catSpeed;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }
}
