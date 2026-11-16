package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Rectangle2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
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
    private final SelectionOverlay selectionOverlay;
    private Shape transformOriginal, transformPreview;
    private double drawingWidth = DRAWING_WIDTH;
    private double drawingHeight = DRAWING_HEIGHT;
    private final ReadOnlyDoubleWrapper zoom = new ReadOnlyDoubleWrapper(1);
    public PaintPanel(PaintModel model) {
        super(DRAWING_WIDTH, DRAWING_HEIGHT);
        this.model = model;
        this.tool = new CircleTool(model);
        this.keyboardController = new KeyboardDrawingController(this);
        this.selectionOverlay = new SelectionOverlay(model, this);
        model.addObserver(this);
        setId("paintCanvas");
        setFocusTraversable(true);
        setAccessibleText("Drawing canvas");
        setAccessibleHelp("Enable keyboard drawing, then use arrow keys to move, Enter to start or finish, and Escape to cancel.");
        setOnMousePressed(event -> {
            keyboardController.cancelStroke();
            requestFocus();
            if (event.getButton() == MouseButton.SECONDARY) {
                tool.mouseSecondaryPressed(drawingPoint(event.getX(), event.getY()));
            } else if (event.getButton() == MouseButton.PRIMARY) {
                startDrawing(drawingPoint(event.getX(), event.getY()));
            }
        });
        setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) { continueDrawing(drawingPoint(event.getX(), event.getY())); }
        });
        setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) { finishDrawing(drawingPoint(event.getX(), event.getY())); }
        });
    }
    public SelectionOverlay getSelectionOverlay() { return selectionOverlay; }
    public boolean isEditingShape(Shape shape) { return tool.hidesShape(shape); }
    public boolean isTextTool() { return tool instanceof TextTool; }
    public void previewTransform(Shape original, Shape preview) {
        transformOriginal = original; transformPreview = preview; redraw();
    }
    public KeyboardDrawingController getKeyboardController() { return keyboardController; }
    public double getDrawingWidth() { return drawingWidth; }
    public double getDrawingHeight() { return drawingHeight; }
    public double getZoom() { return zoom.get(); }
    public ReadOnlyDoubleProperty zoomProperty() { return zoom.getReadOnlyProperty(); }
    public boolean toolCompletesOnPress() { return tool.completesOnPress(); }

    public void changeZoom(boolean increase) {
        double[] levels = {0.25, 0.5, 0.75, 1, 1.25, 1.5, 2, 3, 4};
        if (increase) {
            for (double level : levels) { if (level > getZoom()) { setZoom(level); return; } }
        } else {
            for (int i = levels.length - 1; i >= 0; i--) {
                if (levels[i] < getZoom()) { setZoom(levels[i]); return; }
            }
        }
    }

    /** A logical-resolution view of the completed artwork, excluding editor overlays. */
    public WritableImage renderArtwork() {
        Canvas canvas = new Canvas(Math.ceil(drawingWidth), Math.ceil(drawingHeight));
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (Shape shape : model.getShapes()) { shape.draw(graphics); }
        return canvas.snapshot(null, null);
    }

    public Color sampleColour(Point point) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.WHITE);
        var pixel = localToParent(point.x * getZoom(), point.y * getZoom());
        parameters.setViewport(new Rectangle2D(pixel.getX(), pixel.getY(), 1, 1));
        return snapshot(parameters, null).getPixelReader().getColor(0, 0);
    }

    /** Grow the paper without cropping drawings when the window becomes smaller. */
    public void growDrawingArea(double width, double height) {
        if (!Double.isFinite(width) || !Double.isFinite(height) || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Drawing dimensions must be positive and finite");
        }
        double nextWidth = Math.max(drawingWidth, width);
        double nextHeight = Math.max(drawingHeight, height);
        if (nextWidth == drawingWidth && nextHeight == drawingHeight) { return; }
        drawingWidth = nextWidth;
        drawingHeight = nextHeight;
        resizeCanvas();
    }

    public void setZoom(double zoom) {
        if (!Double.isFinite(zoom) || zoom < 0.25 || zoom > 4) {
            throw new IllegalArgumentException("Zoom must be between 25% and 400%");
        }
        this.zoom.set(zoom);
        resizeCanvas();
    }

    private void resizeCanvas() {
        setWidth(drawingWidth * getZoom());
        setHeight(drawingHeight * getZoom());
        tool.drawingAreaChanged(drawingWidth, drawingHeight);
        redraw();
    }
    private Point drawingPoint(double x, double y) {
        return new Point(Math.max(0, Math.min(drawingWidth - 1, x / getZoom())),
                Math.max(0, Math.min(drawingHeight - 1, y / getZoom())));
    }
    public void startDrawing(Point point) {
        model.select(null);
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
        selectionOverlay.cancel();
        tool.cancel();
        redraw();
    }
    public void setTool(DrawingTool nextTool) {
        Objects.requireNonNull(nextTool, "Drawing tool cannot be null");
        keyboardController.cancelStroke();
        tool.cancel();
        model.select(null); // switching tools ends the current selection
        tool = nextTool;
        tool.drawingAreaChanged(drawingWidth, drawingHeight);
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
        graphics.scale(getZoom(), getZoom());
        for (Shape shape : model.getShapes()) {
            if (!tool.hidesShape(shape)) {
                if (shape == transformOriginal && transformPreview != null) { transformPreview.draw(graphics); }
                else { shape.draw(graphics); }
            }
        }
        graphics.save();
        tool.drawPreview(graphics);
        graphics.restore();
        graphics.restore();
        if (selectionOverlay != null) { selectionOverlay.refresh(); }
    }
}
