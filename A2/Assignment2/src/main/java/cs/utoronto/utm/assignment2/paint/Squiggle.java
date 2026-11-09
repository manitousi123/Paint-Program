package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * One freehand stroke: an ordered list of points joined by straigh lines.
 */
public class Squiggle implements Shape {
    private final List<Point> points = new ArrayList<>();

    public void addPoint(Point point) {
        points.add(point);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.setStroke(Color.BLACK);

        for (int i = 0; i < points.size() - 1; i++) {
            Point first = points.get(i);
            Point second = points.get(i + 1);

            graphics.strokeLine(first.x, first.y, second.x, second.y);
        }
    }
}
