package cs.utoronto.utm.assignment2.paint;
import javafx.scene.canvas.GraphicsContext;
/** A straight line with settings captured at its start. */
public class Line implements Shape {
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
    public void draw(GraphicsContext graphics) {
        graphics.setStroke(style.getColor());
        graphics.setLineWidth(style.getLineWidth());
        graphics.strokeLine(start.x, start.y, end.x, end.y);
    }
}
