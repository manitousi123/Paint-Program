package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Bounds;

/**
 * Anything that can be stored in the PaintModel and drawn on the canvas.
 * Each shape owns its geometry and its colour.
 */
public interface Shape {
    double HIT_TOLERANCE = 4;

    void draw(GraphicsContext graphics);

    Bounds getBounds();

    default boolean contains(Point point) {
        Bounds b = getBounds();
        return point.x >= b.getMinX() - HIT_TOLERANCE && point.x <= b.getMaxX() + HIT_TOLERANCE
                && point.y >= b.getMinY() - HIT_TOLERANCE && point.y <= b.getMaxY() + HIT_TOLERANCE;
    }

    /** Whether a newly drawn object should immediately show selection controls. */
    default boolean autoSelectAfterCreation() { return true; }

    Shape copy(double dx, double dy);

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
