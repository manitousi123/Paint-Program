package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
/** A line with an arrowhead at its end. */
public class Arrow extends Line {
    /** Head can't be longer than 40% of the arrow. */
    private static final double MAX_HEAD_FRACTION = 0.4;
    /** Base head length, before adding extra length for the line width. */
    private static final double BASE_HEAD_LENGTH = 10;
    /** 30 degrees between the line and each side of the head. */
    private static final double BARB_ANGLE = Math.PI / 6;

    public Arrow(Point start, Point end, DrawingStyle style) { super(start, end, style); }

    @Override
    public Arrow withEndpoints(Point start, Point end) { return new Arrow(start, end, getStyle()); }

    /** Must return an Arrow; the inherited Line.copy() would drop the arrowhead. */
    @Override
    public Shape copy(double dx, double dy) {
        Point start = getStart();
        Point end = getEnd();
        return new Arrow(new Point(start.x + dx, start.y + dy), new Point(end.x + dx, end.y + dy), getStyle());
    }

    /** Select the shaft or either visible arrowhead segment. */
    @Override
    public boolean contains(Point point) {
        if (super.contains(point)) { return true; }
        double[][] head = headPoints();
        if (head == null) { return false; }
        double reach = getStyle().getLineWidth() / 2 + HIT_TOLERANCE;
        Point tip = getEnd();
        Point firstBarb = new Point(head[0][0], head[1][0]);
        Point secondBarb = new Point(head[0][2], head[1][2]);
        return Shape.distanceToSegment(point, firstBarb, tip) <= reach
                || Shape.distanceToSegment(point, tip, secondBarb) <= reach;
    }

    /** The line's box, grown to include the arrowhead's two barbs. */
    @Override
    public Bounds getBounds() {
        Bounds line = super.getBounds();
        double[][] head = headPoints();
        if (head == null) { return line; }
        double minX = line.getMinX(), minY = line.getMinY(), maxX = line.getMaxX(), maxY = line.getMaxY();
        for (int i = 0; i < 3; i++) {
            minX = Math.min(minX, head[0][i]);
            minY = Math.min(minY, head[1][i]);
            maxX = Math.max(maxX, head[0][i]);
            maxY = Math.max(maxY, head[1][i]);
        }
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        super.draw(graphics);
        double[][] head = headPoints();
        if (head == null) { return; }
        graphics.strokePolyline(head[0], head[1], 3);
    }

    /** X and Y coordinates of barb, tip, barb; null for a zero-length arrow. */
    private double[][] headPoints() {
        Point start = getStart();
        Point end = getEnd();
        double length = Math.hypot(end.x - start.x, end.y - start.y);
        if (length == 0) { return null; }
        double angle = Math.atan2(end.y - start.y, end.x - start.x);
        double head = Math.min(length * MAX_HEAD_FRACTION, BASE_HEAD_LENGTH + getStyle().getLineWidth() * 2);
        double spread = BARB_ANGLE;
        return new double[][]{
                {end.x - head * Math.cos(angle - spread), end.x, end.x - head * Math.cos(angle + spread)},
                {end.y - head * Math.sin(angle - spread), end.y, end.y - head * Math.sin(angle + spread)}
        };
    }
}
