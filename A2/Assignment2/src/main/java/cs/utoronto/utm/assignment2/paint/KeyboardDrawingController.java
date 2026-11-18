package cs.utoronto.utm.assignment2.paint;

import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Converts keyboard gestures to the same tool input used by the mouse.
 * Arrows move the cursor, Enter/Space starts and finishes, Escape cancels.
 */
public class KeyboardDrawingController {
    /** Shift + arrow moves 10. */
    private static final double FAST_STEP = 10;
    /** Size of the crosshair. */
    private static final double CROSSHAIR_ARM = 8;

    private final PaintPanel panel;
    private final Canvas cursorCanvas = new Canvas();
    private final StringProperty status = new SimpleStringProperty();
    /** Enter/Space keys being held, so holding the key down doesn't keep triggering. */
    private final Set<KeyCode> heldActions = EnumSet.noneOf(KeyCode.class);
    private final EventHandler<KeyEvent> controlPress = this::trackControlPress;
    private final EventHandler<KeyEvent> release = event -> heldActions.remove(event.getCode());
    private final ChangeListener<Window> windowListener = (observable, previous, next) -> watchWindow(previous, next);
    private final ChangeListener<Boolean> windowFocus = (observable, previous, focused) -> {
        if (!focused) { heldActions.clear(); cancelStroke(); }
    };
    /** Cursor position in artwork coordinates. */
    private double x;
    private double y;
    private Supplier<Point> cursorCentre;
    private boolean cursorMoved;
    private boolean enabled;
    /** True while a shape is being drawn with the keyboard. */
    private boolean drawing;

    public KeyboardDrawingController(PaintPanel panel) {
        this.panel = panel;
        cursorCentre = () -> {
            var bounds = panel.getDrawingBounds();
            return new Point(bounds.getMinX() + bounds.getWidth() / 2,
                    bounds.getMinY() + bounds.getHeight() / 2);
        };
        Point centre = cursorCentre.get();
        x = Math.floor(centre.x);
        y = Math.floor(centre.y);
        cursorCanvas.setMouseTransparent(true);
        panel.setOnKeyPressed(this::keyPressed);
        panel.setOnKeyReleased(release);
        panel.focusedProperty().addListener((observable, oldValue, focused) -> {
            if (!focused) { cancelStroke(); }
            refreshCursor();
        });
        panel.sceneProperty().addListener((observable, previous, next) -> watchScene(previous, next));
        panel.widthProperty().addListener(observable -> refreshCursor());
        panel.heightProperty().addListener(observable -> refreshCursor());
        refreshCursor();
    }

    public Canvas getCursorCanvas() { return cursorCanvas; }
    public ReadOnlyStringProperty statusProperty() { return status; }
    public boolean isEnabled() { return enabled; }
    public Point getCursorPosition() { return new Point(x, y); }

    public void setEnabled(boolean enabled) {
        cancelStroke();
        this.enabled = enabled;
        if (enabled) {
            cursorMoved = false;
            recenterIfUnused();
            panel.requestFocus();
        }
        refreshCursor();
    }

    public void setCursorCentre(Supplier<Point> centre) { cursorCentre = centre; }

    /** Follow viewport resizing only until the user chooses a drawing position. */
    public void recenterIfUnused() {
        if (cursorMoved || drawing) { return; }
        Point centre = cursorCentre.get();
        x = Math.floor(centre.x);
        y = Math.floor(centre.y);
        refreshCursor();
    }

    public void cancelStroke() {
        if (drawing) {
            drawing = false;
            panel.cancelDrawing();
        }
        // Keep held-key guards until release, including after Escape or a tool change.
        refreshCursor();
    }

    private boolean actionKey(KeyCode code) { return code == KeyCode.ENTER || code == KeyCode.SPACE; }

    private void trackControlPress(KeyEvent event) {
        if (event.getTarget() != panel && actionKey(event.getCode())) {
            heldActions.add(event.getCode());
        }
    }

    private void watchScene(Scene previous, Scene next) {
        if (previous != null) {
            previous.removeEventFilter(KeyEvent.KEY_PRESSED, controlPress);
            previous.removeEventFilter(KeyEvent.KEY_RELEASED, release);
            previous.windowProperty().removeListener(windowListener);
            watchWindow(previous.getWindow(), null);
        }
        heldActions.clear();
        cancelStroke();
        if (next != null) {
            next.addEventFilter(KeyEvent.KEY_PRESSED, controlPress);
            next.addEventFilter(KeyEvent.KEY_RELEASED, release);
            next.windowProperty().addListener(windowListener);
            watchWindow(null, next.getWindow());
        }
    }

    private void watchWindow(Window previous, Window next) {
        if (previous != null) { previous.focusedProperty().removeListener(windowFocus); }
        if (next != null) { next.focusedProperty().addListener(windowFocus); }
    }

    private void keyPressed(KeyEvent event) {
        if (!enabled || !panel.isFocused() || event.isControlDown() || event.isAltDown() || event.isMetaDown()) { return; }
        double step = event.isShiftDown() ? FAST_STEP : 1;
        switch (event.getCode()) {
            case LEFT -> x = Math.max(Math.ceil(panel.getDrawingBounds().getMinX()), x - step);
            case RIGHT -> x = Math.min(Math.floor(panel.getDrawingBounds().getMaxX() - 1), x + step);
            case UP -> y = Math.max(Math.ceil(panel.getDrawingBounds().getMinY()), y - step);
            case DOWN -> y = Math.min(Math.floor(panel.getDrawingBounds().getMaxY() - 1), y + step);
            case ENTER, SPACE -> {
                boolean ready = heldActions.isEmpty();
                boolean firstPress = heldActions.add(event.getCode());
                if (ready && firstPress) {
                    cursorMoved = true;
                    if (drawing) {
                        drawing = false;
                        panel.finishDrawing(new Point(x, y));
                    } else {
                        drawing = !panel.toolCompletesOnPress();
                        panel.startDrawing(new Point(x, y));
                        if (!drawing) { panel.finishDrawing(new Point(x, y)); }
                    }
                }
                refreshCursor();
                event.consume();
                return;
            }
            case ESCAPE -> {
                cancelStroke();
                event.consume();
                return;
            }
            default -> { return; }
        }
        cursorMoved = true;
        if (drawing) { panel.continueDrawing(new Point(x, y)); }
        refreshCursor();
        event.consume();
    }

    private static void drawCrosshair(GraphicsContext graphics, double x, double y, Color colour, double width) {
        graphics.setStroke(colour);
        graphics.setLineWidth(width);
        graphics.strokeLine(x - CROSSHAIR_ARM, y, x + CROSSHAIR_ARM, y);
        graphics.strokeLine(x, y - CROSSHAIR_ARM, x, y + CROSSHAIR_ARM);
    }

    /** Keeps the cursor on the paper and redraws it. */
    private void refreshCursor() {
        var bounds = panel.getDrawingBounds();
        x = Math.max(Math.ceil(bounds.getMinX()), Math.min(Math.floor(bounds.getMaxX() - 1), x));
        y = Math.max(Math.ceil(bounds.getMinY()), Math.min(Math.floor(bounds.getMaxY() - 1), y));
        cursorCanvas.setWidth(panel.getWidth());
        cursorCanvas.setHeight(panel.getHeight());
        var graphics = cursorCanvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, cursorCanvas.getWidth(), cursorCanvas.getHeight());
        if (enabled && panel.isFocused()) {
            var point = panel.drawingToCanvas(x, y);
            double screenX = point.getX(), screenY = point.getY();
            drawCrosshair(graphics, screenX, screenY, Color.BLACK, 4);
            drawCrosshair(graphics, screenX, screenY, Color.WHITE, 2);
        }
        status.set(!enabled ? "Keyboard drawing off"
                : "Cursor: " + (int)x + ", " + (int)y + (drawing ? " — drawing" : " — ready"));
    }
}
