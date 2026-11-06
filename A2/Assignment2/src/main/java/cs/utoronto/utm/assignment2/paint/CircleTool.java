package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

import javafx.scene.canvas.GraphicsContext;

/**
 * Circle drawing strategy:
 * press for the centre, drag for the radius, release to save.
 */
public class CircleTool implements DrawingTool {
    private final PaintModel model;
    private Circle preview;

    public CircleTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        preview = new Circle(point, 0);
    }

    @Override
    public void mouseDragged(Point point) {
        if (preview != null) {
            Point centre = preview.getCentre();

            preview.setRadius(
                    Math.hypot(point.x - centre.x, point.y - centre.y)
            );
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (preview == null) {
            return;
        }

        mouseDragged(point);

        Circle completed = preview;
        preview = null;
        model.addCircle(completed);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview != null) {
            preview.draw(graphics);
        }
    }

    @Override
    public void cancel() {
        preview = null;
    }
}