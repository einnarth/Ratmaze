package lab.entities;

import javafx.geometry.Point2D;

import java.util.Random;

public class Cheese extends ImageEntity {
    private static final double SIZE = 15;
    private static final Random RANDOM = new Random();

    public Cheese(Point2D position) {
        super(position, "/lab/cheese.png");
    }

    @Override
    public void simulate(double delay) {
    }


    @Override
    public void collision() {
        double x = RANDOM.nextDouble(0, 700);
        double y = RANDOM.nextDouble(0, 350);
        this.position = new Point2D(x, y);
    }
}
