package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

public class Square implements Shape {
    private Point c1;
    private Point c2;
    private final DrawingStyle style;

    public Square(Point c1, Point c2, DrawingStyle style) {
        this.c1 = c1;
        this.c2 = c2;
        this.style = style;
    }

    public Point getC1() {
        return this.c1;
    }

    public Point getC2() {
        return this.c2;
    }

    public void setC2(Point c2) {
        this.c2 = c2;
    }

    /** Side length: the smaller of the horizontal and vertical drag distances. */
    public double getSide() {
        return Math.min(Math.abs(c2.x - c1.x), Math.abs(c2.y - c1.y));
    }

    /** Left edge; flips to the left of c1 when dragging left. */
    public double getX() {
        return c2.x >= c1.x ? c1.x : c1.x - getSide();
    }

    /** Top edge; flips above c1 when dragging up. */
    public double getY() {
        return c2.y >= c1.y ? c1.y : c1.y - getSide();
    }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(getX(), getY(), getSide(), getSide());
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new Square(new Point(c1.x + dx, c1.y + dy), new Point(c2.x + dx, c2.y + dy), style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setLineWidth(style.getLineWidth());
        if (style.isFilled()) {
            graphics.setFill(style.getColor());
            graphics.fillRect(getX(), getY(), getSide(), getSide());
        } else {
            graphics.setStroke(style.getColor());
            graphics.strokeRect(getX(), getY(), getSide(), getSide());
        }
    }
}
