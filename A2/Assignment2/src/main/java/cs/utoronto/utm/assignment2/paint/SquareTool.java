package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import javax.tools.Tool;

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
        preview = new Square(point, point);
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
        model.addSquare(completed);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview == null) {
            return;
        }

        graphics.setFill(Color.BLUE);
        graphics.fillRect(
                preview.getX(),
                preview.getY(),
                preview.getSide(),
                preview.getSide()
        );
    }

    @Override
    public void cancel() {
        preview = null;
    }

}
