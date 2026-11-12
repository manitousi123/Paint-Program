package cs.utoronto.utm.assignment2.paint;
import javafx.scene.canvas.GraphicsContext;
/** A line with an arrowhead at its end. */
public class Arrow extends Line {
    public Arrow(Point start, Point end, DrawingStyle style) { super(start, end, style); }
    @Override
    public void draw(GraphicsContext graphics) {
        super.draw(graphics);
        Point start = getStart();
        Point end = getEnd();
        double length = Math.hypot(end.x - start.x, end.y - start.y);
        if (length == 0) { return; }
        double angle = Math.atan2(end.y - start.y, end.x - start.x);
        double head = Math.min(length * 0.4, 10 + getStyle().getLineWidth() * 2);
        double spread = Math.PI / 6;
        graphics.strokePolyline(
                new double[]{end.x - head * Math.cos(angle - spread), end.x,
                        end.x - head * Math.cos(angle + spread)},
                new double[]{end.y - head * Math.sin(angle - spread), end.y,
                        end.y - head * Math.sin(angle + spread)}, 3);
    }
}
