package lab.entities;

import javafx.geometry.Point2D;

import java.util.List;
import java.util.Random;

public class Cat extends ImageEntity {
    private static final Random RANDOM = new Random();

    private final double speed;
    private Point2D oldPosition;
    private Point2D currentDirection;
    private double directionTimer = 0;

    public Cat(Point2D position, double speed) {
        super(position, "/lab/cat.png");
        this.speed = speed;
        this.currentDirection = pickRandomDirection();
    }

    public void savePosition() {
        this.oldPosition = this.position;
    }

    public void moveTowards(Point2D target, double delta, List<Wall> walls) {
        savePosition();
        directionTimer -= delta;

        if (directionTimer <= 0 || currentDirection == null) {
            currentDirection = chooseGreedyDirection(target, walls, delta);
            directionTimer = 0.25;
        }

        double step = speed * delta;
        position = position.add(currentDirection.getX() * step, currentDirection.getY() * step);

        if (hitsAnyWall(walls)) {
            position = oldPosition;
            currentDirection = chooseGreedyDirection(target, walls, delta);
            directionTimer = 0.15;
        }
    }

    private Point2D chooseGreedyDirection(Point2D target, List<Wall> walls, double delta) {
        Point2D[] dirs = {
            new Point2D(1, 0),
            new Point2D(-1, 0),
            new Point2D(0, 1),
            new Point2D(0, -1)
        };

        Point2D bestDir = new Point2D(0, 0);
        double bestDistance = Double.MAX_VALUE;
        double step = speed * delta;

        for (Point2D dir : dirs) {
            Point2D testPos = position.add(dir.getX() * step, dir.getY() * step);
            if (!wouldHitWallAt(testPos, walls)) {
                double dist = testPos.distance(target);
                if (dist < bestDistance) {
                    bestDistance = dist;
                    bestDir = dir;
                }
            }
        }

        if (bestDir.equals(new Point2D(0, 0))) {
            return pickRandomDirection();
        }
        return bestDir;
    }

    private boolean wouldHitWallAt(Point2D testPos, List<Wall> walls) {
        Point2D backup = this.position;
        this.position = testPos;
        boolean hit = hitsAnyWall(walls);
        this.position = backup;
        return hit;
    }

    private Point2D pickRandomDirection() {
        Point2D[] dirs = {
            new Point2D(1, 0),
            new Point2D(-1, 0),
            new Point2D(0, 1),
            new Point2D(0, -1)
        };
        return dirs[RANDOM.nextInt(dirs.length)];
    }

    private boolean hitsAnyWall(List<Wall> walls) {
        var box = getBoundingBox();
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
