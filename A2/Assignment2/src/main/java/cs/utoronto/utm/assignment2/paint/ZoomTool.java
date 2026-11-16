package cs.utoronto.utm.assignment2.paint;

/** Click to zoom in; right-click to zoom out. */
public class ZoomTool implements DrawingTool {
    private final PaintPanel panel;
    public ZoomTool(PaintPanel panel) { this.panel = panel; }
    @Override
    public boolean completesOnPress() { return true; }
    @Override
    public void mousePressed(Point point) { panel.changeZoom(true); }
    @Override
    public void mouseSecondaryPressed(Point point) { panel.changeZoom(false); }
}
