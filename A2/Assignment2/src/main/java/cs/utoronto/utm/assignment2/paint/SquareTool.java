package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Square drawing strategy with feedback in every drag direction.
 */
public class SquareTool implements DrawingTool {
    private final PaintModel model;
    private Square preview;

    public SquareTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        preview = new Square(point, point, model.getCurrentStyle());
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

        Square completed = preview;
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
