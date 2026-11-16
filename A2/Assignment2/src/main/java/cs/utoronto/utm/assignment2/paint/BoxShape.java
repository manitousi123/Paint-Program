package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

/**
 * 2 corners to make a shape. One corner for mouse pressed and the other for release.
 * Rectangle, Oval, Square and Triangle all work like this so the shared code is here,
 * subclasses just say how to fill and stroke it.
 */
public abstract class BoxShape implements Shape {
    /** Lets BoxShapeTool make any of the shapes, e.g. Oval::new. */
    @FunctionalInterface
    public interface Factory {
        BoxShape create(Point c1, Point c2, DrawingStyle style);
    }

    /** c1 is where the mouse was pressed, c2 follows the mouse while drawing. */
    protected final Point c1;
    protected Point c2;
    protected final DrawingStyle style;

    protected BoxShape(Point c1, Point c2, DrawingStyle style) {
        this.c1 = c1;
        this.c2 = c2;
        this.style = style;
    }

    public void setC2(Point c2) {
        this.c2 = c2;
    }

    /** Makes the same kind of shape with new corners (used by copy). */
    protected abstract BoxShape create(Point c1, Point c2);

    protected abstract void fill(GraphicsContext graphics);

    protected abstract void stroke(GraphicsContext graphics);

    protected double left() { return Math.min(c1.x, c2.x); }
    protected double top() { return Math.min(c1.y, c2.y); }
    protected double width() { return Math.abs(c2.x - c1.x); }
    protected double height() { return Math.abs(c2.y - c1.y); }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(left(), top(), width(), height());
    }

    @Override
    public Shape copy(double dx, double dy) {
        return create(new Point(c1.x + dx, c1.y + dy), new Point(c2.x + dx, c2.y + dy));
    }

    @Override
    public void draw(GraphicsContext graphics) {
        style.applyTo(graphics);
        if (style.isFilled()) { fill(graphics); } else { stroke(graphics); }
    }
}
