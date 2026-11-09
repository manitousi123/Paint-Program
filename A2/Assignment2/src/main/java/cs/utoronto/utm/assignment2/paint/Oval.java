package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;


/**
 * 2 corners to make an Oval. One corner for mouse pressed and
 * the other for release
 */
public class Oval implements Shape {
    private Point c1;
    private Point c2;

    public Oval(Point c1, Point c2)
    {
        this.c1 = c1;
        this.c2 = c2;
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
        graphics.setFill(Color.MAGENTA);
        graphics.fillOval(
                Math.min(c1.x, c2.x),
                Math.min(c1.y, c2.y),
                Math.abs(c2.x - c1.x),
                Math.abs(c2.y - c1.y)
        );
    }
}

