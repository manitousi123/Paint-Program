package cs.utoronto.utm.assignment2.paint;
/** Uses the line gesture with an arrow as the completed shape. */
public class ArrowTool extends LineTool {
    public ArrowTool(PaintModel model) { super(model); }
    @Override
    protected Line createLine(Point point, DrawingStyle style) {
        return new Arrow(point, point, style);
    }
}
