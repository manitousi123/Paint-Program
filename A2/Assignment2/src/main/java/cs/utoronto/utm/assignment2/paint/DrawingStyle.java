package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import java.util.Objects;

/**
 * Drawing settings captured when a shape is started.
 */
public final class DrawingStyle {
    private final Color color;
    private final boolean filled;
    private final double lineWidth;

    public DrawingStyle(Color color) {
        this(color, true);
    }

    public DrawingStyle(Color color, boolean filled) {
        this(color, filled, 1);
    }

    public DrawingStyle(Color color, boolean filled, double lineWidth) {
        if (!Double.isFinite(lineWidth) || lineWidth <= 0) {
            throw new IllegalArgumentException("Line width must be positive and finite");
        }
        this.color = Objects.requireNonNull(color);
        this.filled = filled;
        this.lineWidth = lineWidth;
    }

    public Color getColor() {
        return color;
    }

    public boolean isFilled() {
        return filled;
    }

    public double getLineWidth() {
        return lineWidth;
    }
}
