package cs.utoronto.utm.assignment2.paint;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
/** Scrollable artwork with a separate cursor overlay. */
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
        setId("canvasViewport");
        setFocusTraversable(false);
        getStyleClass().add("canvas-viewport");
        panel.getKeyboardController().statusProperty().addListener((observable, previous, current) -> followCursor());
        panel.focusedProperty().addListener(observable -> followCursor());
        panel.widthProperty().addListener(observable -> followCursor());
        panel.heightProperty().addListener(observable -> followCursor());
        viewportBoundsProperty().addListener(observable -> {
            double width = Math.floor(getViewportBounds().getWidth() - 2 * PAPER_MARGIN);
            double height = Math.floor(getViewportBounds().getHeight() - 2 * PAPER_MARGIN);
            if (width > 0 && height > 0) { panel.growDrawingArea(width, height); }
            followCursor();
        });
    }
    private void followCursor() {
        if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
        Platform.runLater(() -> {
            if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
            layout();
            Point point = panel.getKeyboardController().getCursorPosition();
            Point2D cursor = workspace.sceneToLocal(panel.localToScene(
                    point.x * panel.getZoom(), point.y * panel.getZoom()));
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
