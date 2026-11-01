package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Triangle drawing strategy with feedback in every drag direction.
 */
public class TriangleTool implements DrawingTool {
    private final PaintModel model;
    private Triangle preview;

    public TriangleTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        preview = new Triangle(point, point);
    }

    @Override
    public void mouseDragged(Point point) {
        if (preview !=null) {
            preview.setC2(point);
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (preview == null) {
            return;
        }

        preview.setC2(point);

        Triangle completed = preview;
        preview = null;
        model.addTriangle(completed);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview == null) {
            return;
        }

        graphics.setFill(Color.ORANGE);
        graphics.fillPolygon(preview.getXPoints(), preview.getYPoints(), 3);
    }

    @Override
    public void cancel() {
        preview = null;
    }
}
