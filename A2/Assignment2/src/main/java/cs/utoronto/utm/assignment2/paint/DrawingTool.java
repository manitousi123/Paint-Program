package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Rectangle2D;

/**
 * Strategy for one drawing mode.
 * Temporary previews belong to the tool, not the model.
 * The mouse and keyboard controller both call these methods with artwork coordinates.
 */
public interface DrawingTool {
    default void mousePressed(Point point) {}

    default void mouseDragged(Point point) {}

    /** Ends the gesture. Shape tools save here; text waits for {@link TextTool#commit()}. */
    default void mouseReleased(Point point) {}

    default void drawPreview(GraphicsContext graphics) {}

    /** Throw away the preview without changing the model. */
    default void cancel() {}

    /** Supplies logical paper dimensions to tools that constrain input to the paper. */
    default void drawingAreaChanged(double width, double height) {}

    /** Supplies the paper bounds, including its origin after centred growth. */
    default void drawingAreaChanged(Rectangle2D bounds) {
        drawingAreaChanged(bounds.getWidth(), bounds.getHeight());
    }

    /** True if the tool is editing this shape so the canvas shouldn't draw it. */
    default boolean hidesShape(Shape shape) { return false; }

    /** True for one click tools like the colour selector. */
    default boolean completesOnPress() { return false; }
}
