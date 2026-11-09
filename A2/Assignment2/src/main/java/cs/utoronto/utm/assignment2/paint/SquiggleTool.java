package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Freehand drawing strategy.
 * Every press starts a separate stroke, which is added to the model on release.
 */
public class SquiggleTool implements DrawingTool {
    private final PaintModel model;
    private Squiggle preview;

    public SquiggleTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        preview = new Squiggle(model.getCurrentStyle());
        preview.addPoint(point);
    }

    @Override
    public void mouseDragged(Point point) {
        if (preview != null) {
            preview.addPoint(point);
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (preview == null ) {
            return;
        }

        preview.addPoint(point);

        Squiggle completed = preview;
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