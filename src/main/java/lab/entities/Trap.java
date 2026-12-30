package lab.entities;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class Trap extends ImageEntity {
    private boolean triggered = false;

    public Trap(Point2D position) {
        super(position, "/lab/trap.png");
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void trigger() {
        this.triggered = true;
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (triggered) {
            return;
        }
        super.draw(gc);
    }

    @Override
    public void simulate(double delay) {
    }

    @Override
    public void collision() {
    }
}
