package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Bounds;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Objects;
import java.util.Observable;
import java.util.Observer;
/** Drawing surface shared by mouse and keyboard input. */
public class PaintPanel extends Canvas implements Observer {
    private static final double DRAWING_WIDTH = 300;
    private static final double DRAWING_HEIGHT = 300;
    private final PaintModel model;
    private final KeyboardDrawingController keyboardController;
    private DrawingTool tool;
    private double zoom = 1;
    public PaintPanel(PaintModel model) {
        super(DRAWING_WIDTH, DRAWING_HEIGHT);
        this.model = model;
        this.tool = new CircleTool(model);
        this.keyboardController = new KeyboardDrawingController(this);
        model.addObserver(this);
        setId("paintCanvas");
        setFocusTraversable(true);
        setAccessibleText("Drawing canvas");
        setAccessibleHelp("Enable keyboard drawing, then use arrow keys to move, Enter to start or finish, and Escape to cancel.");
        setOnMousePressed(event -> {
            keyboardController.cancelStroke();
            requestFocus();
            startDrawing(drawingPoint(event.getX(), event.getY()));
        });
        setOnMouseDragged(event -> continueDrawing(drawingPoint(event.getX(), event.getY())));
        setOnMouseReleased(event -> finishDrawing(drawingPoint(event.getX(), event.getY())));
    }
    public KeyboardDrawingController getKeyboardController() { return keyboardController; }
    public double getDrawingWidth() { return DRAWING_WIDTH; }
    public double getDrawingHeight() { return DRAWING_HEIGHT; }
    public double getZoom() { return zoom; }
    public void setZoom(double zoom) {
        if (!Double.isFinite(zoom) || zoom < 0.25 || zoom > 4) {
            throw new IllegalArgumentException("Zoom must be between 25% and 400%");
        }
        this.zoom = zoom;
        setWidth(DRAWING_WIDTH * zoom);
        setHeight(DRAWING_HEIGHT * zoom);
        redraw();
    }
    private Point drawingPoint(double x, double y) {
        return new Point(Math.max(0, Math.min(DRAWING_WIDTH - 1, x / zoom)),
                Math.max(0, Math.min(DRAWING_HEIGHT - 1, y / zoom)));
    }
    public void startDrawing(Point point) {
        tool.cancel();
        tool.mousePressed(point);
        redraw();
    }
    public void continueDrawing(Point point) {
        tool.mouseDragged(point);
        redraw();
    }
    public void finishDrawing(Point point) {
        tool.mouseReleased(point);
        redraw();
    }
    public void cancelDrawing() {
        tool.cancel();
        redraw();
    }
    public void setTool(DrawingTool nextTool) {
        Objects.requireNonNull(nextTool, "Drawing tool cannot be null");
        keyboardController.cancelStroke();
        tool.cancel();
        model.select(null); // switching tools ends the current selection
        tool = nextTool;
        if (keyboardController.isEnabled()) { requestFocus(); }
        redraw();
    }
    @Override
    public void update(Observable observable, Object argument) { redraw(); }
    private void redraw() {
        GraphicsContext graphics = getGraphicsContext2D();
        graphics.setTransform(1, 0, 0, 1, 0, 0);
        graphics.clearRect(0, 0, getWidth(), getHeight());
        graphics.save();
        graphics.scale(zoom, zoom);
        for (Shape shape : model.getShapes()) { shape.draw(graphics); }
        drawSelection(graphics);
        graphics.save();
        tool.drawPreview(graphics);
        graphics.restore();
        graphics.restore();
    }
    /** Dashed box around the selected shape, drawn on top of everything. */
    private void drawSelection(GraphicsContext graphics) {
        Shape selected = model.getSelected();
        if (selected == null) { return; }
        Bounds b = selected.getBounds();
        double pad = 3;
        graphics.save();
        graphics.setStroke(Color.DODGERBLUE);
        graphics.setLineWidth(1);
        graphics.setLineDashes(4, 4);
        graphics.strokeRect(b.getMinX() - pad, b.getMinY() - pad, b.getWidth() + 2 * pad, b.getHeight() + 2 * pad);
        graphics.restore();
    }
}