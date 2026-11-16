package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Rectangle2D;

/**
 * Strategy for one drawing mode.
 * Temporary previews belong to the tool, not the model.
 */
public interface DrawingTool {
    default void mousePressed(Point point) {}

    default void mouseSecondaryPressed(Point point) {}

    default void mouseDragged(Point point) {}

    default void mouseReleased(Point point) {}

    default void drawPreview(GraphicsContext graphics) {}

    default void cancel() {}

    default void drawingAreaChanged(double width, double height) {}

    default void drawingAreaChanged(Rectangle2D bounds) {
        drawingAreaChanged(bounds.getWidth(), bounds.getHeight());
    }

    default boolean hidesShape(Shape shape) { return false; }

    default boolean completesOnPress() { return false; }
}
