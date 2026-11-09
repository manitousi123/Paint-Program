package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * 2 corners to make an Oval. One corner for mouse pressed and
 * the other for release
 */
public class Oval implements Shape {
    private Point c1;
    private Point c2;
    private final DrawingStyle style;

    public Oval(Point c1, Point c2, DrawingStyle style) {
        this.c1 = c1;
        this.c2 = c2;
        this.style = style;
    }

    public Point getC1()
    {
        return c1;
    }

    public Point getC2()
    {
        return c2;
    }
    public void setC2(Point c2)
    {
        this.c2 = c2;
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setLineWidth(style.getLineWidth());
        double x = Math.min(c1.x, c2.x);
        double y = Math.min(c1.y, c2.y);
        double width = Math.abs(c2.x - c1.x);
        double height = Math.abs(c2.y - c1.y);

        if (style.isFilled()) {
            graphics.setFill(style.getColor());
            graphics.fillOval(x, y, width, height);
        } else {
            graphics.setStroke(style.getColor());
            graphics.strokeOval(x, y, width, height);
        }
    }
}

