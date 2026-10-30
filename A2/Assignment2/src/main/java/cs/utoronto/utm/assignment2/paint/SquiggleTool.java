package cs.utoronto.utm.assignment2.paint;

/**
 * Freehand drawing strategy.
 * Every press starts a separate stroke.
 */
public class SquiggleTool implements DrawingTool {
    private final PaintModel model;
    private boolean drawing;

    public SquiggleTool(PaintModel model) {
        this.model = model;
    }

    @Override
    public void mousePressed(Point point) {
        drawing = true;
        model.toSquiggle();
        model.addPoint(point);
    }

    @Override
    public void mouseDragged(Point point) {
        if (drawing) {
            model.addPoint(point);
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (drawing) {
            model.addPoint(point);
        }

        drawing = false;
    }

    @Override
    public void cancel() {
        drawing = false;
    }
}