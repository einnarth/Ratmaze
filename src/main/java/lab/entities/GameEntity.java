package lab.entities;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;



public interface GameEntity {
    void draw(GraphicsContext gc);
    void simulate(double delay);
    Rectangle2D getBoundingBox();
    void collision();
    Point2D getPosition();
    void setPosition(Point2D position);
}
