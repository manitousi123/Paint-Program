package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

/** Circle drawn from its centre (press) out to the radius (drag). */
public class Circle implements Shape {
    private final Point centre;
    private double radius;
    private final DrawingStyle style;

    public Circle(Point centre, double radius, DrawingStyle style) {
        this.centre = centre;
        this.radius = radius;
        this.style = style;
    }

    public Point getCentre() {
        return centre;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(centre.x - radius, centre.y - radius, 2 * radius, 2 * radius);
    }

    @Override
    public boolean contains(Point point) {
        return Math.hypot(point.x - centre.x, point.y - centre.y) <= radius + HIT_TOLERANCE;
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new Circle(new Point(centre.x + dx, centre.y + dy), radius, style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        style.applyTo(graphics);
        double diameter = 2 * radius;
        if (style.isFilled()) {
            graphics.fillOval(centre.x - radius, centre.y - radius, diameter, diameter);
        } else {
            graphics.strokeOval(centre.x - radius, centre.y - radius, diameter, diameter);
        }
    }
}
