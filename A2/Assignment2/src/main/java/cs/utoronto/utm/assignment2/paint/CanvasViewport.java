package cs.utoronto.utm.assignment2.paint;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
/** Scrollable artwork with a separate cursor overlay. */
public class CanvasViewport extends ScrollPane {
    private final PaintPanel panel;
    public CanvasViewport(PaintPanel panel) {
        this.panel = panel;
        StackPane surface = new StackPane(panel, panel.getKeyboardController().getCursorCanvas());
        surface.setAlignment(Pos.TOP_LEFT);
        surface.setStyle("-fx-background-color: white;");
        surface.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setContent(surface);
        setId("canvasViewport");
        setFocusTraversable(false);
        setStyle("-fx-background: #e6e6e6; -fx-background-color: #e6e6e6;");
        panel.getKeyboardController().statusProperty().addListener(observable -> followCursor());
        panel.focusedProperty().addListener(observable -> followCursor());
        panel.widthProperty().addListener(observable -> followCursor());
        panel.heightProperty().addListener(observable -> followCursor());
        viewportBoundsProperty().addListener(observable -> followCursor());
    }
    private void followCursor() {
        if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
        Platform.runLater(() -> {
            if (!panel.getKeyboardController().isEnabled() || !panel.isFocused()) { return; }
            layout();
            Point point = panel.getKeyboardController().getCursorPosition();
            setHvalue(scrollValue(point.x * panel.getZoom(), panel.getWidth(), getViewportBounds().getWidth(), getHvalue()));
            setVvalue(scrollValue(point.y * panel.getZoom(), panel.getHeight(), getViewportBounds().getHeight(), getVvalue()));
        });
    }
    private double scrollValue(double cursor, double content, double viewport, double value) {
        double range = content - viewport;
        if (range <= 0) { return 0; }
        double start = value * range;
        if (cursor < start + 12) { start = cursor - 12; }
        else if (cursor > start + viewport - 12) { start = cursor - viewport + 12; }
        return Math.max(0, Math.min(1, start / range));
    }
}
