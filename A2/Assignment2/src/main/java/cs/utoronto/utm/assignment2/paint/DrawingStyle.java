package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import java.util.Objects;

/**
 * Drawing settings captured when a shape is started.
 */
public final class DrawingStyle {
    private final Color color;

    public DrawingStyle(Color color) {
        this.color = Objects.requireNonNull(color);
    }

    public Color getColor() {
        return color;
    }
}