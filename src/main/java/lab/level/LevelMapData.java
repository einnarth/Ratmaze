package lab.level;

import javafx.geometry.Point2D;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LevelMapData {
    private final List<Point2D> wallPositions = new ArrayList<>();
    private final List<Point2D> freePositions = new ArrayList<>();
    private final List<Point2D> cheeseSpawnPoints = new ArrayList<>();
    private final List<Point2D> trapPositions = new ArrayList<>();
    private final List<Point2D> catPositions = new ArrayList<>();
    private int cheeseCount = 3;
    private Point2D playerStart = new Point2D(40, 40);

    public static LevelMapData loadFromFile(String filePath, double tileSize) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Level file not found: " + path.toAbsolutePath());
        }

        LevelMapData data = new LevelMapData();
        try (BufferedReader reader = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                for (int col = 0; col < line.length(); col++) {
                    char ch = line.charAt(col);
                    Point2D pos = new Point2D(col * tileSize, row * tileSize);

                    switch (ch) {
                        case '#' -> data.wallPositions.add(pos);
                        case '.' -> data.freePositions.add(pos);
                        case 'P' -> {
                            data.cheeseSpawnPoints.add(pos);
                            data.freePositions.add(pos);
                        }
                        case 'S' -> {
                            data.playerStart = pos;
                            data.freePositions.add(pos);
                        }
                        case 'C' -> {
                            data.cheeseCount++;
                            data.cheeseSpawnPoints.add(pos);
                            data.freePositions.add(pos);
                        }
                        case 'T' -> data.trapPositions.add(pos);
                        case 'M' -> {
                            data.catPositions.add(pos);
                            data.freePositions.add(pos);
                        }
                        default -> {
                        }
                    }
                }
                row++;
            }
        }
        return data;
    }

    public List<Point2D> getWallPositions() {
        return wallPositions;
    }

    public List<Point2D> getFreePositions() {
        return freePositions;
    }

    public List<Point2D> getCheeseSpawnPoints() {
        return cheeseSpawnPoints;
    }

    public int getCheeseCount() {
        return cheeseCount;
    }

    public List<Point2D> getTrapPositions() {
        return trapPositions;
    }

    public List<Point2D> getCatPositions() {
        return catPositions;
    }

    public Point2D getPlayerStart() {
        return playerStart;
    }
}
