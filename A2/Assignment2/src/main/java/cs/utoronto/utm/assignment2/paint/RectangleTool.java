package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Rectangle drawing strategy with feedback in every drag direction.
 */
public class RectangleTool implements DrawingTool {
    private final PaintModel model;
    private Rectangle preview;

    public RectangleTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        preview = new Rectangle(point, point, model.getCurrentStyle());
    }

    @Override
    public void mouseDragged(Point point) {
        if (preview != null) {
            preview.setC2(point);
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (preview == null) {
            return;
        }

        preview.setC2(point);

        Rectangle completed = preview;
        preview = null;
        model.addShape(completed);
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