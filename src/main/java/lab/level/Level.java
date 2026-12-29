package lab.level;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import lab.App;
import lab.ScoreListener;
import lab.config.ConfigRepository;
import lab.config.GameConfig;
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
    private int lives;
    private double hurtCooldown = 0.0;

    private ScoreListener scoreListener;
    private final Comparator<GameEntity> comparator;

    public Level(double width, double height) {
        this.width = width;
        this.height = height;
        this.config = ConfigRepository.loadOrDefault();
        this.lives = config.getLives();

        LevelMapData loadedMap;
        try {
            loadedMap = LevelMapData.loadFromFile(config.getLevelFile(), TILE_SIZE);
        } catch (IOException e) {
            System.err.println("Nepodarilo sa načítať level súbor, používam záložný: " + e.getMessage());
            loadedMap = new LevelMapData();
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
            Cat cat = new Cat(catPos, config.getCatSpeed());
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

        System.out.println("Walls: " + walls.size()
            + ", Traps: " + mapData.getTrapPositions().size()
            + ", Cats: " + cats.size());
        System.out.println("Player start: " + playerStart + ", box: " + player.getBoundingBox());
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
        gc.setFill(Color.LIGHTGREEN);
        gc.fillRect(0, 0, width, height);

        for (GameEntity entity : entities) {
            entity.draw(gc);
        }
    }

    public void simulate(double delay) {
        if (!App.activeKeys.isEmpty()) {
            System.out.println("Active keys: " + App.activeKeys);
        }

        if (lives <= 0) {
            return;
        }

        if (hurtCooldown > 0) {
            hurtCooldown = Math.max(0, hurtCooldown - delay);
        }

        double speed = config.getRatSpeed() * delay;

        // 1. Najprv posun a kolízia po osi Y (W / S)
        double dy = 0;
        if (App.activeKeys.contains(KeyCode.W)) {
            dy -= speed;
        }
        if (App.activeKeys.contains(KeyCode.S)) {
            dy += speed;
        }
        if (dy != 0) {
            player.savePosition();
            player.moveY(dy);
            if (hitsAnyWall()) {
                System.out.println("Blokuje os Y pri posune dy=" + dy + ", box=" + player.getBoundingBox());
                player.collision();
            }
        }

        // 2. Potom posun a kolízia po osi X (A / D)
        double dx = 0;
        if (App.activeKeys.contains(KeyCode.A)) {
            dx -= speed;
        }
        if (App.activeKeys.contains(KeyCode.D)) {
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
            cat.moveTowards(player.getPosition(), delay, walls);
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
                    score++;
                    if (scoreListener != null) {
                        scoreListener.onScoreChange(score);
                    }
                } else if ((entity instanceof Trap || entity instanceof Cat) && hurtCooldown <= 0) {
                    lives--;
                    hurtCooldown = 1.2;
                    player.setPosition(playerStart);
                    if (lives <= 0) {
                        System.out.println("Game Over! Score: " + score);
                    }
                }
            }
        }

        entities.sort(comparator);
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

    public int getScore() {
        return score;
    }

    public void setScoreListener(ScoreListener scoreListener) {
        this.scoreListener = scoreListener;
    }
}
