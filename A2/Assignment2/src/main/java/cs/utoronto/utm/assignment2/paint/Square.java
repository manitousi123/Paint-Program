package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/** Square that starts at the press point. Side is the smaller of the two drag distances. */
public class Square extends BoxShape {
    public Square(Point c1, Point c2, DrawingStyle style) {
        super(c1, c2, style);
    }

    @Override
    protected BoxShape create(Point c1, Point c2) { return new Square(c1, c2, style); }

    private double side() { return Math.min(Math.abs(c2.x - c1.x), Math.abs(c2.y - c1.y)); }

    /** Left edge; flips to the left of c1 when dragging left. */
    @Override
    protected double left() { return c2.x >= c1.x ? c1.x : c1.x - side(); }

    /** Top edge; flips above c1 when dragging up. */
    @Override
    protected double top() { return c2.y >= c1.y ? c1.y : c1.y - side(); }

    @Override
    protected double width() { return side(); }

    @Override
    protected double height() { return side(); }

    @Override
    protected void fill(GraphicsContext graphics) { graphics.fillRect(left(), top(), side(), side()); }

    @Override
    protected void stroke(GraphicsContext graphics) { graphics.strokeRect(left(), top(), side(), side()); }
}
