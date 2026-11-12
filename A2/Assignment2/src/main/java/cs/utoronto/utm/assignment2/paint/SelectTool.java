package cs.utoronto.utm.assignment2.paint;

/**
 * Selection strategy: clicking picks the topmost shape under the cursor.
 * Clicking empty canvas clears the selection.
 */
public class SelectTool implements DrawingTool {
    private final PaintModel model;

    public SelectTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        model.select(model.shapeAt(point));
    }
}