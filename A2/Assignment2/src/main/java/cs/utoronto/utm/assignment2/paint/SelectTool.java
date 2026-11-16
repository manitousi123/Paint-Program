package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;

/**
 * Selection strategy: pressing picks the topmost shape under the cursor,
 * dragging shows where it will go, and releasing moves it there.
 * Pressing on empty canvas clears the selection.
 */
public class SelectTool implements DrawingTool {
    private final PaintModel model;

    /** Where the drag started, or null when not dragging a shape. */
    private Point dragStart;

    /** Copy of the selected shape following the cursor during a drag. */
    private Shape preview;

    public SelectTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        Shape hit = model.shapeAt(point);
        model.select(hit);
        dragStart = hit == null ? null : point;
        preview = null;
    }

    @Override
    public void mouseDragged(Point point) {
        Shape selected = model.getSelected();
        if (dragStart == null || selected == null) {
            return;
        }
        preview = selected.copy(point.x - dragStart.x, point.y - dragStart.y);
    }

    @Override
    public void mouseReleased(Point point) {
        if (dragStart == null) {
            return;
        }
        double dx = point.x - dragStart.x;
        double dy = point.y - dragStart.y;
        dragStart = null;
        preview = null;
        model.moveSelected(dx, dy);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview != null) {
            preview.draw(graphics);
        }
    }

    @Override
    public boolean hidesShape(Shape shape) { return preview != null && shape == model.getSelected(); }

    @Override
    public void cancel() {
        dragStart = null;
        preview = null;
    }
}