package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/** Oval that fits in the box made by the press and release points. */
public class Oval extends BoxShape {
    public Oval(Point c1, Point c2, DrawingStyle style) {
        super(c1, c2, style);
    }

    @Override
    protected BoxShape create(Point c1, Point c2) { return new Oval(c1, c2, style); }

    /** Inside the ellipse (plus the hit tolerance), not anywhere in its box. */
    @Override
    public boolean contains(Point point) {
        double rx = width() / 2 + HIT_TOLERANCE;
        double ry = height() / 2 + HIT_TOLERANCE;
        double nx = (point.x - (c1.x + c2.x) / 2) / rx;
        double ny = (point.y - (c1.y + c2.y) / 2) / ry;
        return nx * nx + ny * ny <= 1;
    }

    @Override
    protected void fill(GraphicsContext graphics) { graphics.fillOval(left(), top(), width(), height()); }

    @Override
    protected void stroke(GraphicsContext graphics) { graphics.strokeOval(left(), top(), width(), height()); }
}
