package cs.utoronto.utm.assignment2.paint;
import javafx.scene.canvas.GraphicsContext;
/** Press for the start, drag to preview, release for the end. */
public class LineTool implements DrawingTool {
    private final PaintModel model;
    private Line preview;
    public LineTool(PaintModel model) { this.model = model; }
    /** Subclasses supply another line type using the same gesture. */
    protected Line createLine(Point point, DrawingStyle style) {
        return new Line(point, point, style);
    }
    @Override
    public void mousePressed(Point point) {
        preview = createLine(point, model.getCurrentStyle());
    }
    @Override
    public void mouseDragged(Point point) {
        if (preview != null) { preview.setEnd(point); }
    }
    @Override
    public void mouseReleased(Point point) {
        if (preview == null) { return; }
        preview.setEnd(point);
        Line completed = preview;
        preview = null;
        model.addShape(completed);
    }
    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview != null) { preview.draw(graphics); }
    }
    @Override
    public void cancel() { preview = null; }
}
