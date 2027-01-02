package lab.level;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import lab.App;
import lab.ScoreListener;
import lab.config.ConfigRepository;
import lab.config.GameConfig;
import lab.controllers.GameController;
import lab.entities.Cat;
import lab.entities.Cheese;
import lab.entities.GameEntity;
import lab.entities.Rat;
import lab.entities.Trap;
import lab.entities.Wall;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Level {
    private static final double TILE_SIZE = 32.0;
    private static final double TIME_LIMIT = 300.0;
    private static final double CHEESE_BONUS = 3.0;
    private static final Random RANDOM = new Random();

    private final double width;
    private final double height;
    private final GameConfig config;
    private final LevelMapData mapData;

    private final List<GameEntity> entities = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<Cat> cats = new ArrayList<>();
    private final Rat player;
    private final Point2D playerStart;

    private int score = 0;
    private double timeLeft = TIME_LIMIT;
    private int lives;
    private double hurtCooldown = 0.0;
    private boolean gameOverTriggered = false;

    private final App app;
    private final GameController gameController;
    private ScoreListener scoreListener;
    private final Comparator<GameEntity> comparator;

    // Vytvorenie levelu
    public Level(double width, double height, App app, GameController gameController) {
        this.app = app;
        this.gameController = gameController;
        this.width = width;
        this.height = height;
        this.config = new ConfigRepository().loadOrDefault();
        this.lives = config.getLives();

        LevelMapData loadedMap = new LevelMapData();
        try {
            loadedMap.loadFromFile(config.getLevelFile());
        } catch (IOException e) {
            System.err.println("Failed to load level file, using fallback: " + e.getMessage());
        }
        this.mapData = loadedMap;

        this.comparator = (o1, o2) -> {
            if (o1 == o2) {
                return 0;
            }
            int layer1 = getLayer(o1);
            int layer2 = getLayer(o2);
            return Integer.compare(layer1, layer2);
        };

        for (Point2D wallPos : mapData.getWallPositions()) {
            Wall wall = new Wall(wallPos, TILE_SIZE, TILE_SIZE);
            walls.add(wall);
            entities.add(wall);
        }

        for (Point2D trapPos : mapData.getTrapPositions()) {
            entities.add(new Trap(trapPos));
        }

        for (Point2D catPos : mapData.getCatPositions()) {
            Cat cat = new Cat(catPos, config.getCatSpeed(), TILE_SIZE);
            cats.add(cat);
            entities.add(cat);
        }

        this.playerStart = mapData.getPlayerStart();
        this.player = new Rat(playerStart, new Point2D(config.getRatSpeed(), config.getRatSpeed()));
        entities.add(player);

        int cheesesToSpawn = Math.max(1, mapData.getCheeseCount());
        for (int i = 0; i < cheesesToSpawn; i++) {
            Point2D spawn = pickFreeCheeseSpawnPoint();
            if (spawn != null) {
                entities.add(new Cheese(spawn));
            }
        }

        entities.sort(comparator);
    }

    public double getComputedCanvasWidth() {
        return mapData.getMapWidth();
    }

    public double getComputedCanvasHeight() {
        return mapData.getMapHeight();
    }

    public double getTileSize() {
        return TILE_SIZE;
    }

    private int getLayer(GameEntity entity) {
        if (entity instanceof Wall) {
            return 0;
        }
        if (entity instanceof Cheese || entity instanceof Trap) {
            return 1;
        }
        if (entity instanceof Rat || entity instanceof Cat) {
            return 2;
        }
        return 1;
    }

    // Výber miesta pre syr
    private Point2D pickFreeCheeseSpawnPoint() {
        List<Point2D> candidates = !mapData.getCheeseSpawnPoints().isEmpty()
            ? mapData.getCheeseSpawnPoints()
            : mapData.getFreePositions();

        if (candidates.isEmpty()) {
            return new Point2D(TILE_SIZE, TILE_SIZE);
        }

        List<Point2D> freeCandidates = new ArrayList<>();
        for (Point2D candidate : candidates) {
            boolean occupied = false;
            for (GameEntity entity : entities) {
                if (entity instanceof Cheese && entity.getPosition().distance(candidate) < TILE_SIZE * 0.75) {
                    occupied = true;
                    break;
                }
            }
            if (!occupied && player.getPosition().distance(candidate) >= TILE_SIZE * 0.75) {
                freeCandidates.add(candidate);
            }
        }

        List<Point2D> pool = !freeCandidates.isEmpty() ? freeCandidates : candidates;
        return pool.get(RANDOM.nextInt(pool.size()));
    }

    public void draw(GraphicsContext gc) {
        gc.setFill(Color.web("#2c231d"));
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        for (GameEntity entity : entities) {
            entity.draw(gc);
        }
    }

    // Herný cyklus a kolízie
    public void simulate(double delay) {
        if (lives <= 0 || gameOverTriggered) {
            return;
        }

        timeLeft = Math.max(0, timeLeft - delay);
        gameController.updateTime((int) Math.ceil(timeLeft));
        if (timeLeft <= 0) {
            endGame();
            return;
        }

        if (hurtCooldown > 0) {
            hurtCooldown = Math.max(0, hurtCooldown - delay);
        }

        double speed = config.getRatSpeed() * delay;

        double dy = 0;
        if (app.getActiveKeys().contains(KeyCode.W)) {
            dy -= speed;
        }
        if (app.getActiveKeys().contains(KeyCode.S)) {
            dy += speed;
        }
        if (dy != 0) {
            player.savePosition();
            player.moveY(dy);
            if (hitsAnyWall()) {
                player.collision();
            }
        }

        double dx = 0;
        if (app.getActiveKeys().contains(KeyCode.A)) {
            dx -= speed;
        }
        if (app.getActiveKeys().contains(KeyCode.D)) {
            dx += speed;
        }
        if (dx != 0) {
            player.savePosition();
            player.moveX(dx);
            if (hitsAnyWall()) {
                player.collision();
            }
        }

        for (Cat cat : cats) {
            cat.moveTowards(player.getPosition(), delay, walls, getComputedCanvasWidth(), getComputedCanvasHeight());
        }

        for (GameEntity entity : entities) {
            entity.simulate(delay);
        }

        for (GameEntity entity : entities) {
            if (entity == player) {
                continue;
            }
            if (player.getBoundingBox().intersects(entity.getBoundingBox())) {
                if (entity instanceof Cheese cheese) {
                    Point2D nextPos = pickFreeCheeseSpawnPoint();
                    if (nextPos != null) {
                        cheese.setPosition(nextPos);
                    } else {
                        cheese.collision();
                    }
                    app.getSoundManager().playEffect("collect");
                    score++;
                    timeLeft += CHEESE_BONUS;
                    gameController.updateTime((int) Math.ceil(timeLeft));
                    if (scoreListener != null) {
                        scoreListener.onScoreChange(score);
                    }
                } else if (entity instanceof Trap trap && !trap.isTriggered() && hurtCooldown <= 0) {
                    trap.trigger();
                    loseLife();
                    if (gameOverTriggered) {
                        return;
                    }
                } else if (entity instanceof Cat && hurtCooldown <= 0) {
                    loseLife();
                    if (gameOverTriggered) {
                        return;
                    }
                }
            }
        }

        entities.sort(comparator);
    }

    // Strata života
    private void loseLife() {
        lives--;
        hurtCooldown = 1.2;
        player.setPosition(playerStart);
        for (Cat cat : cats) {
            cat.resetToSpawn();
        }
        gameController.updateLives(lives, getMaxLives());

        if (lives <= 0) {
            endGame();
        } else {
            app.getSoundManager().playEffect("death");
        }
    }

    // Koniec hry
    private void endGame() {
        gameOverTriggered = true;
        app.getSoundManager().playEffect("gameOver");
        app.getSoundManager().stopMusic();
        Platform.runLater(() -> {
            app.getActiveKeys().clear();
            app.showGameOver(score);
        });
    }

    private boolean hitsAnyWall() {
        for (Wall wall : walls) {
            if (player.getBoundingBox().intersects(wall.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }

    public int getLives() {
        return lives;
    }

    public int getMaxLives() {
        return config.getLives();
    }

    public int getScore() {
        return score;
    }

    public void setScoreListener(ScoreListener scoreListener) {
        this.scoreListener = scoreListener;
    }
}
