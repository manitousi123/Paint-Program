package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

/** A straight line with settings captured at its start. */
public class Line implements EditableLine {
    private final Point start;
    private Point end;
    private final DrawingStyle style;

    public Line(Point start, Point end, DrawingStyle style) {
        this.start = start;
        this.end = end;
        this.style = style;
    }

    public void setEnd(Point end) { this.end = end; }
    public Point getStart() { return start; }
    public Point getEnd() { return end; }
    public DrawingStyle getStyle() { return style; }

    @Override
    public Line withEndpoints(Point start, Point end) { return new Line(start, end, style); }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(Math.min(start.x, end.x), Math.min(start.y, end.y),
                Math.abs(end.x - start.x), Math.abs(end.y - start.y));
    }

    /** Close to the line itself, not anywhere in its bounding box. */
    @Override
    public boolean contains(Point point) {
        return Shape.distanceToSegment(point, start, end) <= style.getLineWidth() / 2 + HIT_TOLERANCE;
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new Line(new Point(start.x + dx, start.y + dy), new Point(end.x + dx, end.y + dy), style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setStroke(style.getColor());
        graphics.setLineWidth(style.getLineWidth());
        graphics.strokeLine(start.x, start.y, end.x, end.y);
    }
}