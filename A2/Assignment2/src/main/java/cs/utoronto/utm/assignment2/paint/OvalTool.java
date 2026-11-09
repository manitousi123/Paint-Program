package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Oval drawing strategy: press and release are opposite corners of the bounding box.
 */
public class OvalTool implements DrawingTool {
    private final PaintModel model;
    private Oval preview;

    public OvalTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point p) {
        preview = new Oval(p, p, model.getCurrentStyle());
    }

    @Override
    public void mouseDragged(Point p) {
        if (preview != null) {
            preview.setC2(p);
        }
    }

    @Override
    public void mouseReleased(Point p) {
        if (preview == null) {
            return;
        }

        preview.setC2(p);

        Oval completed = preview;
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

