package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/** Rectangle with the press and release points as opposite corners. */
public class Rectangle extends BoxShape {
    public Rectangle(Point c1, Point c2, DrawingStyle style) {
        super(c1, c2, style);
    }

    @Override
    protected BoxShape create(Point c1, Point c2) { return new Rectangle(c1, c2, style); }

    @Override
    protected void fill(GraphicsContext graphics) { graphics.fillRect(left(), top(), width(), height()); }

    @Override
    protected void stroke(GraphicsContext graphics) { graphics.strokeRect(left(), top(), width(), height()); }
}
