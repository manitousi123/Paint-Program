package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

/**
 * Isosceles triangle defined by two drag points. The apex is at the press height, the base at the release height.
 */
public class Triangle implements Shape {
    private Point c1;
    private Point c2;
    private final DrawingStyle style;

    public Triangle(Point c1, Point c2, DrawingStyle style) {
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

    /** X coordinates of the three vertices: apex, base-right, base-left. */
    public double[] getXPoints() {
        return new double[]{(c1.x + c2.x) / 2, c2.x, c1.x};
    }

    /** Y coordinates of the three vertices, matching getXPoints(). */
    public double[] getYPoints() {
        return new double[]{c1.y, c2.y, c2.y};
    }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(Math.min(c1.x, c2.x), Math.min(c1.y, c2.y),
                Math.abs(c2.x - c1.x), Math.abs(c2.y - c1.y));
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new Triangle(new Point(c1.x + dx, c1.y + dy), new Point(c2.x + dx, c2.y + dy), style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setLineWidth(style.getLineWidth());
        if (style.isFilled()) {
            graphics.setFill(style.getColor());
            graphics.fillPolygon(getXPoints(), getYPoints(), 3);
        } else {
            graphics.setStroke(style.getColor());
            graphics.strokePolygon(getXPoints(), getYPoints(), 3);
        }
    }
}
