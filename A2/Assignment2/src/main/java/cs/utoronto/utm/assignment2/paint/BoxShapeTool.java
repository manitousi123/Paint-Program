package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Drawing strategy for rectangle, oval, square and triangle. Press for one corner,
 * drag to preview, release to save. e.g. new BoxShapeTool(model, Oval::new)
 */
public class BoxShapeTool implements DrawingTool {
    private final PaintModel model;
    private final BoxShape.Factory factory;
    private BoxShape preview;

    public BoxShapeTool(PaintModel model, BoxShape.Factory factory) {
        this.model = model;
        this.factory = factory;
    }

    @Override
    public void mousePressed(Point point) {
        preview = factory.create(point, point, model.getCurrentStyle());
    }

    @Override
    public void mouseDragged(Point point) {
        if (preview != null) { preview.setC2(point); }
    }

    @Override
    public void mouseReleased(Point point) {
        if (preview == null) { return; }
        preview.setC2(point);
        BoxShape completed = preview;
        preview = null;
        model.addShape(completed);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview != null) { preview.draw(graphics); }
    }

    @Override
    public void cancel() {
        preview = null;
    }
}
