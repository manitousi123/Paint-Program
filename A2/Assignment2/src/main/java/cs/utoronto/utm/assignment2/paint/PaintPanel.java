package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Point2D;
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
/**
 * Drawing surface shared by mouse and keyboard input.
 * Redraws all the shapes when the model changes and passes mouse input to the current tool.
 * The drawing size is in un-zoomed pixels, the canvas on screen is that times the zoom.
 */
public class PaintPanel extends Canvas implements Observer {
    /** Starting size of the paper before the window resizes it. */
    public static final double INITIAL_SIZE = 300;
    public static final double MIN_ZOOM = 0.25;
    public static final double MAX_ZOOM = 4;
    /** Zoom in/out steps through these. */
    private static final double[] ZOOM_LEVELS = {MIN_ZOOM, 0.5, 0.75, 1, 1.25, 1.5, 2, 3, MAX_ZOOM};

    private final PaintModel model;
    private final KeyboardDrawingController keyboardController;
    private DrawingTool tool;
    private final SelectionOverlay selectionOverlay;
    /** While dragging a selection handle, draw the preview instead of the original. */
    private Shape transformOriginal, transformPreview;
    private double drawingWidth = INITIAL_SIZE;
    private double drawingHeight = INITIAL_SIZE;
    private double drawingMinX, drawingMinY;
    private final ReadOnlyDoubleWrapper zoom = new ReadOnlyDoubleWrapper(1);

    public PaintPanel(PaintModel model) {
        super(INITIAL_SIZE, INITIAL_SIZE);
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
    /** Show preview in place of original while dragging. Pass nulls to stop. */
    public void previewTransform(Shape original, Shape preview) {
        transformOriginal = original; transformPreview = preview; redraw();
    }
    public KeyboardDrawingController getKeyboardController() { return keyboardController; }
    public double getDrawingWidth() { return drawingWidth; }
    public double getDrawingHeight() { return drawingHeight; }
    public Rectangle2D getDrawingBounds() {
        return new Rectangle2D(drawingMinX, drawingMinY, drawingWidth, drawingHeight);
    }
    public Point2D drawingToCanvas(double x, double y) {
        return new Point2D((x - drawingMinX) * getZoom(), (y - drawingMinY) * getZoom());
    }
    public Point2D canvasToDrawing(double x, double y) {
        return new Point2D(x / getZoom() + drawingMinX, y / getZoom() + drawingMinY);
    }
    /** Returns a copy so callers cannot change the available zoom levels. */
    public static double[] getZoomLevels() {
        return ZOOM_LEVELS.clone();
    }
    public double getZoom() { return zoom.get(); }
    public ReadOnlyDoubleProperty zoomProperty() { return zoom.getReadOnlyProperty(); }
    public boolean toolCompletesOnPress() { return tool.completesOnPress(); }

    /** Go to the next zoom level up or down. */
    public void changeZoom(boolean increase) {
        if (increase) {
            for (double level : ZOOM_LEVELS) { if (level > getZoom()) { setZoom(level); return; } }
        } else {
            for (int i = ZOOM_LEVELS.length - 1; i >= 0; i--) {
                if (ZOOM_LEVELS[i] < getZoom()) { setZoom(ZOOM_LEVELS[i]); return; }
            }
        }
    }

    /** A logical-resolution view of the completed artwork, excluding editor overlays. */
    public WritableImage renderArtwork() {
        Canvas canvas = new Canvas(Math.ceil(drawingWidth), Math.ceil(drawingHeight));
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graphics.translate(-drawingMinX, -drawingMinY);
        for (Shape shape : model.getShapes()) { shape.draw(graphics); }
        return canvas.snapshot(null, null);
    }

    /** Colour on the canvas at point (used by the dropper). */
    public Color sampleColour(Point point) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.WHITE);
        var local = drawingToCanvas(point.x, point.y);
        var pixel = localToParent(local);
        parameters.setViewport(new Rectangle2D(pixel.getX(), pixel.getY(), 1, 1));
        return snapshot(parameters, null).getPixelReader().getColor(0, 0);
    }

    /** Add equal space on opposite sides while keeping artwork coordinates unchanged. */
    public void growDrawingArea(double width, double height) {
        if (!Double.isFinite(width) || !Double.isFinite(height) || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Drawing dimensions must be positive and finite");
        }
        double nextWidth = Math.max(drawingWidth, width);
        double nextHeight = Math.max(drawingHeight, height);
        if (nextWidth == drawingWidth && nextHeight == drawingHeight) { return; }
        drawingMinX -= (nextWidth - drawingWidth) / 2;
        drawingMinY -= (nextHeight - drawingHeight) / 2;
        drawingWidth = nextWidth;
        drawingHeight = nextHeight;
        resizeCanvas();
    }

    public void setZoom(double zoom) {
        if (!Double.isFinite(zoom) || zoom < MIN_ZOOM || zoom > MAX_ZOOM) {
            throw new IllegalArgumentException("Zoom must be between 25% and 400%");
        }
        this.zoom.set(zoom);
        resizeCanvas();
    }

    private void resizeCanvas() {
        setWidth(drawingWidth * getZoom());
        setHeight(drawingHeight * getZoom());
        tool.drawingAreaChanged(getDrawingBounds());
        redraw();
    }
    /** Screen position to drawing position, kept inside the paper. */
    private Point drawingPoint(double x, double y) {
        Point2D point = canvasToDrawing(x, y);
        return new Point(Math.max(drawingMinX, Math.min(drawingMinX + drawingWidth - 1, point.getX())),
                Math.max(drawingMinY, Math.min(drawingMinY + drawingHeight - 1, point.getY())));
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
        tool.drawingAreaChanged(getDrawingBounds());
        if (keyboardController.isEnabled()) { requestFocus(); }
        redraw();
    }
    @Override
    public void update(Observable observable, Object argument) { redraw(); }
    /** Draws every shape oldest first, then the tool's preview on top. */
    private void redraw() {
        GraphicsContext graphics = getGraphicsContext2D();
        graphics.setTransform(1, 0, 0, 1, 0, 0);
        graphics.clearRect(0, 0, getWidth(), getHeight());
        graphics.save();
        graphics.scale(getZoom(), getZoom());
        graphics.translate(-drawingMinX, -drawingMinY);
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
