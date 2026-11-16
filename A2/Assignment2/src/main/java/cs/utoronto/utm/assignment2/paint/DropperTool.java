package cs.utoronto.utm.assignment2.paint;

/** Picks the visible paper colour without adding anything to the drawing. */
public class DropperTool implements DrawingTool {
    private final PaintModel model;
    private final PaintPanel panel;

    public DropperTool(PaintModel model, PaintPanel panel) { this.model = model; this.panel = panel; }

    @Override
    public boolean completesOnPress() { return true; }

    @Override
    public void mousePressed(Point point) {
        DrawingStyle current = model.getCurrentStyle();
        model.setCurrentStyle(new DrawingStyle(panel.sampleColour(point),
                current.isFilled(), current.getLineWidth()));
    }
}
