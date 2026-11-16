package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Isosceles triangle defined by two drag points. The apex is at the press height, the base at the release height.
 */
public class Triangle extends BoxShape {
    private static final int VERTICES = 3;

    public Triangle(Point c1, Point c2, DrawingStyle style) {
        super(c1, c2, style);
    }

    @Override
    protected BoxShape create(Point c1, Point c2) { return new Triangle(c1, c2, style); }

    /** X coordinates of the three vertices: apex, base-right, base-left. */
    private double[] xPoints() {
        return new double[]{(c1.x + c2.x) / 2, c2.x, c1.x};
    }

    /** Y coordinates of the three vertices, matching xPoints(). */
    private double[] yPoints() {
        return new double[]{c1.y, c2.y, c2.y};
    }

    @Override
    protected void fill(GraphicsContext graphics) { graphics.fillPolygon(xPoints(), yPoints(), VERTICES); }

    @Override
    protected void stroke(GraphicsContext graphics) { graphics.strokePolygon(xPoints(), yPoints(), VERTICES); }
}
