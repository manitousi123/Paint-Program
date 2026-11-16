package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Bounds;
import javafx.geometry.BoundingBox;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.scene.transform.Transform;

/**
 * Decorates any shape with a transform, preserving its original geometry.
 * Wrapping it again just combines the transforms.
 */
public final class TransformedShape implements Shape {
    /** Smallest selection box size. */
    private static final double MIN_SELECTION_SIZE = 8;
    private final Shape source;
    private final Affine transform;

    public TransformedShape(Shape source, Transform transform) {
        if (source instanceof TransformedShape previous) {
            this.source = previous.source;
            this.transform = new Affine(transform);
            this.transform.append(previous.transform);
        } else {
            this.source = source;
            this.transform = new Affine(transform);
        }
    }

    public Shape getSource() { return source; }
    public Affine getTransform() { return new Affine(transform); }
    /** The shape without its transform. */
    public static Shape sourceOf(Shape shape) {
        return shape instanceof TransformedShape transformed ? transformed.source : shape;
    }
    /** The shape's transform, or an empty one if it has none. */
    public static Affine transformOf(Shape shape) {
        return shape instanceof TransformedShape transformed ? transformed.getTransform() : new Affine();
    }

    /** A small minimum box also gives horizontal/vertical lines usable handles. */
    public static Bounds selectionBounds(Shape shape) {
        Bounds b = sourceOf(shape).getBounds();
        double w = Math.max(MIN_SELECTION_SIZE, b.getWidth()), h = Math.max(MIN_SELECTION_SIZE, b.getHeight());
        return new BoundingBox(b.getCenterX() - w / 2, b.getCenterY() - h / 2, w, h);
    }

    @Override
    public boolean autoSelectAfterCreation() { return source.autoSelectAfterCreation(); }

    @Override
    public Bounds getBounds() { return transform.transform(source.getBounds()); }

    @Override
    public boolean contains(Point point) {
        try {
            Point2D local = transform.inverseTransform(point.x, point.y);
            return source.contains(new Point(local.getX(), local.getY()));
        } catch (NonInvertibleTransformException exception) { return false; }
    }

    @Override
    public Shape copy(double dx, double dy) {
        Affine moved = new Affine(transform);
        moved.prependTranslation(dx, dy);
        return new TransformedShape(source.copy(0, 0), moved);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.save();
        graphics.transform(transform);
        source.draw(graphics);
        graphics.restore();
    }
}
