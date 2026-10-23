package cs.utoronto.utm.assignment2.paint;

/**
 * 2 corners to make a rectangle. One corner for mouse pressed and
 * the other for release
 */
public class Rectangle {
    private Point c1;
    private Point c2;

    public Rectangle(Point c1, Point c2)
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

}
