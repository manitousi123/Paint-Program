package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

/**
 * One freehand stroke: an ordered list of points joined by straigh lines.
 */
public class Squiggle implements Shape {
    private final List<Point> points = new ArrayList<>();
    private final DrawingStyle style;

    public Squiggle(DrawingStyle style) {
        this.style = style;
    }

    public void addPoint(Point point) {
        points.add(point);
    }

    @Override
    public boolean autoSelectAfterCreation() { return false; }

    @Override
    public Bounds getBounds() {
        if (points.isEmpty()) {
            return new BoundingBox(0, 0, 0, 0);
        }
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Point p : points) {
            minX = Math.min(minX, p.x);
            minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x);
            maxY = Math.max(maxY, p.y);
        }
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /** Close to the stroke itself, not anywhere in its bounding box. */
    @Override
    public boolean contains(Point point) {
        double reach = style.getLineWidth() / 2 + HIT_TOLERANCE;
        if (points.size() == 1) {
            return Shape.distanceToSegment(point, points.get(0), points.get(0)) <= reach;
        }
        for (int i = 0; i < points.size() - 1; i++) {
            if (Shape.distanceToSegment(point, points.get(i), points.get(i + 1)) <= reach) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Shape copy(double dx, double dy) {
        Squiggle copy = new Squiggle(style);
        for (Point p : points) {
            copy.addPoint(new Point(p.x + dx, p.y + dy));
        }
        return copy;
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setLineWidth(style.getLineWidth());
        graphics.setStroke(style.getColor());

        for (int i = 0; i < points.size() - 1; i++) {
            Point first = points.get(i);
            Point second = points.get(i + 1);

            graphics.strokeLine(first.x, first.y, second.x, second.y);
        }
    }
}
