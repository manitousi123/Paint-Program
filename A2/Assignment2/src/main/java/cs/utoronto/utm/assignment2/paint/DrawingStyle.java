package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Objects;

/**
 * Drawing settings captured when a shape is started.
 * Can't be changed, so changing the settings later doesn't change old shapes.
 */
public final class DrawingStyle {
    /** Biggest line width in the Width dropdown. */
    public static final int MAX_LINE_WIDTH = 10;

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

    /** Same style but with a different colour. */
    public DrawingStyle withColor(Color value) {
        return new DrawingStyle(value, filled, lineWidth);
    }

    /** Sets the fill colour, stroke colour and line width before drawing. */
    public void applyTo(GraphicsContext graphics) {
        graphics.setFill(color);
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
    }
}
