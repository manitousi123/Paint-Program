package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Bounds;

/**
 * Anything that can be stored in the PaintModel and drawn on the canvas.
 * Each shape owns its geometry and its colour.
 * Saved shapes aren't edited directly, moving/resizing/erasing makes a new shape
 * and swaps it in so it can be undone.
 */
public interface Shape {
    /** How close a click has to be to select a shape. */
    double HIT_TOLERANCE = 4;

    void draw(GraphicsContext graphics);

    /** Box around the shape. */
    Bounds getBounds();

    /** True if clicking at point should select this shape. Default is anywhere in the box. */
    default boolean contains(Point point) {
        Bounds b = getBounds();
        return point.x >= b.getMinX() - HIT_TOLERANCE && point.x <= b.getMaxX() + HIT_TOLERANCE
                && point.y >= b.getMinY() - HIT_TOLERANCE && point.y <= b.getMaxY() + HIT_TOLERANCE;
    }

    /** Whether a newly drawn object should immediately show selection controls. */
    default boolean autoSelectAfterCreation() { return true; }

    /** A new copy of this shape moved by dx, dy. */
    Shape copy(double dx, double dy);

    /** Shortest distance from p to the line segment from a to b. */
    static double distanceToSegment(Point p, Point a, Point b) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared == 0) {
            return Math.hypot(p.x - a.x, p.y - a.y);
        }
        double t = ((p.x - a.x) * dx + (p.y - a.y) * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(p.x - (a.x + t * dx), p.y - (a.y + t * dy));
    }
}
