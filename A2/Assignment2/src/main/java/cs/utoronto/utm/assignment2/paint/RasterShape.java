package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;

/** A painted pixel patch; transparent pixels leave older artwork visible. */
public class RasterShape implements Shape {
    private final double x;
    private final double y;
    private final WritableImage image;

    public RasterShape(double x, double y, WritableImage image) {
        this.x = x;
        this.y = y;
        this.image = image;
    }

    @Override
    public boolean autoSelectAfterCreation() { return false; }

    @Override
    public Bounds getBounds() { return new BoundingBox(x, y, image.getWidth(), image.getHeight()); }

    @Override
    public boolean contains(Point point) {
        int px = (int)Math.floor(point.x - x), py = (int)Math.floor(point.y - y);
        return px >= 0 && py >= 0 && px < image.getWidth() && py < image.getHeight()
                && (image.getPixelReader().getArgb(px, py) >>> 24) > 0;
    }

    @Override
    public Shape copy(double dx, double dy) { return new RasterShape(x + dx, y + dy, image); }

    @Override
    public void draw(GraphicsContext graphics) { graphics.drawImage(image, x, y); }
}
