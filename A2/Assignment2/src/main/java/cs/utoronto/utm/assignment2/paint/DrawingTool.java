package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Rectangle2D;

/**
 * Strategy for one drawing mode.
 * Temporary previews belong to the tool, not the model.
 * The mouse and the keyboard controller both call these, points are already un-zoomed.
 */
public interface DrawingTool {
    default void mousePressed(Point point) {}

    /** Right click. */
    default void mouseSecondaryPressed(Point point) {}

    default void mouseDragged(Point point) {}

    /** End of the drag, this is where the tool adds its shape to the model. */
    default void mouseReleased(Point point) {}

    default void drawPreview(GraphicsContext graphics) {}

    /** Throw away the preview without changing the model. */
    default void cancel() {}

    /** Called when the paper gets bigger. */
    default void drawingAreaChanged(double width, double height) {}

    default void drawingAreaChanged(Rectangle2D bounds) {
        drawingAreaChanged(bounds.getWidth(), bounds.getHeight());
    }

    /** True if the tool is editing this shape so the canvas shouldn't draw it. */
    default boolean hidesShape(Shape shape) { return false; }

    /** True for one click tools like fill, dropper and zoom. */
    default boolean completesOnPress() { return false; }
}
