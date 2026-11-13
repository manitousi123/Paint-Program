package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

/**
 * 2 corners to make a rectangle. One corner for mouse pressed and
 * the other for release
 */
public class Rectangle implements Shape {
    private Point c1;
    private Point c2;
    private final DrawingStyle style;

    public Rectangle(Point c1, Point c2, DrawingStyle style) {
        this.c1 = c1;
        this.c2 = c2;
        this.style = style;
    }

    public Point getC1() {
        return c1;
    }

    public Point getC2() {
        return c2;
    }

    public void setC2(Point c2) {
        this.c2 = c2;
    }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(Math.min(c1.x, c2.x), Math.min(c1.y, c2.y),
                Math.abs(c2.x - c1.x), Math.abs(c2.y - c1.y));
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new Rectangle(new Point(c1.x + dx, c1.y + dy), new Point(c2.x + dx, c2.y + dy), style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setLineWidth(style.getLineWidth());
        double x = Math.min(c1.x, c2.x);
        double y = Math.min(c1.y, c2.y);
        double width = Math.abs(c2.x - c1.x);
        double height = Math.abs(c2.y - c1.y);

        if (style.isFilled()) {
            graphics.setFill(style.getColor());
            graphics.fillRect(x, y, width, height);
        } else {
            graphics.setStroke(style.getColor());
            graphics.strokeRect(x, y, width, height);
        }
    }
}
