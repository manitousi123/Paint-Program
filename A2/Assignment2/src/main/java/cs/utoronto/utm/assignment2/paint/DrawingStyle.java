package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import java.util.Objects;

/**
 * Drawing settings captured when a shape is started.
 */
public final class DrawingStyle {
    private final Color color;
    private final boolean filled;

    public DrawingStyle(Color color) {
        this(color, true);
    }

    public DrawingStyle(Color color, boolean filled) {
        this.color = Objects.requireNonNull(color);
        this.filled = filled;
    }

    public Color getColor() {
        return color;
    }

    public boolean isFilled() {
        return filled;
    }
}
