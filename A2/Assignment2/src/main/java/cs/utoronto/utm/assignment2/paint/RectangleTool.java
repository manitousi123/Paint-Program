package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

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
        preview = new Rectangle(point, point);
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
        model.addRectangle(completed);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview == null) {
            return;
        }

        Point first = preview.getC1();
        Point second = preview.getC2();

        graphics.setFill(Color.PURPLE);
        graphics.fillRect(
                Math.min(first.x, second.x),
                Math.min(first.y, second.y),
                Math.abs(second.x - first.x),
                Math.abs(second.y - first.y)
        );
    }

    @Override
    public void cancel() {
        preview = null;
    }
}