package cs.utoronto.utm.assignment2.paint;

/** A point on the drawing (not zoomed). x and y can't change after it's made. */
public final class Point {
        final double x, y;

        Point(double x, double y) {
                this.x = x;
                this.y = y;
        }
}
