package lab.entities;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class Cat extends ImageEntity {
    private static final int[][] DIRS = {
        {1, 0},   // vpravo
        {-1, 0},  // vľavo
        {0, 1},   // dole
        {0, -1}   // hore
    };

    private final double speed;
    private final double tileSize;
    private final Point2D spawnPosition;

    private Point2D oldPosition;
    private Point2D currentWaypoint;
    private double pathTimer = 0.0;

    public Cat(Point2D position, double speed, double tileSize) {
        super(position, "/lab/cat.png");
        this.spawnPosition = position;
        this.oldPosition = position;
        this.speed = speed;
        this.tileSize = tileSize;
    }

    public void resetToSpawn() {
        this.position = this.spawnPosition;
        this.oldPosition = this.spawnPosition;
        this.currentWaypoint = null;
        this.pathTimer = 0.0;
    }

    public void savePosition() {
        this.oldPosition = this.position;
    }

    // Pohyb mačky k hráčovi
    public void moveTowards(Point2D target, double delta, List<Wall> walls, double mapWidth, double mapHeight) {
        savePosition();
        pathTimer -= delta;

        if (pathTimer <= 0 || currentWaypoint == null || getCenter().distance(currentWaypoint) < 4.0) {
            currentWaypoint = findNextWaypoint(target, walls, mapWidth, mapHeight);
            pathTimer = 0.15;
        }

        if (currentWaypoint == null) {
            return;
        }

        Point2D center = getCenter();
        double dx = currentWaypoint.getX() - center.getX();
        double dy = currentWaypoint.getY() - center.getY();
        double len = Math.hypot(dx, dy);

        if (len < 0.001) {
            return;
        }

        double step = speed * delta;
        double moveX = (dx / len) * Math.min(step, len);
        double moveY = (dy / len) * Math.min(step, len);

        // Najprv posun po X
        position = position.add(moveX, 0);
        if (hitsAnyWall(walls)) {
            position = new Point2D(oldPosition.getX(), position.getY());
        }

        // Potom posun po Y
        Point2D afterX = position;
        position = position.add(0, moveY);
        if (hitsAnyWall(walls)) {
            position = afterX;
        }
    }

    // Hľadanie cesty k hráčovi
    private Point2D findNextWaypoint(Point2D target, List<Wall> walls, double mapWidth, double mapHeight) {
        int cols = Math.max(1, (int) Math.ceil(mapWidth / tileSize));
        int rows = Math.max(1, (int) Math.ceil(mapHeight / tileSize));

        Point2D catCenter = getCenter();
        Point2D targetCenter = new Point2D(target.getX() + tileSize / 2.0, target.getY() + tileSize / 2.0);

        int startCol = clamp((int) (catCenter.getX() / tileSize), 0, cols - 1);
        int startRow = clamp((int) (catCenter.getY() / tileSize), 0, rows - 1);
        int goalCol = clamp((int) (targetCenter.getX() / tileSize), 0, cols - 1);
        int goalRow = clamp((int) (targetCenter.getY() / tileSize), 0, rows - 1);

        if (startCol == goalCol && startRow == goalRow) {
            return targetCenter;
        }

        boolean[][] blocked = new boolean[cols][rows];
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                blocked[c][r] = isTileBlocked(c, r, walls);
            }
        }
        blocked[startCol][startRow] = false;
        blocked[goalCol][goalRow] = false;

        boolean[][] visited = new boolean[cols][rows];
        int[][] parentCol = new int[cols][rows];
        int[][] parentRow = new int[cols][rows];

        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                parentCol[c][r] = -1;
                parentRow[c][r] = -1;
            }
        }

        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startCol, startRow});
        visited[startCol][startRow] = true;

        boolean found = false;
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int c = curr[0];
            int r = curr[1];

            if (c == goalCol && r == goalRow) {
                found = true;
                break;
            }

            for (int[] d : DIRS) {
                int nc = c + d[0];
                int nr = r + d[1];
                if (nc >= 0 && nc < cols && nr >= 0 && nr < rows
                    && !visited[nc][nr] && !blocked[nc][nr]) {
                    visited[nc][nr] = true;
                    parentCol[nc][nr] = c;
                    parentRow[nc][nr] = r;
                    queue.add(new int[]{nc, nr});
                }
            }
        }

        if (!found) {
            return targetCenter;
        }

        int curC = goalCol;
        int curR = goalRow;
        while (!(parentCol[curC][curR] == startCol && parentRow[curC][curR] == startRow)) {
            int prevC = parentCol[curC][curR];
            int prevR = parentRow[curC][curR];
            if (prevC == -1 || prevR == -1) {
                return targetCenter;
            }
            curC = prevC;
            curR = prevR;
        }

        return new Point2D(curC * tileSize + tileSize / 2.0, curR * tileSize + tileSize / 2.0);
    }

    private boolean isTileBlocked(int col, int row, List<Wall> walls) {
        Rectangle2D tileBox = new Rectangle2D(
            col * tileSize + 1.0,
            row * tileSize + 1.0,
            tileSize - 2.0,
            tileSize - 2.0
        );
        for (Wall wall : walls) {
            if (tileBox.intersects(wall.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }

    private Point2D getCenter() {
        return new Point2D(position.getX() + tileSize / 2.0, position.getY() + tileSize / 2.0);
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private boolean hitsAnyWall(List<Wall> walls) {
        Rectangle2D box = getBoundingBox();
        for (Wall wall : walls) {
            if (box.intersects(wall.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void simulate(double delay) {
    }

    @Override
    public void collision() {
        if (oldPosition != null) {
            this.position = oldPosition;
        }
    }
}
