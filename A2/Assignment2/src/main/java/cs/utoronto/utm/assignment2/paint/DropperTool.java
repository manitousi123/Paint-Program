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
        model.setCurrentStyle(model.getCurrentStyle().withColor(panel.sampleColour(point)));
    }
}
