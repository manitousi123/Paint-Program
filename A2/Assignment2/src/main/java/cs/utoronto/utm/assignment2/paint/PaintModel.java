package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Observable;

public class PaintModel extends Observable {
    private final List<Shape> shapes = new ArrayList<>();
    private DrawingStyle currentStyle = new DrawingStyle(Color.BLACK);
    public void addShape(Shape shape) {
        shapes.add(shape);
        this.setChanged();
        this.notifyObservers();
    }

    /** Read-only view, in drawing order (oldest first). */
    public List<Shape> getShapes() {
        return Collections.unmodifiableList(shapes);
    }
    public DrawingStyle getCurrentStyle() {
        return currentStyle;
    }

    public void setCurrentStyle(DrawingStyle style) {
        currentStyle = Objects.requireNonNull(style);
    }
}
