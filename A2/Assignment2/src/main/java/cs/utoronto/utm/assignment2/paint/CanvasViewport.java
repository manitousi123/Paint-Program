package cs.utoronto.utm.assignment2.paint;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
/** Centres the paper and scrolls to the keyboard cursor, keeping artwork and overlays together. */
public class CanvasViewport extends ScrollPane {
    private static final double PAPER_MARGIN = 16;
    /** Scroll when the keyboard cursor gets this close to the edge. */
    private static final double CURSOR_SCROLL_MARGIN = 12;
    private final PaintPanel panel;
    private final StackPane workspace;

    public CanvasViewport(PaintPanel panel, TextBoxEditor textEditor) {
        this.panel = panel;
        StackPane surface = new StackPane(panel, panel.getKeyboardController().getCursorCanvas());
        surface.getChildren().add(panel.getSelectionOverlay());
        if (textEditor != null) { surface.getChildren().add(textEditor); }
        surface.setAlignment(Pos.TOP_LEFT);
        surface.setStyle("-fx-background-color: white;");
        surface.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        workspace = new StackPane(surface);
        workspace.setAlignment(Pos.CENTER);
        workspace.setPadding(new Insets(PAPER_MARGIN));
        workspace.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setContent(workspace);
        setFitToWidth(true);
        setFitToHeight(true);
        setHvalue(.5);
        setVvalue(.5);
        setId("canvasViewport");
        setFocusTraversable(false);
        getStyleClass().add("canvas-viewport");
        panel.getKeyboardController().setCursorCentre(this::visibleCentre);
        panel.getKeyboardController().statusProperty().addListener((observable, previous, current) -> followCursor());
        panel.focusedProperty().addListener(observable -> followCursor());
        panel.widthProperty().addListener(observable -> followCursor());
        panel.heightProperty().addListener(observable -> followCursor());
        viewportBoundsProperty().addListener(observable -> {
            double width = Math.floor(getViewportBounds().getWidth() - 2 * PAPER_MARGIN);
            double height = Math.floor(getViewportBounds().getHeight() - 2 * PAPER_MARGIN);
            if (width > 0 && height > 0) { panel.growDrawingArea(width, height); }
            // Wait for the resized paper to be laid out before centring the view and cursor.
            Platform.runLater(() -> {
                layout();
                setHvalue(.5);
                setVvalue(.5);
                panel.getKeyboardController().recenterIfUnused();
            });
            followCursor();
        });
    }

    /** Visible viewport centre in artwork coordinates, used to start the keyboard cursor. */
    private Point visibleCentre() {
        double width = getViewportBounds().getWidth(), height = getViewportBounds().getHeight();
        if (width <= 0 || height <= 0) {
            var bounds = panel.getDrawingBounds();
            return new Point(bounds.getMinX() + bounds.getWidth() / 2,
                    bounds.getMinY() + bounds.getHeight() / 2);
        }
        double x = getHvalue() * Math.max(0, workspace.getWidth() - width) + width / 2;
        double y = getVvalue() * Math.max(0, workspace.getHeight() - height) + height / 2;
        Point2D local = panel.sceneToLocal(workspace.localToScene(x, y));
        Point2D point = panel.canvasToDrawing(local.getX(), local.getY());
        return new Point(point.getX(), point.getY());
    }

    /** After layout, scrolls just enough to keep the focused keyboard cursor visible. */
    private void followCursor() {
        if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
        Platform.runLater(() -> {
            if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
            layout();
            panel.getKeyboardController().recenterIfUnused();
            Point point = panel.getKeyboardController().getCursorPosition();
            Point2D cursor = workspace.sceneToLocal(panel.localToScene(panel.drawingToCanvas(point.x, point.y)));
            setHvalue(scrollValue(cursor.getX(), workspace.getWidth(), getViewportBounds().getWidth(), getHvalue()));
            setVvalue(scrollValue(cursor.getY(), workspace.getHeight(), getViewportBounds().getHeight(), getVvalue()));
        });
    }
    /** Scroll just enough to keep the cursor in view. */
    private double scrollValue(double cursor, double content, double viewport, double value) {
        double range = content - viewport;
        if (range <= 0) { return 0; }
        double start = value * range;
        if (cursor < start + CURSOR_SCROLL_MARGIN) { start = cursor - CURSOR_SCROLL_MARGIN; }
        else if (cursor > start + viewport - CURSOR_SCROLL_MARGIN) { start = cursor - viewport + CURSOR_SCROLL_MARGIN; }
        return Math.max(0, Math.min(1, start / range));
    }
}
