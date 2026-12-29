package lab.entities;

import javafx.geometry.Point2D;

public class Trap extends ImageEntity {

    public Trap(Point2D position) {
        super(position, "/lab/trap.png");
    }

    @Override
    public void simulate(double delay) {
    }

    @Override
    public void collision() {
    }
}
