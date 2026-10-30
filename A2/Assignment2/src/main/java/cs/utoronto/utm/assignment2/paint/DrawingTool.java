package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Strategy for one drawing mode.
 * Temporary previews belong to the tool, not the model.
 */
public interface DrawingTool {
    default void mousePressed(Point point) {}

    default void mouseDragged(Point point) {}

    default void mouseReleased(Point point) {}

    default void drawPreview(GraphicsContext graphics) {}

    default void cancel() {}
}