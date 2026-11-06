package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Anything that can be stored in the PaintModel and drawn on the canvas.
 * Each shape owns its geometry and its colour.
 */
public interface Shape {
    void draw(GraphicsContext graphics);
}
