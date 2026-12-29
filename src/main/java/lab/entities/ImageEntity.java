package lab.entities;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public abstract class ImageEntity extends BaseEntity {
    private static final double ENTITY_SIZE = 32.0;
    private static final double COLLISION_PAD = 2.0;
    protected Image image;

    public ImageEntity(Point2D position, String path) {
        super(position);
        this.image = new Image(getClass().getResourceAsStream(path));
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.drawImage(image, position.getX(), position.getY(), ENTITY_SIZE, ENTITY_SIZE);
    }

    @Override
    public Rectangle2D getBoundingBox() {
        return new Rectangle2D(
            position.getX() + COLLISION_PAD,
            position.getY() + COLLISION_PAD,
            ENTITY_SIZE - 2 * COLLISION_PAD,
            ENTITY_SIZE - 2 * COLLISION_PAD
        );
    }
}
